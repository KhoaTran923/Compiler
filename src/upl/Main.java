package upl;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import java_cup.runtime.ComplexSymbolFactory;
import java_cup.runtime.ComplexSymbolFactory.ComplexSymbol;
import java_cup.runtime.Symbol;
import upl.ast.Ast.Program;
import upl.ast.AstPrinter;
import upl.jvm.JasminAssembler;
import upl.jvm.JasminGenerator;
import upl.jvm.JvmRunner;
import upl.sema.SemanticAnalyzer;
import upl.sema.SemanticInfo;
import upl.sema.SymbolTable;
import upl.tac.TacGenerator;
import upl.tac.TacInterpreter;
import upl.tac.TacPrinter;
import upl.tac.TacProgram;

// Chương trình chính: các chế độ chạy xem usage(); có thể truyền thư mục thay cho file .upl.
public final class Main {

    private static final PrintStream out = System.out;
    // số lệnh TAC tối đa khi chạy thử, để không bị treo nếu chương trình lặp vô hạn
    static final long MAX_STEPS = 10_000_000;
    // stack 64 MB cho luồng chạy trình biên dịch (các bước phân tích và sinh mã đệ quy theo độ sâu của biểu thức);
    // "java -jar upl.jar" không truyền được -Xss64m như run.bat nên stack được đặt ngay khi tạo luồng
    private static final long STACK_SIZE = 64L << 20;

    private Main() {
    }

    // Kết quả phân tích một file; sema = null khi còn lỗi từ vựng/cú pháp nên chưa phân tích ngữ nghĩa.
    record Result(Program ast, Diagnostics diag, Parser parser, SemanticInfo sema) {
    }

    public static void main(String[] args) throws Throwable {
        Throwable[] failure = new Throwable[1];
        Thread worker = new Thread(null, () -> {
            try {
                run(args);
            } catch (Throwable e) {
                failure[0] = e;
            }
        }, "upl", STACK_SIZE);
        worker.start();
        worker.join();
        if (failure[0] != null) {
            throw failure[0];
        }
    }

    private static void run(String[] args) throws Exception {
        if (args.length == 0 || args[0].equals("--help") || args[0].equals("-h")) {
            usage();
            System.exit(args.length == 0 ? 2 : 0);
        }
        boolean hasMode = args[0].startsWith("-");
        String mode = hasMode ? args[0] : "";
        List<String> rest = new ArrayList<>(Arrays.asList(args).subList(hasMode ? 1 : 0, args.length));
        Path outDir = takeOption(rest, "-d", "build");
        Path report = takeOption(rest, "--report", null);
        boolean ok;
        switch (mode) {
            case "" -> ok = compileAll(rest);
            case "--ast" -> ok = forEachFile(rest, Main::printAnalysis);
            case "--tokens" -> ok = forEachFile(rest, Main::printTokens);
            case "--symbols" -> ok = forEachFile(rest, Main::printSymbols);
            case "--tac" -> ok = forEachFile(rest, file -> printTac(file, false));
            case "--quads" -> ok = forEachFile(rest, file -> printTac(file, true));
            case "--run-tac" -> ok = forEachFile(rest, Main::runTac);
            case "--jasmin" -> ok = forEachFile(rest, Main::printJasmin);
            case "--compile" -> ok = forEachFile(rest, file -> compileToFiles(file, outDir) != null);
            case "--exec" -> ok = forEachFile(rest, file -> exec(file, outDir));
            case "--test" -> ok = runTests(rest, report);
            default -> {
                out.println("Không có chế độ " + mode);
                usage();
                System.exit(2);
                return;
            }
        }
        System.exit(ok ? 0 : 1);
    }

    private static void usage() {
        out.println("Cách dùng (có thể thay file.upl bằng một thư mục chứa các file .upl):");
        out.println("  java -jar upl.jar file.upl ...   dịch đầy đủ, ghi file.tac, file.j, file.class và file.log (JSON)");
        out.println("  run file.upl ...                 cạnh file nguồn; mã thoát 0 nếu dịch thành công, 1 nếu có lỗi");
        out.println("  run --ast file.upl ...           phân tích từ vựng, cú pháp, ngữ nghĩa; in lỗi và AST");
        out.println("  run --tokens file.upl ...        chỉ chạy bộ phân tích từ vựng, in danh sách token");
        out.println("  run --symbols file.upl ...       in bảng ký hiệu (các phạm vi và biến)");
        out.println("  run --tac file.upl ...           in mã trung gian TAC");
        out.println("  run --quads file.upl ...         in TAC dạng bảng bộ bốn (op, arg1, arg2, result)");
        out.println("  run --run-tac file.upl ...       chạy TAC bằng bộ thông dịch, in kết quả");
        out.println("  run --jasmin file.upl ...        in mã Jasmin");
        out.println("  run --compile file.upl [-d dir]  ghi file .tac, .j, .class vào dir (mặc định build)");
        out.println("  run --exec file.upl [-d dir]     dịch như --compile rồi chạy file .class trên JVM");
        out.println("  run --test examples [--report f] chạy toàn bộ ví dụ, so với kết quả mong đợi;");
        out.println("                                   --report ghi bảng kết quả ra file Markdown f");
    }

    // Lấy giá trị của tùy chọn name (ví dụ "-d build") ra khỏi danh sách tham số; không có thì dùng fallback.
    private static Path takeOption(List<String> args, String name, String fallback) {
        int i = args.indexOf(name);
        if (i < 0 || i + 1 >= args.size()) {
            return fallback == null ? null : Path.of(fallback);
        }
        Path value = Path.of(args.get(i + 1));
        args.subList(i, i + 2).clear();
        return value;
    }

    private interface FileAction {
        boolean run(Path file) throws Exception;
    }

    private static boolean forEachFile(List<String> args, FileAction action) throws Exception {
        if (args.isEmpty()) {
            usage();
            return false;
        }
        boolean ok = true;
        for (String arg : args) {
            Path path;
            try {
                path = Path.of(arg);
            } catch (InvalidPathException e) {
                // Java trên Windows đọc tham số theo bảng mã ANSI nên chữ có dấu có thể thành '?'
                out.println("Tên file không hợp lệ: " + arg + " (hãy dùng tên không dấu, hoặc truyền thư mục chứa file)");
                ok = false;
                continue;
            }
            if (Files.isDirectory(path)) {
                for (Path file : uplFiles(path)) {
                    ok &= runSafely(action, file);
                }
            } else if (Files.isRegularFile(path)) {
                ok &= runSafely(action, path);
            } else {
                out.println("Không tìm thấy file: " + path);
                ok = false;
            }
        }
        return ok;
    }

    // Chế độ mặc định: dịch từng file bằng Compilation. File không tồn tại vẫn được xử lý để ghi .log (lỗi OTH).
    private static boolean compileAll(List<String> args) throws Exception {
        if (args.isEmpty()) {
            usage();
            return false;
        }
        boolean ok = true;
        for (String arg : args) {
            Path path;
            try {
                path = Path.of(arg);
            } catch (InvalidPathException e) {
                out.println("Tên file không hợp lệ: " + arg + " (hãy dùng tên không dấu, hoặc truyền thư mục chứa file)");
                ok = false;
                continue;
            }
            if (Files.isDirectory(path)) {
                for (Path file : uplFiles(path)) {
                    ok &= Compilation.run(file, out);
                }
            } else {
                ok &= Compilation.run(path, out);
            }
        }
        return ok;
    }

    // Báo lỗi sinh mã (chương trình quá lớn, lỗi ghi file...) của một file rồi xử lý tiếp các file khác.
    private static boolean runSafely(FileAction action, Path file) throws Exception {
        try {
            return action.run(file);
        } catch (IllegalStateException | IOException e) {
            out.println("Lỗi: " + (e instanceof IOException ? e.toString() : e.getMessage()));
            out.println();
            return false;
        } catch (StackOverflowError e) {
            // các bước phân tích và sinh mã đệ quy theo độ sâu của biểu thức
            out.println("Lỗi: biểu thức quá dài hoặc lồng nhau quá sâu, trình biên dịch không xử lý được");
            out.println();
            return false;
        }
    }

    private static boolean runTests(List<String> args, Path report) throws Exception {
        if (args.size() != 1) {
            usage();
            return false;
        }
        Path dir = Path.of(args.get(0));
        if (!Files.exists(dir)) {
            out.println("Không tìm thấy thư mục: " + dir);
            return false;
        }
        return TestRunner.run(dir, report);
    }

    static List<Path> uplFiles(Path dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir)) {
            return walk.filter(p -> p.toString().endsWith(".upl")).sorted().toList();
        }
    }

    private static Reader open(Path file) throws IOException {
        return new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8);
    }

    // Phân tích

    // Phân tích từ vựng và cú pháp; nếu không có lỗi thì phân tích ngữ nghĩa tiếp.
    static Result analyze(Path file) throws Exception {
        Diagnostics diag = new Diagnostics();
        ComplexSymbolFactory factory = new ComplexSymbolFactory();
        try (Reader reader = open(file)) {
            Lexer lexer = new Lexer(reader, factory, diag);
            Parser parser = new Parser(lexer, factory, diag);
            Program ast = parser.parseProgram();
            SemanticInfo sema = diag.count() == 0 ? SemanticAnalyzer.analyze(ast, diag) : null;
            return new Result(ast, diag, parser, sema);
        }
    }

    private static boolean printAnalysis(Path file) throws Exception {
        header(file);
        Result r = analyze(file);
        printDiagnostics(r);
        out.println();
        out.println("AST:");
        out.print(AstPrinter.print(r.ast()));
        out.println();
        return r.diag().count() == 0;
    }

    private static void printDiagnostics(Result r) {
        Diagnostics diag = r.diag();
        if (diag.count() == 0) {
            out.println("Kết quả: chương trình hợp lệ, không có lỗi.");
            return;
        }
        out.printf("Kết quả: phát hiện %d lỗi (%d lỗi từ vựng, %d lỗi cú pháp, %d lỗi ngữ nghĩa)%n",
                diag.count(), diag.count(Diagnostics.Kind.LEXICAL), diag.count(Diagnostics.Kind.SYNTAX),
                diag.count(Diagnostics.Kind.SEMANTIC));
        diag.print(out);
        if (r.parser().stoppedAt() != null) {
            out.println("  (Parser không thể phục hồi sau lỗi cuối cùng nên đã dừng;"
                    + " AST bên dưới chỉ gồm các câu lệnh đọc được trước đó.)");
        }
        if (r.sema() == null) {
            out.println("  (Chưa phân tích ngữ nghĩa vì chương trình còn lỗi từ vựng hoặc cú pháp.)");
        }
    }

    private static boolean printTokens(Path file) throws Exception {
        header(file);
        Diagnostics diag = new Diagnostics();
        int count = 0;
        try (Reader reader = open(file)) {
            Lexer lexer = new Lexer(reader, new ComplexSymbolFactory(), diag);
            out.printf("%-9s %-9s %s%n", "Vị trí", "Token", "Giá trị");
            out.printf("%-9s %-9s %s%n", "-------", "-------", "-------");
            for (Symbol s = lexer.next_token(); s.sym != sym.EOF; s = lexer.next_token()) {
                ComplexSymbol c = (ComplexSymbol) s;
                String at = c.xleft.getLine() + ":" + c.xleft.getColumn();
                out.printf("%-9s %-9s %s%n", at, sym.terminalNames[s.sym], s.value);
                count++;
            }
        }
        out.println();
        out.printf("Tổng cộng %d token, %d lỗi từ vựng%n", count, diag.count());
        diag.print(out);
        out.println();
        return diag.count() == 0;
    }

    private static boolean printSymbols(Path file) throws Exception {
        header(file);
        Result r = analyze(file);
        printDiagnostics(r);
        if (r.sema() != null) {
            SymbolTable table = r.sema().table();
            out.println();
            out.printf("Bảng ký hiệu: %d biến, %d phạm vi%n", table.symbols().size(), table.scopeCount());
            out.print(table.print());
        }
        out.println();
        return r.diag().count() == 0;
    }

    // Sinh mã trung gian

    // Phân tích rồi sinh TAC; nếu chương trình còn lỗi thì in lỗi và trả về null.
    private static TacProgram compile(Path file) throws Exception {
        Result r = analyze(file);
        if (r.diag().count() > 0) {
            printDiagnostics(r);
            out.println("Không sinh mã vì chương trình còn lỗi.");
            out.println();
            return null;
        }
        return TacGenerator.generate(r.ast(), r.sema());
    }

    private static boolean printTac(Path file, boolean quads) throws Exception {
        header(file);
        TacProgram tac = compile(file);
        if (tac == null) {
            return false;
        }
        out.print(quads ? TacPrinter.quads(tac) : TacPrinter.text(tac));
        out.println();
        return true;
    }

    private static boolean runTac(Path file) throws Exception {
        header(file);
        TacProgram tac = compile(file);
        if (tac == null) {
            return false;
        }
        try {
            TacInterpreter.run(tac, MAX_STEPS).forEach(out::println);
        } catch (IllegalStateException e) {
            out.println("Lỗi khi chạy TAC: " + e.getMessage());
            return false;
        }
        out.println();
        return true;
    }

    // Sinh mã đích

    static JasminGenerator.Result jasmin(TacProgram tac, Path file) {
        String fileName = file.getFileName().toString();
        return JasminGenerator.generate(tac, JasminGenerator.className(fileName), fileName);
    }

    private static boolean printJasmin(Path file) throws Exception {
        header(file);
        TacProgram tac = compile(file);
        if (tac == null) {
            return false;
        }
        out.print(jasmin(tac, file).text());
        out.println();
        return true;
    }

    // Ghi Tên.tac, Tên.j, Tên.class vào outDir; trả về tên class, hoặc null nếu chương trình có lỗi.
    private static String compileToFiles(Path file, Path outDir) throws Exception {
        header(file);
        TacProgram tac = compile(file);
        if (tac == null) {
            return null;
        }
        String name = JasminGenerator.className(file.getFileName().toString());
        JasminGenerator.Result j = jasmin(tac, file);
        byte[] bytes = JasminAssembler.assemble(j.text(), name + ".j");
        Files.createDirectories(outDir);
        Path tacFile = outDir.resolve(name + ".tac");
        Path jFile = outDir.resolve(name + ".j");
        Path classFile = outDir.resolve(name + ".class");
        Files.writeString(tacFile, TacPrinter.text(tac), StandardCharsets.UTF_8);
        Files.writeString(jFile, j.text(), StandardCharsets.UTF_8);
        Files.write(classFile, bytes);
        String dir = outDir.toString().contains(" ") ? "\"" + outDir + "\"" : outDir.toString();
        return name;
    }

    private static boolean exec(Path file, Path outDir) throws Exception {
        String name = compileToFiles(file, outDir);
        if (name == null) {
            return false;
        }
        out.println("Output:");
        out.flush();
        int exit = JvmRunner.runInConsole(outDir, name);
        out.println();
        return exit == 0;
    }

    private static void header(Path file) {
        out.println("File: " + file);
    }
}
