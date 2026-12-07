package upl.jvm;

// Một dòng trong thân phương thức: nhãn, comment, hoặc lệnh JVM kèm số giá trị lấy ra/đẩy vào stack.
record Insn(Kind kind, String text, String arg, int pop, int push) {

    enum Kind { LABEL, COMMENT, OP }

    static Insn label(String name) {
        return new Insn(Kind.LABEL, name, null, 0, 0);
    }

    static Insn comment(String text) {
        return new Insn(Kind.COMMENT, text, null, 0, 0);
    }

    static Insn op(String op, int pop, int push) {
        return new Insn(Kind.OP, op, null, pop, push);
    }

    static Insn op(String op, String arg, int pop, int push) {
        return new Insn(Kind.OP, op, arg, pop, push);
    }

    // Lệnh nhảy (goto, goto_w, if...); arg là nhãn đích.
    boolean isJump() {
        return kind == Kind.OP && (text.startsWith("goto") || text.startsWith("if"));
    }

    // Sau goto và return, lệnh viết ngay sau không được chạy tiếp theo thứ tự.
    boolean endsFlow() {
        return kind == Kind.OP && (text.startsWith("goto") || text.equals("return"));
    }

    // Số byte tối đa của lệnh trong class file; ldc tính 3 byte vì Jasmin có thể phải dùng ldc_w.
    int size() {
        if (kind != Kind.OP) {
            return 0;
        }
        return switch (text) {
            case "iload", "istore" -> Integer.parseInt(arg) > 255 ? 4 : 2;  // slot lớn hơn 255 cần tiền tố wide
            case "bipush" -> 2;
            case "goto_w" -> 5;
            case "sipush", "ldc", "getstatic", "invokevirtual", "goto", "ifeq", "ifne" -> 3;
            default -> text.startsWith("if_icmp") ? 3 : 1;
        };
    }

    @Override
    public String toString() {
        return switch (kind) {
            case LABEL -> text + ":";
            case COMMENT -> "    ; " + text;
            case OP -> "    " + text + (arg == null ? "" : " " + arg);
        };
    }
}
