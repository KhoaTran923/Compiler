package upl.sema;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import upl.ast.Ast.Pos;

// Một phạm vi: bảng ký hiệu riêng nối với phạm vi cha; tra cứu một tên đi từ phạm vi trong cùng ra ngoài.
public final class Scope {

    private final int id;
    private final String kind;
    private final Pos pos;
    private final Scope parent;
    private final int depth;
    private final Map<String, Symbol> symbols = new LinkedHashMap<>();
    private final List<Scope> children = new ArrayList<>();

    Scope(int id, String kind, Pos pos, Scope parent) {
        this.id = id;
        this.kind = kind;
        this.pos = pos;
        this.parent = parent;
        this.depth = parent == null ? 0 : parent.depth + 1;
        if (parent != null) {
            parent.children.add(this);
        }
    }

    // Biến khai báo ngay trong phạm vi này, dùng để phát hiện khai báo trùng.
    public Symbol lookupLocal(String name) {
        return symbols.get(name);
    }

    // Biến gần nhất mang tên name: tìm ở phạm vi này rồi lần lượt ra các phạm vi bao ngoài.
    public Symbol lookup(String name) {
        for (Scope s = this; s != null; s = s.parent) {
            Symbol symbol = s.symbols.get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    void add(Symbol symbol) {
        symbols.put(symbol.name(), symbol);
    }

    public int id() {
        return id;
    }

    public String kind() {
        return kind;
    }

    public Pos pos() {
        return pos;
    }

    public Scope parent() {
        return parent;
    }

    public int depth() {
        return depth;
    }

    public Collection<Symbol> symbols() {
        return symbols.values();
    }

    public List<Scope> children() {
        return children;
    }
}
