package upl.ast;

import java.util.List;

/*	Cây cú pháp trừu tượng (AST) của UPL: chỉ giữ phần mang ý nghĩa (không còn ';', ngoặc, then, do...).
	Thứ tự ưu tiên phép toán thể hiện qua cấu trúc cây (nút * nằm sâu hơn nút +).
*/
public final class Ast {

    private Ast() {
    }

    // Vị trí trong mã nguồn (dòng, cột đánh số từ 1).
    public record Pos(int line, int column) {
        @Override
        public String toString() {
            return line + ":" + column;
        }
    }

    public sealed interface Node permits Program, Block, Stmt, Expr {
        Pos pos();
    }

    // begin stmt* end; complete = false khi parser phải dừng sớm vì lỗi.
    public record Program(List<Stmt> body, boolean complete, Pos pos) implements Node {
    }

    // { stmt* }
    public record Block(List<Stmt> body, Pos pos) implements Node {
    }

    // Câu lệnh

    public sealed interface Stmt extends Node
            permits VarDecl, Assign, Print, If, DoWhile, For, ErrorStmt {
    }

    public enum Type {
        INT("int"), BOOL("bool");

        public final String keyword;

        Type(String keyword) {
            this.keyword = keyword;
        }
    }

    // int x;  hoặc  int x = expr;  (init có thể null)
    public record VarDecl(Type type, String name, Expr init, Pos pos) implements Stmt {
    }

    // x = expr;
    public record Assign(String name, Expr value, Pos pos) implements Stmt {
    }

    // print(expr);
    public record Print(Expr value, Pos pos) implements Stmt {
    }

    // if (cond) then {...} [else {...}]  (elseBlock có thể null)
    public record If(Expr cond, Block thenBlock, Block elseBlock, Pos pos) implements Stmt {
    }

    // do {...} while (cond);
    public record DoWhile(Block body, Expr cond, Pos pos) implements Stmt {
    }

    // for (init; cond; update) {...}  (init, cond, update có thể null)
    public record For(Stmt init, Expr cond, Assign update, Block body, Pos pos) implements Stmt {
    }

    // Câu lệnh lỗi đã bị bỏ qua; recovered là các khối lệnh phía sau vẫn đọc tiếp được.
    public record ErrorStmt(List<Block> recovered, Pos pos) implements Stmt {
    }

    // Biểu thức

    public sealed interface Expr extends Node permits Binary, IntLit, BoolLit, Var {
    }

    public enum BinOp {
        ADD("+"), MUL("*"), GT(">"), GE(">="), EQ("==");

        public final String symbol;

        BinOp(String symbol) {
            this.symbol = symbol;
        }
    }

    public record Binary(BinOp op, Expr left, Expr right, Pos pos) implements Expr {
    }

    public record IntLit(int value, Pos pos) implements Expr {
    }

    public record BoolLit(boolean value, Pos pos) implements Expr {
    }

    public record Var(String name, Pos pos) implements Expr {
    }
}
