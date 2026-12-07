package upl.sema;

import java.util.Map;

import upl.ast.Ast.Node;

// Kết quả phân tích ngữ nghĩa: bảng ký hiệu và biến mà mỗi nút VarDecl, Assign, Var tham chiếu tới.
public record SemanticInfo(SymbolTable table, Map<Node, Symbol> bindings) {

    public Symbol symbolOf(Node node) {
        Symbol symbol = bindings.get(node);
        if (symbol == null) {
            throw new IllegalStateException("AST node is not bound to any variable: " + node);
        }
        return symbol;
    }
}
