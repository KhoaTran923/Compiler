package upl.jvm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import upl.sema.Scope;
import upl.sema.Symbol;
import upl.tac.Addr;
import upl.tac.Addr.Name;
import upl.tac.Addr.Temp;
import upl.tac.Quad;
import upl.tac.TacProgram;

/*	Ánh xạ biến và biến tạm vào slot (0 là args): phạm vi anh em dùng chung slot, phạm vi con nằm sau cha.
	Biến tạm nằm sau biến, hết dùng thì trả slot. Mọi biến được gán khi khai báo nên dùng chung slot vẫn đúng.
*/
final class SlotAllocator {

    private final Map<Symbol, Integer> variables = new IdentityHashMap<>();
    // số hiệu biến tạm -> slot
    private final Map<Integer, Integer> temps = new HashMap<>();
    private final Map<Scope, Integer> bases = new IdentityHashMap<>();
    private final int maxLocals;

    SlotAllocator(TacProgram program) {
        Map<Scope, Integer> declared = new IdentityHashMap<>();
        int end = 1;
        for (Symbol s : program.variables()) {
            int slot = base(s.scope()) + declared.merge(s.scope(), 1, Integer::sum) - 1;
            variables.put(s, slot);
            end = Math.max(end, slot + 1);
        }
        maxLocals = allocateTemps(program.code(), end);
    }

    // Slot đầu tiên của phạm vi: ngay sau các slot của phạm vi cha.
    private int base(Scope scope) {
        Integer b = bases.get(scope);
        if (b == null) {
            b = scope.parent() == null ? 1 : base(scope.parent()) + scope.parent().symbols().size();
            bases.put(scope, b);
        }
        return b;
    }

    // Biến tạm sống từ lệnh gán nó tới lần dùng cuối, luôn trong một câu lệnh nên không vượt qua nhãn.
    private int allocateTemps(List<Quad> code, int first) {
        Map<Integer, Integer> lastUse = new HashMap<>();
        for (int i = 0; i < code.size(); i++) {
            Quad q = code.get(i);
            if (q.arg1() instanceof Temp t) {
                lastUse.put(t.id(), i);
            }
            if (q.arg2() instanceof Temp t) {
                lastUse.put(t.id(), i);
            }
        }
        TreeSet<Integer> free = new TreeSet<>();
        Map<Integer, Integer> live = new HashMap<>();
        int next = first;
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).result() instanceof Temp t) {
                // trả slot của biến tạm hết dùng (kể cả ở lệnh này: toán hạng được đọc trước khi ghi)
                int at = i;
                live.entrySet().removeIf(e -> {
                    if (e.getValue() > at) {
                        return false;
                    }
                    free.add(temps.get(e.getKey()));
                    return true;
                });
                int slot = free.isEmpty() ? next++ : free.pollFirst();
                temps.put(t.id(), slot);
                live.put(t.id(), lastUse.getOrDefault(t.id(), i));
            }
        }
        return next;
    }

    int slot(Addr a) {
        if (a instanceof Name n) {
            return variables.get(n.symbol());
        }
        if (a instanceof Temp t) {
            return temps.get(t.id());
        }
        throw new IllegalArgumentException("A constant has no local variable slot: " + a);
    }

    int maxLocals() {
        return maxLocals;
    }

    // Bảng ánh xạ slot, in ở đầu phương thức main dưới dạng comment.
    List<String> describe(TacProgram program) {
        Map<Integer, List<String>> bySlot = new TreeMap<>();
        bySlot.computeIfAbsent(0, k -> new ArrayList<>()).add("args");
        for (Symbol s : program.variables()) {
            bySlot.computeIfAbsent(variables.get(s), k -> new ArrayList<>()).add(s.id() + " (" + s.type().keyword + ")");
        }
        for (Temp t : program.temps()) {
            bySlot.computeIfAbsent(temps.get(t.id()), k -> new ArrayList<>()).add(t + " (" + t.type().keyword + ")");
        }
        List<String> lines = new ArrayList<>();
        bySlot.forEach((slot, names) -> lines.add("slot " + slot + ": " + String.join(", ", names)));
        return lines;
    }
}
