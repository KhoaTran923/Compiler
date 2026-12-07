package upl;

import java.util.List;
import java.util.function.Function;

import upl.Diagnostics.Diagnostic;
import upl.ast.Ast.Type;
import upl.sema.Symbol;
import upl.sema.SymbolTable;
import upl.tac.Addr.Const;
import upl.tac.Op;
import upl.tac.Operand;
import upl.tac.Quad;
import upl.tac.TacProgram;

/*	Nội dung file .log: một đối tượng JSON (ghi bằng UTF-8) gồm đúng năm trường source, status, errors, symbols, tac.
	symbols và tac là null khi giai đoạn tạo ra chúng chưa chạy được; là mảng rỗng khi đã chạy nhưng không có phần tử.
*/
final class JsonLog {

    private JsonLog() {
    }

    /*	source: tên file nguồn; errors: các lỗi theo thứ tự dòng;
    	symbols: bảng ký hiệu (null nếu chưa phân tích ngữ nghĩa); tac: chương trình TAC (null nếu chưa sinh được).
    */
    static String of(String source, boolean success, List<Diagnostic> errors, SymbolTable symbols, TacProgram tac) {
        StringBuilder sb = new StringBuilder("{\n");
        sb.append("  \"source\": ").append(string(source)).append(",\n");
        sb.append("  \"status\": ").append(string(success ? "success" : "failed")).append(",\n");
        sb.append("  \"errors\": ").append(array(errors, JsonLog::error)).append(",\n");
        sb.append("  \"symbols\": ").append(symbols == null ? "null" : array(symbols.symbols(), JsonLog::symbol)).append(",\n");
        sb.append("  \"tac\": ").append(tac == null ? "null" : array(tac.code(), JsonLog::quad)).append('\n');
        sb.append("}\n");
        return sb.toString();
    }

    // {"code": "SEM", "line": 3, "message": "..."}; line là null nếu lỗi không gắn với dòng nào.
    private static String error(Diagnostic d) {
        return "{\"code\": " + string(d.kind().code)
                + ", \"line\": " + (d.line() > 0 ? String.valueOf(d.line()) : "null")
                + ", \"message\": " + string(d.message()) + "}";
    }

    // {"id": "x_1", "name": "x", "type": "int", "scope": "S0", "line": 2}; id là tên nội bộ dùng trong TAC.
    private static String symbol(Symbol s) {
        return "{\"id\": " + string(s.id())
                + ", \"name\": " + string(s.name())
                + ", \"type\": " + string(s.type().keyword)
                + ", \"scope\": " + string("S" + s.scope().id())
                + ", \"line\": " + s.pos().line() + "}";
    }

    // [op, arg1, arg2, result], ví dụ ["ADD", "x_1", 1, "t1"], ["IF_FALSE", "b_1", null, "L1"].
    private static String quad(Quad q) {
        return "[" + string(opName(q.op())) + ", " + operand(q.arg1()) + ", " + operand(q.arg2())
                + ", " + operand(q.result()) + "]";
    }

    // Tên lệnh TAC trong log: tên hằng của enum Op, riêng lệnh chép x = y (COPY) ghi là ASSIGN.
    static String opName(Op op) {
        return op == Op.COPY ? "ASSIGN" : op.name();
    }

    // Hằng int là số, hằng bool là true/false; biến, biến tạm, nhãn là chuỗi; ô trống là null.
    private static String operand(Operand o) {
        if (o == null) {
            return "null";
        }
        if (o instanceof Const c) {
            return c.type() == Type.BOOL ? String.valueOf(c.value() != 0) : String.valueOf(c.value());
        }
        return string(o.toString());
    }

    private static <T> String array(List<T> items, Function<T, String> element) {
        if (items.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < items.size(); i++) {
            sb.append("    ").append(element.apply(items.get(i))).append(i < items.size() - 1 ? ",\n" : "\n");
        }
        return sb.append("  ]").toString();
    }

    // Chuỗi JSON: thoát dấu nháy, gạch chéo ngược và ký tự điều khiển; chữ có dấu giữ nguyên (file ghi bằng UTF-8).
    static String string(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    // ký tự điều khiển và surrogate (nửa lẻ không mã hóa được sang UTF-8) viết bằng mã thoát 4 chữ số hex
                    if (c < 0x20 || Character.isSurrogate(c)) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
