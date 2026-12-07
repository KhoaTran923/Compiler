package upl.ast;

import java.util.ArrayList;
import java.util.List;

import upl.ast.Ast.*;

// In AST dưới dạng cây thư mục, ví dụ: ├── VarDecl int x  [2:1]
public final class AstPrinter {

    private record Child(String role, Node node) {
    }

    private final StringBuilder out = new StringBuilder();

    private AstPrinter() {
    }

    public static String print(Node root) {
        AstPrinter printer = new AstPrinter();
        printer.write(root, null, "", true, true);
        return printer.out.toString();
    }

    private void write(Node node, String role, String indent, boolean last, boolean root) {
        if (!root) {
            out.append(indent).append(last ? "`-- " : "|-- ");
        }
        if (role != null) {
            out.append(role).append(": ");
        }
        out.append(label(node));
        if (node instanceof Stmt) {
            out.append("  [").append(node.pos()).append(']');
        }
        out.append('\n');

        String childIndent = root ? "" : indent + (last ? "    " : "|   ");
        List<Child> children = children(node);
        for (int i = 0; i < children.size(); i++) {
            Child c = children.get(i);
            write(c.node(), c.role(), childIndent, i == children.size() - 1, false);
        }
    }

    private static String label(Node node) {
        if (node instanceof Program p) {
            return p.complete() ? "Program" : "Program (incomplete: the parser stopped early because of errors)";
        }
        if (node instanceof Block b) {
            return b.body().isEmpty() ? "Block (empty)" : "Block";
        }
        if (node instanceof VarDecl d) {
            return "VarDecl " + d.type().keyword + " " + d.name();
        }
        if (node instanceof Assign a) {
            return "Assign " + a.name();
        }
        if (node instanceof Print) {
            return "Print";
        }
        if (node instanceof If) {
            return "If";
        }
        if (node instanceof DoWhile) {
            return "DoWhile";
        }
        if (node instanceof For) {
            return "For";
        }
        if (node instanceof ErrorStmt) {
            return "ErrorStmt (erroneous code skipped)";
        }
        if (node instanceof Binary b) {
            return "Binary " + b.op().symbol;
        }
        if (node instanceof IntLit i) {
            return "IntLit " + i.value();
        }
        if (node instanceof BoolLit b) {
            return "BoolLit " + b.value();
        }
        if (node instanceof Var v) {
            return "Var " + v.name();
        }
        throw new IllegalArgumentException("Unknown AST node: " + node);
    }

    private static List<Child> children(Node node) {
        List<Child> cs = new ArrayList<>();
        if (node instanceof Program p) {
            p.body().forEach(s -> add(cs, null, s));
        } else if (node instanceof Block b) {
            b.body().forEach(s -> add(cs, null, s));
        } else if (node instanceof VarDecl d) {
            add(cs, "init", d.init());
        } else if (node instanceof Assign a) {
            add(cs, null, a.value());
        } else if (node instanceof Print p) {
            add(cs, null, p.value());
        } else if (node instanceof If i) {
            add(cs, "cond", i.cond());
            add(cs, "then", i.thenBlock());
            add(cs, "else", i.elseBlock());
        } else if (node instanceof DoWhile d) {
            add(cs, "body", d.body());
            add(cs, "cond", d.cond());
        } else if (node instanceof For f) {
            add(cs, "init", f.init());
            add(cs, "cond", f.cond());
            add(cs, "update", f.update());
            add(cs, "body", f.body());
        } else if (node instanceof ErrorStmt e) {
            e.recovered().forEach(b -> add(cs, "recovered", b));
        } else if (node instanceof Binary b) {
            add(cs, null, b.left());
            add(cs, null, b.right());
        }
        return cs;
    }

    private static void add(List<Child> cs, String role, Node node) {
        if (node != null) {
            cs.add(new Child(role, node));
        }
    }
}
