package upl.tac;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import upl.ast.Ast.Type;
import upl.tac.Addr.Const;

/*	Thông dịch TAC: chạy trực tiếp dãy bộ bốn và thu các giá trị được in, để kiểm chứng mã trung gian.
	Số bước chạy bị giới hạn để không treo khi chương trình lặp vô hạn.
*/
public final class TacInterpreter {

    private final List<Quad> code;
    private final Map<Label, Integer> labels = new HashMap<>();
    private final Map<Addr, Integer> memory = new HashMap<>();
    private final List<String> output = new ArrayList<>();

    private TacInterpreter(TacProgram program) {
        this.code = program.code();
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).op() == Op.LABEL) {
                labels.put((Label) code.get(i).result(), i);
            }
        }
    }

    // Chạy chương trình, trả về các dòng được in; ném IllegalStateException nếu quá maxSteps lệnh.
    public static List<String> run(TacProgram program, long maxSteps) {
        TacInterpreter interpreter = new TacInterpreter(program);
        interpreter.execute(maxSteps);
        return interpreter.output;
    }

    private void execute(long maxSteps) {
        int pc = 0;
        for (long steps = 1; pc < code.size(); steps++) {
            if (steps > maxSteps) {
                throw new IllegalStateException("TAC execution exceeded " + maxSteps + " instructions (possible infinite loop)");
            }
            Quad q = code.get(pc++);
            switch (q.op()) {
                case ADD -> store(q, read(q.arg1()) + read(q.arg2()));
                case MUL -> store(q, read(q.arg1()) * read(q.arg2()));
                case GT -> store(q, read(q.arg1()) > read(q.arg2()) ? 1 : 0);
                case GE -> store(q, read(q.arg1()) >= read(q.arg2()) ? 1 : 0);
                case EQ -> store(q, read(q.arg1()) == read(q.arg2()) ? 1 : 0);
                case COPY -> store(q, read(q.arg1()));
                case LABEL -> {
                }
                case GOTO -> pc = target(q);
                case IF -> pc = read(q.arg1()) != 0 ? target(q) : pc;
                case IF_FALSE -> pc = read(q.arg1()) == 0 ? target(q) : pc;
                case IF_GT, IF_GE, IF_EQ, IF_LT, IF_LE, IF_NE ->
                        pc = holds(q.op(), read(q.arg1()), read(q.arg2())) ? target(q) : pc;
                case PRINT -> print(q.arg1());
            }
        }
    }

    private int read(Addr a) {
        if (a instanceof Const c) {
            return c.value();
        }
        Integer v = memory.get(a);
        if (v == null) {
            throw new IllegalStateException("'" + a + "' is read before it is assigned a value");
        }
        return v;
    }

    private void store(Quad q, int value) {
        memory.put((Addr) q.result(), value);
    }

    private int target(Quad q) {
        return labels.get((Label) q.result());
    }

    private static boolean holds(Op op, int x, int y) {
        return switch (op) {
            case IF_GT -> x > y;
            case IF_GE -> x >= y;
            case IF_EQ -> x == y;
            case IF_LT -> x < y;
            case IF_LE -> x <= y;
            case IF_NE -> x != y;
            default -> throw new IllegalArgumentException("Not a comparison jump: " + op);
        };
    }

    // In giống System.out.println của Java: bool in ra true/false.
    private void print(Addr a) {
        int v = read(a);
        output.add(a.type() == Type.BOOL ? String.valueOf(v != 0) : String.valueOf(v));
    }
}
