package upl.jvm;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*	Tính .limit stack bằng phân tích luồng dữ liệu: đi mọi đường thực thi, cộng trừ số giá trị đẩy/lấy.
	Đồng thời kiểm tra stack không âm, cùng độ sâu tại mỗi nhãn và rỗng khi return.
*/
final class StackAnalyzer {

    private StackAnalyzer() {
    }

    static int maxStack(List<Insn> code) {
        Map<String, Integer> labels = new HashMap<>();
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).kind() == Insn.Kind.LABEL) {
                labels.put(code.get(i).text(), i);
            }
        }
        // depth[i]: số giá trị trên stack ngay trước dòng i; -1 nếu chưa có đường nào tới
        int[] depth = new int[code.size()];
        Arrays.fill(depth, -1);
        Deque<Integer> work = new ArrayDeque<>();
        reach(0, 0, depth, work);
        int max = 0;
        while (!work.isEmpty()) {
            int i = work.pop();
            Insn insn = code.get(i);
            int d = depth[i];
            if (insn.kind() == Insn.Kind.OP) {
                if (d < insn.pop()) {
                    throw new IllegalStateException("Instruction " + insn.text() + " pops " + insn.pop()
                            + " value(s) but the stack holds only " + d);
                }
                d = d - insn.pop() + insn.push();
                max = Math.max(max, d);
                if (insn.isJump()) {
                    Integer target = labels.get(insn.arg());
                    if (target == null) {
                        throw new IllegalStateException("Undefined label " + insn.arg());
                    }
                    reach(target, d, depth, work);
                }
                if (insn.text().equals("return") && d != 0) {
                    throw new IllegalStateException("The stack still holds " + d + " value(s) at return");
                }
                if (insn.endsFlow()) {
                    continue;
                }
            }
            if (i + 1 >= code.size()) {
                throw new IllegalStateException("Execution runs past the last instruction of the method");
            }
            reach(i + 1, d, depth, work);
        }
        return max;
    }

    private static void reach(int i, int d, int[] depth, Deque<Integer> work) {
        if (depth[i] == -1) {
            depth[i] = d;
            work.push(i);
        } else if (depth[i] != d) {
            throw new IllegalStateException("Two paths reach instruction " + i + " with different stack depths: "
                    + depth[i] + " and " + d);
        }
    }
}
