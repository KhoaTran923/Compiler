package upl;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import java_cup.runtime.ComplexSymbolFactory.Location;
import upl.ast.Ast.Pos;

// Thu thập lỗi từ vựng, cú pháp và ngữ nghĩa để báo cáo tất cả cùng lúc.
public final class Diagnostics {

    public enum Kind {
        LEXICAL("Lỗi từ vựng"),
        SYNTAX("Lỗi cú pháp"),
        SEMANTIC("Lỗi ngữ nghĩa");

        final String label;

        Kind(String label) {
            this.label = label;
        }
    }

    public record Diagnostic(Kind kind, int line, int column, String message) {
        @Override
        public String toString() {
            return String.format("%s [dòng %d, cột %d]: %s", kind.label, line, column, message);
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

    private void add(Kind kind, Location at, String message) {
        int line = at == null ? 0 : at.getLine();
        int column = at == null ? 0 : at.getColumn();
        items.add(new Diagnostic(kind, line, column, message));
    }

    public List<Diagnostic> sorted() {
        List<Diagnostic> copy = new ArrayList<>(items);
        copy.sort(Comparator.comparingInt(Diagnostic::line).thenComparingInt(Diagnostic::column));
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
