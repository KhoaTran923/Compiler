package upl;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import java_cup.runtime.ComplexSymbolFactory;
import upl.ast.Ast.*;
import upl.jvm.JasminAssembler;
import upl.jvm.JasminGenerator;
import upl.sema.SemanticAnalyzer;
import upl.sema.SemanticInfo;
import upl.tac.TacGenerator;
import upl.tac.TacInterpreter;
import upl.tac.TacProgram;

/*	Kiểm thử vi sai: sinh ngẫu nhiên chương trình UPL, so output của bộ thông dịch AST độc lập với TAC và JVM.
	--mutate: làm hỏng chương trình, chỉ được báo lỗi chứ không crash; --far: mọi lệnh nhảy dùng goto_w.
*/
public final class FuzzTest {

    private FuzzTest() {
    }

    public static void main(String[] args) throws Exception {
        List<String> rest = new ArrayList<>(Arrays.asList(args));
        boolean mutate = rest.remove("--mutate");
        boolean far = rest.remove("--far");
        int count = rest.size() > 0 ? Integer.parseInt(rest.get(0)) : 2000;
        long firstSeed = rest.size() > 1 ? Long.parseLong(rest.get(1)) : 1;
        checkSizeLimits();

        int compared = 0, rejected = 0, skipped = 0, maxStack = 0, maxLocals = 0;
        long quads = 0;
        for (int i = 0; i < count; i++) {
            long seed = firstSeed + i;
            Generator gen = new Generator(new Random(seed));
            String source = gen.program();
            if (mutate) {
                source = gen.mutate(source);
            }
            Diagnostics diag = new Diagnostics();
            Program ast;
            SemanticInfo info = null;
            try {
                ComplexSymbolFactory factory = new ComplexSymbolFactory();
                ast = new Parser(new Lexer(new StringReader(source), factory, diag), factory, diag).parseProgram();
                if (diag.count() == 0) {
                    info = SemanticAnalyzer.analyze(ast, diag);
                }
            } catch (Throwable t) {
                fail(seed, source, "the compiler crashed during analysis: " + t);
                return;
            }
            if (diag.count() > 0) {
                if (!mutate) {
                    fail(seed, source, "a generated program has errors: " + diag.sorted());
                    return;
                }
                rejected++;
                continue;
            }
            List<String> expected;
            try {
                expected = new AstInterpreter().run(ast);
            } catch (StepLimit e) {
                skipped++;
                continue;
            }
            List<String> tacOutput;
            List<String> jvmOutput;
            JasminGenerator.Result jasmin = null;
            try {
                TacProgram tac = TacGenerator.generate(ast, info);
                quads += tac.code().size();
                tacOutput = TacInterpreter.run(tac, 10_000_000);
                jasmin = JasminGenerator.generate(tac, "Fuzz", "fuzz.upl", far);
                maxStack = Math.max(maxStack, jasmin.maxStack());
                maxLocals = Math.max(maxLocals, jasmin.maxLocals());
                jvmOutput = runOnJvm(JasminAssembler.assemble(jasmin.text(), "Fuzz.j"), "Fuzz");
            } catch (Throwable t) {
                fail(seed, source + (jasmin == null ? "" : "\n" + jasmin.text()), "error while generating or running code: " + t);
                return;
            }
            if (!expected.equals(tacOutput)) {
                fail(seed, source, "outputs differ\n  AST: " + expected + "\n  TAC: " + tacOutput);
                return;
            }
            if (!expected.equals(jvmOutput)) {
                fail(seed, source + "\n" + jasmin.text(), "outputs differ\n  AST: " + expected + "\n  JVM: " + jvmOutput);
                return;
            }
            compared++;
        }

        System.out.printf("Tested %d programs (seeds %d..%d)%s%s.%n", count, firstSeed, firstSeed + count - 1,
                mutate ? ", randomly mutated" : "", far ? ", every jump in far form" : "");
        if (mutate) {
            System.out.printf("  %d programs rejected with error messages (no crashes)%n", rejected);
        }
        System.out.printf("  %d programs ran: TAC and JVM output match the AST interpreter for every program%n", compared);
        if (skipped > 0) {
            System.out.printf("  %d programs skipped because they ran too long%n", skipped);
        }
        System.out.printf("  %d TAC instructions in total; largest .limit stack %d, largest .limit locals %d%n", quads, maxStack, maxLocals);
    }

    private static void fail(long seed, String source, String message) {
        System.out.println("FAILED at seed " + seed + ": " + message);
        System.out.println(source);
        System.exit(1);
    }

    // Nhánh dài hơn 32 KB phải chạy đúng nhờ nhảy xa; mã dài hơn 64 KB phải bị từ chối.
    private static void checkSizeLimits() throws Exception {
        // 5000 lệnh print (35 KB) trong nhánh không bao giờ chạy: mọi lệnh nhảy quanh nó dài hơn 32 KB
        String far = "begin\n    int s = 0;\n    do {\n        if (s == 1) then {\n"
                + "            for (int i = 0; 0 > i; i = i + 1) {\n" + "print(s); ".repeat(5000) + "\n            }\n"
                + "        }\n    } while (s == 1);\n    print(s);\n    print(s + 1);\nend\n";
        List<String> output = runOnJvm(JasminAssembler.assemble(
                JasminGenerator.generate(tac(far), "Far", "far.upl").text(), "Far.j"), "Far");
        if (!output.equals(List.of("0", "1"))) {
            fail(0, far, "program with a branch longer than 32 KB printed wrong output: " + output);
        }
        String huge = "begin\n    int s = 0;\n" + "print(s); ".repeat(10000) + "\nend\n";
        try {
            JasminGenerator.generate(tac(huge), "Huge", "huge.upl");
            fail(0, "(10000 print statements)", "program with more than 64 KB of code was not rejected");
        } catch (IllegalStateException e) {
            if (!e.getMessage().contains("too large")) {
                throw e;
            }
        }
        System.out.println("Large programs: branches longer than 32 KB run correctly; code larger than 64 KB is rejected with a clear message.");
    }

    // Phân tích một chương trình phải hợp lệ rồi sinh TAC.
    private static TacProgram tac(String source) throws Exception {
        Diagnostics diag = new Diagnostics();
        ComplexSymbolFactory factory = new ComplexSymbolFactory();
        Program ast = new Parser(new Lexer(new StringReader(source), factory, diag), factory, diag).parseProgram();
        SemanticInfo info = diag.count() == 0 ? SemanticAnalyzer.analyze(ast, diag) : null;
        if (diag.count() > 0) {
            throw new IllegalStateException("the program has errors: " + diag.sorted());
        }
        return TacGenerator.generate(ast, info);
    }

    // Nạp class từ mảng byte bằng class loader riêng (JVM vẫn chạy verifier), gọi main và thu output.
    private static List<String> runOnJvm(byte[] bytes, String name) throws Exception {
        ClassLoader loader = new ClassLoader(FuzzTest.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String n) throws ClassNotFoundException {
                return n.equals(name) ? defineClass(n, bytes, 0, bytes.length) : super.findClass(n);
            }
        };
        Class<?> type = loader.loadClass(name);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream console = System.out;
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            type.getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } finally {
            System.setOut(console);
        }
        String text = buffer.toString(StandardCharsets.UTF_8);
        return text.isEmpty() ? List.of() : Arrays.asList(text.split("\r?\n"));
    }

    // ===== Sinh chương trình ngẫu nhiên =====

    private static final class Generator {

        private static final String[] NAMES = {"a", "b", "c", "x", "y", "z"};

        private final Random rnd;
        private final StringBuilder sb = new StringBuilder();
        // các phạm vi đang mở: tên biến -> kiểu
        private final List<Map<String, String>> scopes = new ArrayList<>();
        // biến đếm của các vòng lặp đang chạy: không được gán trong thân vòng lặp để vòng lặp luôn dừng
        private final Set<String> frozen = new HashSet<>();
        private int budget;
        private int depth;
        private int counters;

        Generator(Random rnd) {
            this.rnd = rnd;
        }

        String program() {
            sb.append("begin\n");
            scopes.add(new HashMap<>());
            budget = 25 + rnd.nextInt(20);
            int n = 3 + rnd.nextInt(10);
            for (int i = 0; i < n && budget > 0; i++) {
                statement();
            }
            sb.append("end\n");
            return sb.toString();
        }

        private void line(String s) {
            sb.append("    ".repeat(depth + 1)).append(s).append('\n');
        }

        private void statement() {
            budget--;
            int k = depth >= 3 || budget <= 0 ? rnd.nextInt(4) : rnd.nextInt(9);
            switch (k) {
                case 0, 1 -> declaration();
                case 2 -> {
                    List<String> vars = visible(null, true);
                    if (vars.isEmpty()) {
                        declaration();
                    } else {
                        String v = vars.get(rnd.nextInt(vars.size()));
                        line(v + " = " + expr(typeOf(v), 3) + ";");
                    }
                }
                case 3 -> line("print(" + expr(rnd.nextBoolean() ? "int" : "bool", 3) + ");");
                case 4, 5 -> {
                    line("if (" + expr("bool", 3) + ") then {");
                    block();
                    if (rnd.nextBoolean()) {
                        line("} else {");
                        block();
                    }
                    line("}");
                }
                case 6, 7 -> forLoop();
                default -> doWhile();
            }
        }

        private void declaration() {
            Map<String, String> current = scopes.get(scopes.size() - 1);
            List<String> free = new ArrayList<>();
            for (String n : NAMES) {
                if (!current.containsKey(n)) {
                    free.add(n);
                }
            }
            if (free.isEmpty()) {
                line("print(" + expr("int", 2) + ");");
                return;
            }
            String name = free.get(rnd.nextInt(free.size()));
            String type = rnd.nextBoolean() ? "int" : "bool";
            // biểu thức khởi tạo được sinh trước khi thêm biến: tên trùng sẽ trỏ tới biến ở phạm vi ngoài
            String init = rnd.nextInt(10) < 7 ? " = " + expr(type, 3) : "";
            current.put(name, type);
            line(type + " " + name + init + ";");
        }

        private void block() {
            scopes.add(new HashMap<>());
            depth++;
            int n = 1 + rnd.nextInt(4);
            for (int i = 0; i < n; i++) {
                statement();
            }
            depth--;
            scopes.remove(scopes.size() - 1);
        }

        private void forLoop() {
            int bound = rnd.nextInt(5);
            List<String> ints = visible("int", true);
            scopes.add(new HashMap<>());
            String counter;
            if (!ints.isEmpty() && rnd.nextInt(3) == 0) {
                counter = ints.get(rnd.nextInt(ints.size()));
                line("for (" + counter + " = 0; " + bound + " > " + counter + "; " + counter + " = " + counter + " + 1) {");
            } else {
                counter = "i" + (++counters);
                scopes.get(scopes.size() - 1).put(counter, "int");
                line("for (int " + counter + " = 0; " + bound + " > " + counter + "; " + counter + " = " + counter + " + 1) {");
            }
            boolean added = frozen.add(counter);
            block();
            if (added) {
                frozen.remove(counter);
            }
            scopes.remove(scopes.size() - 1);
            line("}");
        }

        private void doWhile() {
            String counter = "d" + (++counters);
            int bound = 1 + rnd.nextInt(4);
            scopes.get(scopes.size() - 1).put(counter, "int");
            line("int " + counter + " = 0;");
            frozen.add(counter);
            line("do {");
            scopes.add(new HashMap<>());
            depth++;
            int n = rnd.nextInt(3);
            for (int i = 0; i < n; i++) {
                statement();
            }
            line(counter + " = " + counter + " + 1;");
            depth--;
            scopes.remove(scopes.size() - 1);
            line("} while (" + bound + " > " + counter + ");");
            frozen.remove(counter);
        }

        // Các biến đang thấy được (biến ở phạm vi trong che biến cùng tên ở ngoài).
        private List<String> visible(String type, boolean assignable) {
            Map<String, String> seen = new LinkedHashMap<>();
            for (int i = scopes.size() - 1; i >= 0; i--) {
                for (Map.Entry<String, String> e : scopes.get(i).entrySet()) {
                    seen.putIfAbsent(e.getKey(), e.getValue());
                }
            }
            List<String> result = new ArrayList<>();
            for (Map.Entry<String, String> e : seen.entrySet()) {
                if ((type == null || e.getValue().equals(type)) && !(assignable && frozen.contains(e.getKey()))) {
                    result.add(e.getKey());
                }
            }
            Collections.sort(result);
            return result;
        }

        private String typeOf(String name) {
            for (int i = scopes.size() - 1; i >= 0; i--) {
                String t = scopes.get(i).get(name);
                if (t != null) {
                    return t;
                }
            }
            throw new IllegalStateException(name);
        }

        private String expr(String type, int d) {
            List<String> vars = visible(type, false);
            if (type.equals("int")) {
                return switch (d <= 0 ? rnd.nextInt(2) : rnd.nextInt(5)) {
                    case 0 -> intLiteral();
                    case 1 -> vars.isEmpty() ? intLiteral() : vars.get(rnd.nextInt(vars.size()));
                    case 2 -> "(" + expr("int", d - 1) + ") + (" + expr("int", d - 1) + ")";
                    case 3 -> "(" + expr("int", d - 1) + ") * (" + expr("int", d - 1) + ")";
                    default -> expr("int", d - 1) + " + " + expr("int", 0);
                };
            }
            return switch (d <= 0 ? rnd.nextInt(2) : rnd.nextInt(6)) {
                case 0 -> rnd.nextBoolean() ? "true" : "false";
                case 1 -> vars.isEmpty() ? "false" : vars.get(rnd.nextInt(vars.size()));
                case 2 -> "(" + expr("int", d - 1) + ") > (" + expr("int", d - 1) + ")";
                case 3 -> "(" + expr("int", d - 1) + ") >= (" + expr("int", d - 1) + ")";
                case 4 -> "(" + expr("int", d - 1) + ") == (" + expr("int", d - 1) + ")";
                default -> "(" + expr("bool", d - 1) + ") == (" + expr("bool", d - 1) + ")";
            };
        }

        private String intLiteral() {
            int k = rnd.nextInt(20);
            if (k == 0) {
                return "2147483647";
            }
            return String.valueOf(k == 1 ? rnd.nextInt(100000) : rnd.nextInt(10));
        }

        // Làm hỏng chương trình: đổi kiểu, đổi tên biến, thay hằng, xóa dòng khai báo.
        String mutate(String source) {
            String[] lines = source.split("\n", -1);
            int times = 1 + rnd.nextInt(3);
            for (int t = 0; t < times; t++) {
                int i = 1 + rnd.nextInt(Math.max(1, lines.length - 3));
                String l = lines[i];
                switch (rnd.nextInt(5)) {
                    case 0 -> l = l.contains("int ") ? l.replaceFirst("int ", "bool ") : l.replaceFirst("bool ", "int ");
                    case 1 -> l = l.replaceFirst("\\b" + NAMES[rnd.nextInt(NAMES.length)] + "\\b", NAMES[rnd.nextInt(NAMES.length)]);
                    case 2 -> l = l.replaceFirst("\\b\\d\\b", rnd.nextBoolean() ? "true" : "false");
                    case 3 -> l = l.replaceFirst("\\btrue\\b|\\bfalse\\b", "7");
                    default -> l = l.contains("int ") || l.contains("bool ") ? "" : l;
                }
                lines[i] = l;
            }
            return String.join("\n", lines);
        }
    }

    // ===== Bộ thông dịch AST độc lập: giá trị là Integer hoặc Boolean, mỗi khối là một bảng biến =====

    private static final class StepLimit extends RuntimeException {
    }

    private static final class AstInterpreter {

        private final Deque<Map<String, Object>> env = new ArrayDeque<>();
        private final List<String> output = new ArrayList<>();
        private long steps;

        List<String> run(Program program) {
            env.push(new HashMap<>());
            statements(program.body());
            return output;
        }

        private void tick() {
            if (++steps > 1_000_000) {
                throw new StepLimit();
            }
        }

        private void statements(List<Stmt> list) {
            for (Stmt s : list) {
                statement(s);
            }
        }

        private void block(Block b) {
            env.push(new HashMap<>());
            statements(b.body());
            env.pop();
        }

        private void statement(Stmt s) {
            tick();
            if (s instanceof VarDecl d) {
                Object value = d.init() != null ? eval(d.init()) : d.type() == Type.INT ? (Object) 0 : (Object) false;
                env.peek().put(d.name(), value);
            } else if (s instanceof Assign a) {
                Object value = eval(a.value());
                scopeOf(a.name()).put(a.name(), value);
            } else if (s instanceof Print p) {
                output.add(String.valueOf(eval(p.value())));
            } else if (s instanceof If i) {
                if ((Boolean) eval(i.cond())) {
                    block(i.thenBlock());
                } else if (i.elseBlock() != null) {
                    block(i.elseBlock());
                }
            } else if (s instanceof DoWhile d) {
                do {
                    tick();
                    block(d.body());
                } while ((Boolean) eval(d.cond()));
            } else if (s instanceof For f) {
                env.push(new HashMap<>());
                if (f.init() != null) {
                    statement(f.init());
                }
                while (f.cond() == null || (Boolean) eval(f.cond())) {
                    tick();
                    block(f.body());
                    if (f.update() != null) {
                        statement(f.update());
                    }
                }
                env.pop();
            } else {
                throw new IllegalStateException("Unknown statement: " + s);
            }
        }

        // Bảng biến gần nhất chứa name (phạm vi trong cùng trước).
        private Map<String, Object> scopeOf(String name) {
            for (Map<String, Object> scope : env) {
                if (scope.containsKey(name)) {
                    return scope;
                }
            }
            throw new IllegalStateException("Undeclared variable: " + name);
        }

        private Object eval(Expr e) {
            if (e instanceof IntLit i) {
                return i.value();
            }
            if (e instanceof BoolLit b) {
                return b.value();
            }
            if (e instanceof Var v) {
                return scopeOf(v.name()).get(v.name());
            }
            Binary b = (Binary) e;
            Object l = eval(b.left());
            Object r = eval(b.right());
            return switch (b.op()) {
                case ADD -> (Integer) l + (Integer) r;
                case MUL -> (Integer) l * (Integer) r;
                case GT -> (Integer) l > (Integer) r;
                case GE -> (Integer) l >= (Integer) r;
                case EQ -> l.equals(r);
            };
        }
    }
}
