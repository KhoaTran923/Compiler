package upl.tac;

import java.util.List;

// Xuất TAC dạng văn bản (mỗi lệnh một dòng, nhãn đứng sát lề) hoặc dạng bảng bộ bốn.
public final class TacPrinter {

    private static final int WIDTH = 78;

    private TacPrinter() {
    }

    public static String text(TacProgram program) {
        StringBuilder sb = new StringBuilder();
        declarations(program, sb);
        for (Quad q : program.code()) {
            sb.append(q.op() == Op.LABEL ? "" : "        ").append(q).append('\n');
        }
        return sb.toString();
    }

    public static String quads(TacProgram program) {
        StringBuilder sb = new StringBuilder();
        declarations(program, sb);
        String row = "%4s  %-8s %-12s %-12s %s";
        sb.append(String.format(row, "#", "op", "arg1", "arg2", "result")).append('\n');
        List<Quad> code = program.code();
        for (int i = 0; i < code.size(); i++) {
            Quad q = code.get(i);
            String line = String.format(row, i, q.op().opName(), text(q.arg1()), text(q.arg2()), text(q.result()));
            sb.append(line.stripTrailing()).append('\n');
        }
        return sb.toString();
    }

    private static String text(Operand operand) {
        return operand == null ? "" : operand.toString();
    }

    // Đầu ra bắt đầu bằng danh sách biến và biến tạm kèm kiểu, viết dưới dạng comment.
    private static void declarations(TacProgram program, StringBuilder sb) {
        wrap(sb, "// variables:   ", program.variables().stream().map(s -> s.id() + ": " + s.type().keyword).toList());
        wrap(sb, "// temporaries: ", program.temps().stream().map(t -> t + ": " + t.type().keyword).toList());
    }

    private static void wrap(StringBuilder sb, String prefix, List<String> items) {
        if (items.isEmpty()) {
            sb.append(prefix).append("(none)\n");
            return;
        }
        StringBuilder line = new StringBuilder(prefix);
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i) + (i < items.size() - 1 ? ", " : "");
            if (line.length() + item.length() > WIDTH && line.length() > prefix.length()) {
                sb.append(line.toString().stripTrailing()).append('\n');
                line = new StringBuilder("//" + " ".repeat(prefix.length() - 2));
            }
            line.append(item);
        }
        sb.append(line).append('\n');
    }
}
