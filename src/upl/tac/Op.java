package upl.tac;

import upl.ast.Ast.BinOp;

// Các loại lệnh TAC; symbol là cách viết phép toán trong dạng văn bản.
public enum Op {
    ADD("+"), MUL("*"),                         // x = y op z
    GT(">"), GE(">="), EQ("=="),                // x = y relop z, kết quả kiểu bool
    COPY("="),                                  // x = y
    LABEL("label"),                             // L:
    GOTO("goto"),                               // goto L
    IF("if"), IF_FALSE("ifFalse"),              // if x goto L, ifFalse x goto L
    IF_GT(">"), IF_GE(">="), IF_EQ("=="),       // if x relop y goto L
    IF_LT("<"), IF_LE("<="), IF_NE("!="),
    PRINT("print");                             // print x

    public final String symbol;

    Op(String symbol) {
        this.symbol = symbol;
    }

    // Lệnh nhảy dạng "if x relop y goto L".
    public boolean isRelJump() {
        return switch (this) {
            case IF_GT, IF_GE, IF_EQ, IF_LT, IF_LE, IF_NE -> true;
            default -> false;
        };
    }

    // Tên ở cột op của bảng bộ bốn, ví dụ if<= cho lệnh "if x <= y goto L".
    public String opName() {
        return isRelJump() ? "if" + symbol : symbol;
    }

    // Phép toán TAC tương ứng với phép toán hai ngôi của UPL.
    public static Op of(BinOp op) {
        return switch (op) {
            case ADD -> ADD;
            case MUL -> MUL;
            case GT -> GT;
            case GE -> GE;
            case EQ -> EQ;
        };
    }

    // Lệnh nhảy khi phép so sánh đúng.
    public static Op jumpIf(BinOp op) {
        return switch (op) {
            case GT -> IF_GT;
            case GE -> IF_GE;
            case EQ -> IF_EQ;
            default -> throw new IllegalArgumentException("Không phải phép so sánh: " + op);
        };
    }

    // Lệnh nhảy với phép so sánh ngược lại, dùng khi cần nhảy lúc điều kiện sai.
    public Op negate() {
        return switch (this) {
            case IF_GT -> IF_LE;
            case IF_LE -> IF_GT;
            case IF_GE -> IF_LT;
            case IF_LT -> IF_GE;
            case IF_EQ -> IF_NE;
            case IF_NE -> IF_EQ;
            default -> throw new IllegalArgumentException("Không phải lệnh nhảy so sánh: " + this);
        };
    }
}
