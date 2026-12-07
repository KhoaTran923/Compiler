package upl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import java_cup.runtime.Symbol;

// Tên hiển thị của token, dùng trong thông báo lỗi.
final class TokenNames {

    private static final Set<Integer> STMT_START =
            Set.of(sym.INT, sym.BOOL, sym.ID, sym.IF, sym.DO, sym.FOR, sym.PRINT);
    private static final Set<Integer> EXPR_START =
            Set.of(sym.ID, sym.INT_LIT, sym.TRUE, sym.FALSE, sym.LPAREN);
    private static final Set<Integer> OPERATORS =
            Set.of(sym.PLUS, sym.TIMES, sym.GT, sym.GE, sym.EQ);
    // Thứ tự liệt kê token mong đợi: dấu câu, toán tử, rồi từ khóa.
    private static final List<Integer> ORDER = List.of(
            sym.SEMI, sym.RPAREN, sym.RBRACE, sym.LPAREN, sym.LBRACE, sym.ASSIGN,
            sym.PLUS, sym.TIMES, sym.GT, sym.GE, sym.EQ,
            sym.THEN, sym.ELSE, sym.WHILE, sym.BEGIN, sym.END,
            sym.ID, sym.INT_LIT, sym.TRUE, sym.FALSE,
            sym.INT, sym.BOOL, sym.IF, sym.DO, sym.FOR, sym.PRINT, sym.EOF);

    private TokenNames() {
    }

    // Tên ngắn gọn của loại token, ví dụ 'begin', ';', identifier.
    static String of(int id) {
        switch (id) {
            case sym.BEGIN:   return "'begin'";
            case sym.END:     return "'end'";
            case sym.INT:     return "'int'";
            case sym.BOOL:    return "'bool'";
            case sym.IF:      return "'if'";
            case sym.THEN:    return "'then'";
            case sym.ELSE:    return "'else'";
            case sym.DO:      return "'do'";
            case sym.WHILE:   return "'while'";
            case sym.FOR:     return "'for'";
            case sym.PRINT:   return "'print'";
            case sym.TRUE:    return "'true'";
            case sym.FALSE:   return "'false'";
            case sym.PLUS:    return "'+'";
            case sym.TIMES:   return "'*'";
            case sym.GT:      return "'>'";
            case sym.GE:      return "'>='";
            case sym.EQ:      return "'=='";
            case sym.ASSIGN:  return "'='";
            case sym.LPAREN:  return "'('";
            case sym.RPAREN:  return "')'";
            case sym.LBRACE:  return "'{'";
            case sym.RBRACE:  return "'}'";
            case sym.SEMI:    return "';'";
            case sym.ID:      return "identifier";
            case sym.INT_LIT: return "integer literal";
            case sym.EOF:     return "end of file";
            default:          return sym.terminalNames[id];
        }
    }

    // Mô tả một token cụ thể, ví dụ: identifier 'x'.
    static String describe(Symbol s) {
        if (s.sym == sym.ID) {
            return "identifier '" + s.value + "'";
        }
        if (s.sym == sym.INT_LIT) {
            return "number '" + s.value + "'";
        }
        return of(s.sym);
    }

    // Danh sách token mong đợi, gom nhóm cho dễ đọc thành "statement", "expression", "operator".
    static String expected(List<Integer> ids) {
        Set<Integer> rest = new LinkedHashSet<>(ids);
        rest.remove(sym.error);
        if (rest.size() > 1) {
            rest.remove(sym.EOF);
        }
        List<String> groups = new ArrayList<>();
        if (rest.containsAll(STMT_START)) {
            groups.add("statement");
        }
        if (rest.containsAll(EXPR_START)) {
            groups.add("expression");
        }
        if (rest.containsAll(OPERATORS)) {
            groups.add("operator");
        }
        if (groups.contains("statement")) {
            rest.removeAll(STMT_START);
        }
        if (groups.contains("expression")) {
            rest.removeAll(EXPR_START);
        }
        if (groups.contains("operator")) {
            rest.removeAll(OPERATORS);
        }

        List<String> parts = new ArrayList<>();
        rest.stream()
                .sorted(Comparator.comparingInt(id -> ORDER.contains(id) ? ORDER.indexOf(id) : ORDER.size()))
                .forEach(id -> parts.add(of(id)));
        parts.addAll(groups);
        if (parts.isEmpty()) {
            return "";
        }
        if (parts.size() == 1) {
            return parts.get(0);
        }
        return String.join(", ", parts.subList(0, parts.size() - 1)) + " or " + parts.get(parts.size() - 1);
    }
}
