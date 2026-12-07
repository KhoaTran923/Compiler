package upl.sema;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import upl.ast.Ast.Pos;
import upl.ast.Ast.Type;

/*	Bảng ký hiệu của cả chương trình: cây các phạm vi lồng nhau (chương trình, mỗi khối { } và mỗi câu lệnh for).
	Phạm vi hiện tại là nơi thêm biến mới và là điểm bắt đầu khi tra cứu một tên.
*/
public final class SymbolTable {

    private final Scope root;
    private Scope current;
    private int scopeCount = 1;
    // số lần mỗi tên đã được khai báo, để sinh tên nội bộ x_1, x_2, ...
    private final Map<String, Integer> declared = new HashMap<>();
    private final List<Symbol> symbols = new ArrayList<>();

    public SymbolTable(Pos pos) {
        root = new Scope(0, "chương trình", pos, null);
        current = root;
    }

    public void enterScope(String kind, Pos pos) {
        current = new Scope(scopeCount++, kind, pos, current);
    }

    public void exitScope() {
        current = current.parent();
    }

    public Scope current() {
        return current;
    }

    public Symbol lookup(String name) {
        return current.lookup(name);
    }

    // Thêm biến vào phạm vi hiện tại (nơi gọi đã kiểm tra khai báo trùng).
    public Symbol declare(String name, Type type, Pos pos) {
        int n = declared.merge(name, 1, Integer::sum);
        Symbol symbol = new Symbol(name, type, name + "_" + n, current, pos);
        current.add(symbol);
        symbols.add(symbol);
        return symbol;
    }

    public Scope root() {
        return root;
    }

    // Mọi biến theo thứ tự khai báo.
    public List<Symbol> symbols() {
        return symbols;
    }

    public int scopeCount() {
        return scopeCount;
    }

    // In cây phạm vi, dưới mỗi phạm vi là các biến khai báo trong đó.
    public String print() {
        StringBuilder sb = new StringBuilder();
        print(root, "", sb);
        return sb.toString();
    }

    private static void print(Scope scope, String indent, StringBuilder sb) {
        sb.append(String.format("%sPhạm vi %d: %s [%s], mức %d%n",
                indent, scope.id(), scope.kind(), scope.pos(), scope.depth()));
        String inner = indent + "    ";
        for (Symbol s : scope.symbols()) {
            sb.append(String.format("%s%-12s %-5s -> %-14s khai báo tại %s%n",
                    inner, s.name(), s.type().keyword, s.id(), s.pos()));
        }
        for (Scope child : scope.children()) {
            print(child, inner, sb);
        }
    }
}
