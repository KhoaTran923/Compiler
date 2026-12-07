package upl.sema;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import upl.Diagnostics;
import upl.ast.Ast.*;

/*	Phân tích ngữ nghĩa: dựng bảng ký hiệu theo phạm vi, kiểm tra khai báo và kiểu, báo lỗi rồi chạy tiếp.
	Kiểu null là kiểu lỗi: lan truyền lên biểu thức bao ngoài và được bỏ qua, nên mỗi lỗi chỉ báo một lần.
*/
public final class SemanticAnalyzer {

    private final Diagnostics diag;
    private final SymbolTable table;
    // biến mà mỗi nút VarDecl, Assign, Var tham chiếu tới (so khớp theo đối tượng nút)
    private final Map<Node, Symbol> bindings = new IdentityHashMap<>();
    // tên biến đang được khai báo, để báo lỗi rõ hơn khi nó xuất hiện trong chính biểu thức khởi tạo
    private String declaring;

    private SemanticAnalyzer(Program program, Diagnostics diag) {
        this.diag = diag;
        this.table = new SymbolTable(program.pos());
    }

    public static SemanticInfo analyze(Program program, Diagnostics diag) {
        SemanticAnalyzer analyzer = new SemanticAnalyzer(program, diag);
        analyzer.statements(program.body());
        return new SemanticInfo(analyzer.table, analyzer.bindings);
    }

    // Câu lệnh 

    private void statements(List<Stmt> list) {
        for (Stmt s : list) {
            statement(s);
        }
    }

    private void block(Block block, String kind) {
        table.enterScope(kind, block.pos());
        statements(block.body());
        table.exitScope();
    }

    private void statement(Stmt s) {
        if (s instanceof VarDecl d) {
            varDecl(d);
        } else if (s instanceof Assign a) {
            assign(a);
        } else if (s instanceof Print p) {
            expr(p.value());  // print nhận cả int lẫn bool
        } else if (s instanceof If i) {
            condition(i.cond(), "if");
            block(i.thenBlock(), "khối then");
            if (i.elseBlock() != null) {
                block(i.elseBlock(), "khối else");
            }
        } else if (s instanceof DoWhile d) {
            // điều kiện nằm ngoài khối nên không thấy các biến khai báo trong thân vòng lặp
            block(d.body(), "khối do-while");
            condition(d.cond(), "do-while");
        } else if (s instanceof For f) {
            // biến khai báo ở phần khởi tạo chỉ có hiệu lực bên trong câu lệnh for
            table.enterScope("for", f.pos());
            if (f.init() != null) {
                statement(f.init());
            }
            if (f.cond() != null) {
                condition(f.cond(), "for");
            }
            if (f.update() != null) {
                assign(f.update());
            }
            block(f.body(), "khối for");
            table.exitScope();
        } else if (s instanceof ErrorStmt e) {
            for (Block b : e.recovered()) {
                block(b, "khối lệnh");
            }
        }
    }

    // Biểu thức khởi tạo được kiểm tra trước khi thêm biến, nên biến chỉ có hiệu lực sau khai báo của nó.
    private void varDecl(VarDecl d) {
        if (d.init() != null) {
            declaring = d.name();
            Type t = expr(d.init());
            declaring = null;
            if (t != null && t != d.type()) {
                error(d.pos(), "Không thể khởi tạo biến '%s' kiểu %s bằng giá trị kiểu %s",
                        d.name(), d.type().keyword, t.keyword);
            }
        }
        Symbol old = table.current().lookupLocal(d.name());
        if (old != null) {
            error(d.pos(), "Biến '%s' đã được khai báo trong cùng phạm vi (dòng %d, cột %d)",
                    d.name(), old.pos().line(), old.pos().column());
            return;
        }
        bindings.put(d, table.declare(d.name(), d.type(), d.pos()));
    }

    private void assign(Assign a) {
        Type t = expr(a.value());
        Symbol target = table.lookup(a.name());
        if (target == null) {
            error(a.pos(), "Biến '%s' chưa được khai báo", a.name());
            return;
        }
        bindings.put(a, target);
        if (t != null && t != target.type()) {
            error(a.pos(), "Không thể gán giá trị kiểu %s cho biến '%s' kiểu %s",
                    t.keyword, a.name(), target.type().keyword);
        }
    }

    private void condition(Expr cond, String stmt) {
        Type t = expr(cond);
        if (t != null && t != Type.BOOL) {
            error(cond.pos(), "Điều kiện của câu lệnh %s phải có kiểu bool, nhưng biểu thức có kiểu %s",
                    stmt, t.keyword);
        }
    }

    // Biểu thức

    // Kiểu của biểu thức, hoặc null nếu biểu thức có lỗi.
    private Type expr(Expr e) {
        if (e instanceof IntLit) {
            return Type.INT;
        }
        if (e instanceof BoolLit) {
            return Type.BOOL;
        }
        if (e instanceof Var v) {
            return variable(v);
        }
        Binary b = (Binary) e;
        Type left = expr(b.left());
        Type right = expr(b.right());
        return switch (b.op()) {
            case ADD, MUL -> requireInt(b, left, right) ? Type.INT : null;
            case GT, GE -> requireInt(b, left, right) ? Type.BOOL : null;
            case EQ -> {
                if (left == null || right == null) {
                    yield null;
                }
                if (left != right) {
                    error(b.pos(), "Toán tử '==' cần hai vế cùng kiểu, nhưng vế trái có kiểu %s còn vế phải có kiểu %s",
                            left.keyword, right.keyword);
                    yield null;
                }
                yield Type.BOOL;
            }
        };
    }

    private Type variable(Var v) {
        Symbol symbol = table.lookup(v.name());
        if (symbol == null) {
            if (v.name().equals(declaring)) {
                error(v.pos(), "Biến '%s' chưa thể dùng trong biểu thức khởi tạo của chính nó", v.name());
            } else {
                error(v.pos(), "Biến '%s' chưa được khai báo", v.name());
            }
            return null;
        }
        bindings.put(v, symbol);
        return symbol.type();
    }

    // Các phép + * > >= chỉ áp dụng cho int; trả về true nếu cả hai vế đều là int.
    private boolean requireInt(Binary b, Type left, Type right) {
        boolean badLeft = left != null && left != Type.INT;
        boolean badRight = right != null && right != Type.INT;
        if (badLeft && badRight) {
            error(b.pos(), "Toán tử '%s' chỉ áp dụng cho kiểu int, nhưng cả hai vế có kiểu %s",
                    b.op().symbol, left.keyword);
        } else if (badLeft || badRight) {
            error(b.pos(), "Toán tử '%s' chỉ áp dụng cho kiểu int, nhưng vế %s có kiểu %s",
                    b.op().symbol, badLeft ? "trái" : "phải", (badLeft ? left : right).keyword);
        }
        return left == Type.INT && right == Type.INT;
    }

    private void error(Pos at, String format, Object... args) {
        diag.semantic(at, String.format(format, args));
    }
}
