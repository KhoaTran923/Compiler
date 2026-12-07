package upl;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import java_cup.runtime.ComplexSymbolFactory;
import upl.Diagnostics.Diagnostic;
import upl.Diagnostics.Kind;
import upl.ast.Ast.Program;
import upl.jvm.JasminAssembler;
import upl.jvm.JasminGenerator;
import upl.sema.SemanticAnalyzer;
import upl.sema.SemanticInfo;
import upl.sema.SymbolTable;
import upl.tac.TacGenerator;
import upl.tac.TacPrinter;
import upl.tac.TacProgram;

//	Chế độ dịch mặc định, dùng cho kiểm thử và chấm tự động: java -jar upl.jar test01.upl
final class Compilation {

    private final Path source;
    private final String fileName;  // tên file nguồn, ví dụ test01.upl
    private final String baseName;  // tên bỏ đuôi, ví dụ test01: tên các file kết quả và tên class
    private final Path tacFile;
    private final Path jFile;
    private final Path classFile;
    private final Path logFile;
    private final Diagnostics diag = new Diagnostics();
    private final List<Path> written = new ArrayList<>();
    private SymbolTable symbols;    // null nếu chưa phân tích ngữ nghĩa được
    private TacProgram tac;         // null nếu chưa sinh được TAC
    private boolean classWritten;

    private Compilation(Path source) {
        this.source = source;
        this.fileName = source.getFileName().toString();
        this.baseName = baseName(fileName);
        // các file kết quả nằm cùng thư mục với file nguồn
        this.tacFile = source.resolveSibling(baseName + ".tac");
        this.jFile = source.resolveSibling(baseName + ".j");
        this.classFile = source.resolveSibling(baseName + ".class");
        this.logFile = source.resolveSibling(baseName + ".log");
    }

    // Dịch một file và in tóm tắt; true nếu dịch thành công và đã ghi đủ file (mã thoát 0).
    static boolean run(Path source, PrintStream out) {
        Compilation c = new Compilation(source);
        out.println("File: " + source);
        c.compile();
        boolean logged = c.writeLog(out);
        c.printSummary(out);
        return c.succeeded() && logged;
    }

    // Bỏ phần đuôi từ dấu chấm cuối cùng: test01.upl -> test01; tên không có đuôi giữ nguyên.
    static String baseName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    private boolean succeeded() {
        return diag.count() == 0 && classWritten;
    }

    // Các giai đoạn

    private void compile() {
        if (!Files.isRegularFile(source)) {
            diag.report(Kind.OTHER, "Source file not found: " + source);
            return;
        }
        if (clashesWithSource() || !removeOldOutputs()) {
            return;
        }
        Program ast = parse();
        // giống Main.analyze: còn lỗi từ vựng/cú pháp thì không phân tích ngữ nghĩa (tránh lỗi dây chuyền)
        if (ast == null || diag.count() > 0) {
            return;
        }
        SemanticInfo sema = step(Kind.SEMANTIC, () -> SemanticAnalyzer.analyze(ast, diag));
        if (sema == null) {
            return;
        }
        symbols = sema.table();  // giữ bảng ký hiệu cho log kể cả khi có lỗi ngữ nghĩa
        if (diag.count() > 0) {
            return;
        }
        tac = step(Kind.TAC, () -> TacGenerator.generate(ast, sema));
        if (tac == null || !write(tacFile, TacPrinter.text(tac).getBytes(StandardCharsets.UTF_8))) {
            return;
        }
        TacProgram code = tac;
        JasminGenerator.Result jasmin = step(Kind.JVM, () -> JasminGenerator.generate(code, baseName, fileName));
        if (jasmin == null || !write(jFile, jasmin.text().getBytes(StandardCharsets.UTF_8))) {
            return;
        }
        byte[] bytes = step(Kind.JVM, () -> JasminAssembler.assemble(jasmin.text(), baseName + ".j"));
        classWritten = bytes != null && write(classFile, bytes);
    }

    // Phân tích từ vựng và cú pháp (parser gọi lexer mỗi khi cần token), dựng AST.
    private Program parse() {
        try (Reader reader = new InputStreamReader(Files.newInputStream(source), StandardCharsets.UTF_8)) {
            ComplexSymbolFactory factory = new ComplexSymbolFactory();
            Parser parser = new Parser(new Lexer(reader, factory, diag), factory, diag);
            Program ast = parser.parseProgram();
            // parser chỉ trả về AST chưa hoàn chỉnh sau khi đã báo lỗi cú pháp; còn lại là lỗi dựng cây
            if (diag.count() == 0 && !ast.complete()) {
                diag.report(Kind.AST, "Could not build a complete AST for the program");
            }
            return ast;
        } catch (Throwable e) {
            failed(frontEndKind(e), e);
            return null;
        }
    }

    private interface Step<T> {
        T run() throws Exception;
    }

    // Chạy một giai đoạn; nếu nó ném lỗi thì ghi lỗi với mã của giai đoạn đó và trả về null.
    private <T> T step(Kind kind, Step<T> step) {
        try {
            return step.run();
        } catch (Throwable e) {
            failed(kind, e);
            return null;
        }
    }

    /* Lỗi bất ngờ khi đọc mã nguồn được phân loại theo nơi phát sinh: 
    trong lexer là LEX, trong hành động dựng nút AST của parser là AST, trong phần còn lại của parser là SYN.
    */
    private static Kind frontEndKind(Throwable e) {
        for (StackTraceElement frame : e.getStackTrace()) {
            String c = frame.getClassName();
            if (c.equals("upl.Lexer")) {
                return Kind.LEXICAL;
            }
            if (c.startsWith("upl.CUP$Parser$actions") || c.startsWith("upl.ast.")) {
                return Kind.AST;
            }
            if (c.startsWith("upl.")) {
                return Kind.SYNTAX;
            }
        }
        return Kind.SYNTAX;
    }

    private void failed(Kind kind, Throwable e) {
        if (e instanceof IOException) {
            diag.report(Kind.OTHER, "File read/write error: " + e);
        } else if (e instanceof StackOverflowError) {
            // các bước phân tích và sinh mã đệ quy theo độ sâu của biểu thức
            diag.report(kind, "Expression too long or nested too deeply for the compiler");
        } else if (e instanceof IllegalStateException && e.getMessage() != null) {
            // lỗi có chủ đích của các giai đoạn, ví dụ chương trình vượt giới hạn 64 KB mã lệnh của JVM
            diag.report(kind, e.getMessage());
        } else {
            diag.report(kind, "Internal compiler error: " + e);
        }
    }

    // File kết quả

    // File nguồn có đuôi .tac, .j, .class hoặc .log thì file kết quả sẽ ghi đè lên nó: không dịch.
    private boolean clashesWithSource() {
        for (String ext : List.of(".tac", ".j", ".class", ".log")) {
            if (fileName.equalsIgnoreCase(baseName + ext)) {
                diag.report(Kind.OTHER, "Source file " + fileName + " has the same name as the output file " + baseName + ext
                        + " (use the .upl extension for source files)");
                return true;
            }
        }
        return false;
    }

    // Xóa .tac, .j, .class của lần dịch trước, để thư mục chỉ còn những file mà lần dịch này sinh ra được.
    private boolean removeOldOutputs() {
        for (Path file : List.of(tacFile, jFile, classFile)) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                diag.report(Kind.OTHER, "Cannot delete the old output file " + file + ": " + e);
                return false;
            }
        }
        return true;
    }

    private boolean write(Path file, byte[] content) {
        try {
            Files.write(file, content);
            written.add(file);
            return true;
        } catch (IOException e) {
            diag.report(Kind.OTHER, "Cannot write file " + file + ": " + e);
            return false;
        }
    }

    // Log JSON được ghi cho mọi lần dịch, trừ khi không thể (file nguồn tên .log, thư mục không tồn tại...).
    private boolean writeLog(PrintStream out) {
        if (fileName.equalsIgnoreCase(baseName + ".log")) {
            return false;
        }
        String json = JsonLog.of(fileName, succeeded(), diag.sorted(), symbols, tac);
        try {
            Files.writeString(logFile, json, StandardCharsets.UTF_8);
            written.add(logFile);
            return true;
        } catch (IOException e) {
            out.println("Cannot write log file " + logFile + ": " + e);
            return false;
        }
    }

    private void printSummary(PrintStream out) {
        List<Diagnostic> errors = diag.sorted();
        if (errors.isEmpty()) {
            out.println("Result: compilation succeeded.");
        } else {
            out.printf("Result: compilation failed with %d error(s)%n", errors.size());
            for (Diagnostic d : errors) {
                out.println("  [" + d.kind().code + "] " + d);
            }
        }
        if (!written.isEmpty()) {
            out.println("Generated: " + String.join(", ", written.stream().map(p -> p.getFileName().toString()).toList()));
        }
        if (succeeded()) {
            Path dir = source.toAbsolutePath().getParent();
            String cp = dir.toString().contains(" ") ? "\"" + dir + "\"" : dir.toString();
            out.println("Run with: java -cp " + cp + " " + baseName);
        }
        out.println();
    }
}
