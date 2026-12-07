package upl;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import java_cup.runtime.ComplexSymbolFactory.Location;
import upl.ast.Ast.Pos;

/*	Thu thập lỗi của mọi giai đoạn để báo cáo tất cả cùng lúc.
	Mỗi loại lỗi có một mã phân loại (code) dùng trong file log JSON: LEX, SYN, AST, SEM, TAC, JVM, OPT, OTH.
*/
public final class Diagnostics {

    public enum Kind {
        LEXICAL("LEX", "Lexical error"),
        SYNTAX("SYN", "Syntax error"),
        AST("AST", "AST construction error"),
        SEMANTIC("SEM", "Semantic error"),
        TAC("TAC", "TAC generation error"),
        JVM("JVM", "Java bytecode generation error"),
        OPTIMIZATION("OPT", "Optimization error"),  // dự phòng: trình biên dịch chưa có bước tối ưu
        OTHER("OTH", "Other error");

        public final String code;
        final String label;

        Kind(String code, String label) {
            this.code = code;
            this.label = label;
        }
    }

    // line = 0 nghĩa là lỗi không gắn với vị trí nào trong mã nguồn (lỗi khi sinh mã, đọc/ghi file...).
    public record Diagnostic(Kind kind, int line, int column, String message) {
        @Override
        public String toString() {
            if (line == 0) {
                return kind.label + ": " + message;
            }
            return String.format("%s [line %d, column %d]: %s", kind.label, line, column, message);
        }
    }

    private final List<Diagnostic> items = new ArrayList<>();

    public void lexical(Location at, String message) {
        add(Kind.LEXICAL, at, message);
    }

    public void syntax(Location at, String message) {
        add(Kind.SYNTAX, at, message);
    }

    public void semantic(Pos at, String message) {
        items.add(new Diagnostic(Kind.SEMANTIC, at.line(), at.column(), message));
    }

    // Lỗi không có vị trí trong mã nguồn, ví dụ chương trình quá lớn cho JVM hay không ghi được file kết quả.
    public void report(Kind kind, String message) {
        items.add(new Diagnostic(kind, 0, 0, message));
    }

    private void add(Kind kind, Location at, String message) {
        int line = at == null ? 0 : at.getLine();
        int column = at == null ? 0 : at.getColumn();
        items.add(new Diagnostic(kind, line, column, message));
    }

    // Theo thứ tự dòng/cột; lỗi không có vị trí đứng cuối, giữ thứ tự phát sinh.
    public List<Diagnostic> sorted() {
        List<Diagnostic> copy = new ArrayList<>(items);
        copy.sort(Comparator.comparingInt((Diagnostic d) -> d.line() == 0 ? Integer.MAX_VALUE : d.line())
                .thenComparingInt(Diagnostic::column));
        return copy;
    }

    public int count() {
        return items.size();
    }

    public long count(Kind kind) {
        return items.stream().filter(d -> d.kind() == kind).count();
    }

    public void print(PrintStream out) {
        for (Diagnostic d : sorted()) {
            out.println("  " + d);
        }
    }
}
