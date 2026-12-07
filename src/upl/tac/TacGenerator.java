package upl.tac;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import upl.ast.Ast.*;
import upl.sema.SemanticInfo;
import upl.tac.Addr.Const;
import upl.tac.Addr.Name;
import upl.tac.Addr.Temp;

/*	Sinh TAC từ AST: mỗi phép toán con ghi vào một biến tạm mới.
	Điều kiện dịch thành lệnh nhảy; khi cần nhảy lúc điều kiện sai thì đảo phép so sánh (> thành <=).
*/
public final class TacGenerator {

    private final SemanticInfo info;
    private final List<Quad> code = new ArrayList<>();
    private final List<Temp> temps = new ArrayList<>();
    private int labelCount;

    private TacGenerator(SemanticInfo info) {
        this.info = info;
    }

    // Chỉ gọi khi chương trình không còn lỗi nào.
    public static TacProgram generate(Program program, SemanticInfo info) {
        TacGenerator g = new TacGenerator(info);
        g.statements(program.body());
        return new TacProgram(g.renumberLabels(), info.table().symbols(), g.temps);
    }

    // Câu lệnh

    private void statements(List<Stmt> list) {
        for (Stmt s : list) {
            statement(s);
        }
    }

    private void statement(Stmt s) {
        if (s instanceof VarDecl d) {
            Name x = name(d);
            if (d.init() == null) {
                emit(Op.COPY, new Const(0, d.type()), null, x);  // giá trị mặc định: 0 hoặc false
            } else {
                assign(x, d.init());
            }
        } else if (s instanceof Assign a) {
            assign(name(a), a.value());
        } else if (s instanceof Print p) {
            emit(Op.PRINT, value(p.value()), null, null);
        } else if (s instanceof If i) {
            ifStmt(i);
        } else if (s instanceof DoWhile d) {
            doWhile(d);
        } else if (s instanceof For f) {
            forStmt(f);
        } else {
            throw new IllegalStateException("Cannot generate code for a program that still has errors: " + s);
        }
    }

    /*	Không có else: ifFalse cond goto L1; then; L1:
    	Có else:       ifFalse cond goto L1; then; goto L2; L1: else; L2:
    */
    private void ifStmt(If s) {
        Label afterThen = newLabel();
        jumpIfFalse(s.cond(), afterThen);
        statements(s.thenBlock().body());
        if (s.elseBlock() == null) {
            label(afterThen);
            return;
        }
        Label end = newLabel();
        emit(Op.GOTO, null, null, end);
        label(afterThen);
        statements(s.elseBlock().body());
        label(end);
    }

    // L1: body; if cond goto L1
    private void doWhile(DoWhile s) {
        Label begin = newLabel();
        label(begin);
        statements(s.body().body());
        jumpIfTrue(s.cond(), begin);
    }

    // init; L1: ifFalse cond goto L2; body; update; goto L1; L2:
    private void forStmt(For s) {
        if (s.init() != null) {
            statement(s.init());
        }
        Label test = newLabel();
        Label end = newLabel();
        label(test);
        if (s.cond() != null) {
            jumpIfFalse(s.cond(), end);
        }
        statements(s.body().body());
        if (s.update() != null) {
            statement(s.update());
        }
        emit(Op.GOTO, null, null, test);
        label(end);
    }

    // Biểu thức

    // x = e; phép toán hai ngôi ngoài cùng của e ghi thẳng vào x, không qua biến tạm.
    private void assign(Name x, Expr e) {
        if (e instanceof Binary b) {
            emit(Op.of(b.op()), value(b.left()), value(b.right()), x);
        } else {
            emit(Op.COPY, value(e), null, x);
        }
    }

    // Địa chỉ chứa giá trị của e: hằng, biến, hoặc một biến tạm mới cho mỗi phép toán.
    private Addr value(Expr e) {
        if (e instanceof IntLit i) {
            return new Const(i.value(), Type.INT);
        }
        if (e instanceof BoolLit b) {
            return new Const(b.value() ? 1 : 0, Type.BOOL);
        }
        if (e instanceof Var v) {
            return name(v);
        }
        Binary b = (Binary) e;
        Addr left = value(b.left());
        Addr right = value(b.right());
        boolean arithmetic = b.op() == BinOp.ADD || b.op() == BinOp.MUL;
        Temp t = newTemp(arithmetic ? Type.INT : Type.BOOL);
        emit(Op.of(b.op()), left, right, t);
        return t;
    }

    // Điều kiện

    // Nhảy tới target khi cond sai; khi cond đúng thì chạy tiếp lệnh kế.
    private void jumpIfFalse(Expr cond, Label target) {
        if (cond instanceof BoolLit b) {
            if (!b.value()) {
                emit(Op.GOTO, null, null, target);
            }
        } else if (cond instanceof Binary b) {
            emit(Op.jumpIf(b.op()).negate(), value(b.left()), value(b.right()), target);
        } else {
            emit(Op.IF_FALSE, value(cond), null, target);
        }
    }

    // Nhảy tới target khi cond đúng; khi cond sai thì chạy tiếp lệnh kế.
    private void jumpIfTrue(Expr cond, Label target) {
        if (cond instanceof BoolLit b) {
            if (b.value()) {
                emit(Op.GOTO, null, null, target);
            }
        } else if (cond instanceof Binary b) {
            emit(Op.jumpIf(b.op()), value(b.left()), value(b.right()), target);
        } else {
            emit(Op.IF, value(cond), null, target);
        }
    }

    // Tiện ích

    private Name name(Node node) {
        return new Name(info.symbolOf(node));
    }

    private Temp newTemp(Type type) {
        Temp t = new Temp(temps.size() + 1, type);
        temps.add(t);
        return t;
    }

    private Label newLabel() {
        return new Label(++labelCount);
    }

    private void label(Label l) {
        emit(Op.LABEL, null, null, l);
    }

    private void emit(Op op, Addr arg1, Addr arg2, Operand result) {
        code.add(new Quad(op, arg1, arg2, result));
    }

    // Đánh số lại nhãn theo thứ tự xuất hiện (L1 đứng trước L2) cho dễ đọc.
    private List<Quad> renumberLabels() {
        Map<Label, Label> renamed = new HashMap<>();
        for (Quad q : code) {
            if (q.op() == Op.LABEL) {
                renamed.put((Label) q.result(), new Label(renamed.size() + 1));
            }
        }
        List<Quad> result = new ArrayList<>(code.size());
        for (Quad q : code) {
            if (q.result() instanceof Label l) {
                result.add(new Quad(q.op(), q.arg1(), q.arg2(), renamed.get(l)));
            } else {
                result.add(q);
            }
        }
        return result;
    }
}
