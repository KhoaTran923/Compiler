package upl;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import upl.Diagnostics.Diagnostic;
import upl.jvm.JasminAssembler;
import upl.jvm.JasminGenerator;
import upl.jvm.JvmRunner;
import upl.tac.TacGenerator;
import upl.tac.TacInterpreter;
import upl.tac.TacProgram;

/*	Bộ kiểm thử: chạy mọi file .upl trong thư mục, so với các dòng expect-errors, expect-lines, expect-output.
	Chương trình đúng được chạy hai lần (thông dịch TAC và trên JVM); --report ghi bảng kết quả ra Markdown.
*/
final class TestRunner {

    private static final PrintStream out = System.out;
    private static final Pattern EXPECT_ERRORS = Pattern.compile("expect-errors:\\s*(\\d+)");
    private static final Pattern EXPECT_LINES = Pattern.compile("expect-lines:([ \\t\\d]*)");
    private static final Pattern EXPECT_OUTPUT = Pattern.compile("expect-output:(.*)");
    private static final Duration JVM_TIMEOUT = Duration.ofSeconds(20);
    // thứ tự và tên các nhóm ví dụ trong báo cáo, theo thứ tự các bước của trình biên dịch
    private static final Map<String, String> GROUPS = new LinkedHashMap<>();

    static {
        GROUPS.put("lexer_errors", "Lexical errors");
        GROUPS.put("syntax_errors", "Syntax errors");
        GROUPS.put("semantic_errors", "Semantic errors");
        GROUPS.put("valid", "Valid programs (run by the TAC interpreter and on the JVM)");
        GROUPS.put("large", "Large programs (JVM code size limits)");
    }

    // Kết quả kiểm thử một file; tacOutput, jvmOutput là null nếu không chạy.
    private record Outcome(Path file, String description, int expectedErrors, List<Integer> expectedLines,
            List<String> expectedOutput, List<Diagnostic> diagnostics, List<String> tacOutput,
            List<String> jvmOutput, List<String> problems) {

        boolean passed() {
            return problems.isEmpty();
        }
    }

    private TestRunner() {
    }

    // Chạy toàn bộ ví dụ trong dir; nếu report khác null thì ghi bảng kết quả ra file đó.
    static boolean run(Path dir, Path report) throws Exception {
        List<Path> files = Main.uplFiles(dir);
        List<Outcome> outcomes = new ArrayList<>();
        // các file .class sinh ra khi kiểm thử được để trong thư mục tạm, xóa khi xong
        Path classDir = Files.createTempDirectory("upl-test");
        try {
            for (Path file : files) {
                Outcome o = check(file, classDir);
                outcomes.add(o);
                out.printf("[%s] %-48s %s%n", o.passed() ? "PASS" : "FAIL", dir.relativize(file), summary(o));
                if (!o.passed()) {
                    o.problems().forEach(p -> out.println("       " + p));
                    o.diagnostics().forEach(d -> out.println("  " + d));
                }
            }
        } finally {
            try (Stream<Path> walk = Files.walk(classDir)) {
                for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(p);
                }
            }
        }
        long passed = outcomes.stream().filter(Outcome::passed).count();
        out.printf("%nResult: %d/%d files passed%n", passed, files.size());
        if (report != null) {
            writeReport(dir, report, outcomes);
            out.println("Result table written to " + report);
        }
        return passed == files.size();
    }

    private static Outcome check(Path file, Path classDir) throws Exception {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        Main.Result r = Main.analyze(file);
        List<Diagnostic> diagnostics = r.diag().sorted();
        int expectedErrors = expectedErrors(text);
        List<Integer> expectedLines = expectedLines(text);
        List<String> expectedOutput = expectedOutput(text);
        List<String> problems = new ArrayList<>();
        if (diagnostics.size() != expectedErrors) {
            problems.add("error count differs from the expected count");
        }
        if (expectedLines != null && !expectedLines.equals(lines(diagnostics))) {
            problems.add("expected error lines " + expectedLines + ", actual " + lines(diagnostics));
        }
        List<String> tacOutput = null;
        List<String> jvmOutput = null;
        if (expectedOutput != null && diagnostics.isEmpty()) {
            TacProgram tac = TacGenerator.generate(r.ast(), r.sema());
            tacOutput = output("TAC", expectedOutput, problems, () -> TacInterpreter.run(tac, Main.MAX_STEPS));
            jvmOutput = output("JVM", expectedOutput, problems, () -> runOnJvm(tac, file, classDir));
        }
        return new Outcome(file, description(text), expectedErrors, expectedLines, expectedOutput, diagnostics,
                tacOutput, jvmOutput, problems);
    }

    private static String summary(Outcome o) {
        StringBuilder s = new StringBuilder(String.format("expected %d error(s), actual %d", o.expectedErrors(), o.diagnostics().size()));
        if (o.expectedLines() != null && o.passed()) {
            s.append(", lines match");
        }
        if (o.expectedOutput() != null && o.passed()) {
            s.append(String.format("; TAC and JVM output match (%d value(s))", o.expectedOutput().size()));
        }
        return s.toString();
    }

    private interface OutputSource {
        List<String> get() throws Exception;
    }

    // Chạy chương trình, so output với mong đợi; trả về output thực tế (null nếu không chạy được).
    private static List<String> output(String what, List<String> expected, List<String> problems, OutputSource source) {
        try {
            List<String> got = source.get();
            if (!got.equals(expected)) {
                problems.add("expected " + what + " output " + expected + ", actual " + got);
            }
            return got;
        } catch (Exception e) {
            problems.add("error while running " + what + ": " + e.getMessage());
            return null;
        }
    }

    private static List<String> runOnJvm(TacProgram tac, Path file, Path classDir) throws Exception {
        String name = JasminGenerator.className(file.getFileName().toString());
        byte[] bytes = JasminAssembler.assemble(Main.jasmin(tac, file).text(), name + ".j");
        Files.write(classDir.resolve(name + ".class"), bytes);
        JvmRunner.Output o = JvmRunner.run(classDir, name, JVM_TIMEOUT);
        if (o.exitCode() != 0) {
            throw new IllegalStateException("JVM exited with code " + o.exitCode() + ": " + String.join(" | ", o.lines()));
        }
        return o.lines();
    }

    // Đọc các dòng expect-... và mô tả trong file ví dụ

    private static int expectedErrors(String text) {
        Matcher m = EXPECT_ERRORS.matcher(text);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private static List<Integer> expectedLines(String text) {
        Matcher m = EXPECT_LINES.matcher(text);
        if (!m.find()) {
            return null;
        }
        return Arrays.stream(m.group(1).trim().split("\\s+")).filter(s -> !s.isEmpty())
                .map(Integer::valueOf).sorted().toList();
    }

    private static List<String> expectedOutput(String text) {
        Matcher m = EXPECT_OUTPUT.matcher(text);
        List<String> values = null;
        while (m.find()) {
            if (values == null) {
                values = new ArrayList<>();
            }
            Arrays.stream(m.group(1).trim().split("\\s+")).filter(s -> !s.isEmpty()).forEach(values::add);
        }
        return values;
    }

    private static List<Integer> lines(List<Diagnostic> diagnostics) {
        return diagnostics.stream().map(Diagnostic::line).toList();
    }

    // Mô tả file: comment đầu tiên trước begin (trừ dòng expect-...), không có thì lấy comment cuối file.
    static String description(String text) {
        List<String> lines = Arrays.asList(text.split("\r?\n"));
        int begin = 0;
        while (begin < lines.size() && !lines.get(begin).trim().startsWith("begin")) {
            begin++;
        }
        String found = firstComment(lines.subList(0, begin));
        if (found.isEmpty()) {
            List<String> tail = new ArrayList<>(lines.subList(Math.max(0, lines.size() - 3), lines.size()));
            Collections.reverse(tail);
            found = firstComment(tail);
        }
        return found;
    }

    private static String firstComment(List<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String s = lines.get(i).trim();
            if (s.contains("expect-")) {
                continue;
            }
            if (s.startsWith("//")) {
                // nhiều dòng // liền nhau là một đoạn mô tả: ghép lại thành một câu
                StringBuilder text = new StringBuilder();
                for (int j = i; j < lines.size(); j++) {
                    String t = lines.get(j).trim();
                    if (!t.startsWith("//") || t.contains("expect-")) {
                        break;
                    }
                    text.append(' ').append(t.substring(2).trim());
                }
                return text.toString().trim().replaceAll("\\s+", " ");
            }
            if (s.startsWith("/*")) {
                // dòng mở comment có thể trống (ví dụ "/**"): lấy dòng đầu tiên có nội dung
                for (int j = i; j < lines.size(); j++) {
                    String text = lines.get(j).trim().replaceFirst("^/?\\*+", "").replaceFirst("\\*/$", "").trim();
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            }
        }
        return "";
    }

    // Bảng kết quả dạng Markdown

    private static void writeReport(Path dir, Path report, List<Outcome> outcomes) throws IOException {
        long passed = outcomes.stream().filter(Outcome::passed).count();
        StringBuilder md = new StringBuilder();
        md.append("# UPL compiler test results\n\n");
        md.append(String.format("Generated by `run.bat --test %s --report %s` on %s. Result: **%d/%d files passed**.\n\n",
                dir, report, LocalDate.now(), passed, outcomes.size()));
        md.append("Valid programs are run twice: by interpreting the TAC and by running the generated `.class` file on the JVM. ");
        md.append("Both outputs must match the expected output written in the file.\n");

        Map<String, List<Outcome>> byGroup = new LinkedHashMap<>();
        GROUPS.keySet().forEach(g -> byGroup.put(g, new ArrayList<>()));
        for (Outcome o : outcomes) {
            byGroup.computeIfAbsent(group(dir, o.file()), g -> new ArrayList<>()).add(o);
        }
        for (Map.Entry<String, List<Outcome>> e : byGroup.entrySet()) {
            if (e.getValue().isEmpty()) {
                continue;
            }
            md.append("\n## ").append(GROUPS.getOrDefault(e.getKey(), e.getKey())).append("\n\n");
            boolean runs = e.getValue().stream().anyMatch(o -> o.expectedOutput() != null);
            if (runs) {
                md.append("| File | What is tested | Expected output | Actual output | Result |\n");
            } else {
                md.append("| File | What is tested | Expected errors | Actual errors | Result |\n");
            }
            md.append("|---|---|---|---|---|\n");
            for (Outcome o : e.getValue()) {
                String expected = runs ? values(o.expectedOutput()) : errors(o.expectedErrors(), o.expectedLines());
                String actual = runs ? actualOutput(o) : errors(o.diagnostics().size(), lines(o.diagnostics()));
                md.append(String.format("| `%s` | %s | %s | %s | %s |\n", o.file().getFileName(), cell(o.description()),
                        cell(expected), cell(actual), o.passed() ? "Pass" : "**Fail**"));
            }
        }

        md.append("\n## Reported errors\n");
        for (Outcome o : outcomes) {
            if (o.diagnostics().isEmpty()) {
                continue;
            }
            md.append("\n### `").append(dir.relativize(o.file()).toString().replace('\\', '/')).append("`\n\n```\n");
            o.diagnostics().forEach(d -> md.append(d).append('\n'));
            md.append("```\n");
        }
        Path parent = report.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(report, md, StandardCharsets.UTF_8);
    }

    private static String group(Path dir, Path file) {
        Path rel = dir.relativize(file);
        return rel.getNameCount() > 1 ? rel.getName(0).toString() : "";
    }

    private static String errors(int count, List<Integer> lines) {
        if (count == 0) {
            return "no errors";
        }
        String s = count + " error(s)";
        if (lines != null) {
            s += " (lines " + String.join(", ", lines.stream().map(String::valueOf).toList()) + ")";
        }
        return s;
    }

    private static String values(List<String> values) {
        return values == null ? "" : values.isEmpty() ? "(prints nothing)" : String.join(" ", values);
    }

    private static String actualOutput(Outcome o) {
        if (o.expectedOutput() == null) {
            return errors(o.diagnostics().size(), lines(o.diagnostics()));
        }
        if (o.tacOutput() != null && o.tacOutput().equals(o.jvmOutput())) {
            return "TAC and JVM: " + values(o.tacOutput());
        }
        return "TAC: " + (o.tacOutput() == null ? "run failed" : values(o.tacOutput()))
                + "<br>JVM: " + (o.jvmOutput() == null ? "run failed" : values(o.jvmOutput()));
    }

    private static String cell(String s) {
        return s.replace("|", "\\|");
    }
}
