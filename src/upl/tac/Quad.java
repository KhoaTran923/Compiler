package upl.tac;

/*	Một lệnh TAC dạng bộ bốn (op, arg1, arg2, result).
	Với lệnh nhảy và nhãn, result là nhãn; với print, result để trống.
*/
public record Quad(Op op, Addr arg1, Addr arg2, Operand result) {

    // Dạng văn bản của lệnh, ví dụ: t1 = x_1 + 1, if x_1 <= 2 goto L1
    @Override
    public String toString() {
        return switch (op) {
            case ADD, MUL, GT, GE, EQ -> result + " = " + arg1 + " " + op.symbol + " " + arg2;
            case COPY -> result + " = " + arg1;
            case LABEL -> result + ":";
            case GOTO -> "goto " + result;
            case IF -> "if " + arg1 + " goto " + result;
            case IF_FALSE -> "ifFalse " + arg1 + " goto " + result;
            case IF_GT, IF_GE, IF_EQ, IF_LT, IF_LE, IF_NE ->
                    "if " + arg1 + " " + op.symbol + " " + arg2 + " goto " + result;
            case PRINT -> "print " + arg1;
        };
    }
}
