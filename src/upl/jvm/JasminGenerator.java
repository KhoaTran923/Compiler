package upl.jvm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import upl.ast.Ast.Type;
import upl.tac.Addr;
import upl.tac.Addr.Const;
import upl.tac.Op;
import upl.tac.Operand;
import upl.tac.Quad;
import upl.tac.TacProgram;

/*	Sinh mã Jasmin từ TAC: mỗi lệnh TAC thành một đoạn lệnh JVM bắt đầu và kết thúc với stack rỗng.
	Biến và biến tạm nằm trong slot biến cục bộ; bool là int 0/1; print gọi System.out.println.
*/
public final class JasminGenerator {

    // giới hạn của JVM cho mã lệnh của một phương thức
    private static final int MAX_CODE = 65535;

    // Mã Jasmin cùng hai giới hạn đã tính cho phương thức main.
    public record Result(String text, int maxStack, int maxLocals) {
    }

    private final SlotAllocator slots;
    private final List<Insn> code = new ArrayList<>();
    private int compareCount;

    private JasminGenerator(SlotAllocator slots) {
        this.slots = slots;
    }

    public static Result generate(TacProgram program, String className, String sourceName) {
        return generate(program, className, sourceName, false);
    }

    // alwaysFar = true: luôn dùng dạng nhảy xa, để kiểm thử phép biến đổi này trên chương trình nhỏ.
    public static Result generate(TacProgram program, String className, String sourceName, boolean alwaysFar) {
        JasminGenerator g = new JasminGenerator(new SlotAllocator(program));
        for (Quad q : program.code()) {
            g.translate(q);
        }
        g.code.add(Insn.op("return", 0, 0));
        List<Insn> code = alwaysFar || hasFarJump(g.code) ? farJumps(g.code) : g.code;
        int size = code.stream().mapToInt(Insn::size).sum();
        if (size > MAX_CODE) {
            throw new IllegalStateException(String.format("Chương trình quá lớn: phương thức main cần tới %d byte mã lệnh,"
                    + " vượt giới hạn %d byte của JVM", size, MAX_CODE));
        }
        int maxStack = StackAnalyzer.maxStack(code);
        int maxLocals = g.slots.maxLocals();

        StringBuilder sb = new StringBuilder();
        sb.append("; Sinh bởi trình biên dịch UPL từ ").append(sourceName).append('\n');
        sb.append(classDeclaration(className));
        sb.append(".super java/lang/Object\n\n");
        sb.append(".method public <init>()V\n");
        sb.append("    .limit stack 1\n");
        sb.append("    .limit locals 1\n");
        sb.append("    aload_0\n");
        sb.append("    invokespecial java/lang/Object/<init>()V\n");
        sb.append("    return\n");
        sb.append(".end method\n\n");
        sb.append(".method public static main([Ljava/lang/String;)V\n");
        sb.append("    .limit stack ").append(maxStack).append('\n');
        sb.append("    .limit locals ").append(maxLocals).append('\n');
        for (String line : g.slots.describe(program)) {
            sb.append("    ; ").append(line).append('\n');
        }
        for (Insn insn : code) {
            sb.append(insn).append('\n');
        }
        sb.append(".end method\n");
        return new Result(sb.toString(), maxStack, maxLocals);
    }

    //	Tên class lấy từ tên file, thêm tiền tố Upl_ nếu không bắt đầu bằng chữ in hoa để không trùng từ khóa của Jasmin hay Java (vốn viết thường), ví dụ file return.upl.
    public static String className(String fileName) {
        String name = fileName.replaceFirst("\\.upl$", "").replaceAll("[^A-Za-z0-9_]", "_");
        boolean upper = !name.isEmpty() && name.charAt(0) >= 'A' && name.charAt(0) <= 'Z';
        return upper ? name : "Upl_" + name;
    }

    // Khai báo Class
    private static String classDeclaration(String className) {
        if (className.matches("[A-Z][A-Za-z0-9_]*")) {
            return ".class public " + className + "\n";
        }
        if (!isUsableClassName(className)) {
            throw new IllegalStateException("Tên '" + className + "' không dùng được làm tên class Java"
                    + " (không được rỗng, chứa khoảng trắng hoặc các ký tự . ; [ / \\ ' \" =)");
        }
        String version = isJavaIdentifier(className) ? "" : ".bytecode 49.0\n";
        return version + ".class public '" + className + "'\n";
    }

    // . ; [ / không được có trong tên class của JVM; ' " = \ và khoảng trắng Jasmin không đọc được.
    private static boolean isUsableClassName(String name) {
        return !name.isEmpty() && name.codePoints().noneMatch(c -> ".;[/\\'\"=".indexOf(c) >= 0
                || Character.isWhitespace(c) || Character.isISOControl(c) || Character.isSpaceChar(c));
    }

    private static boolean isJavaIdentifier(String name) {
        int[] cps = name.codePoints().toArray();
        if (!Character.isJavaIdentifierStart(cps[0])) {
            return false;
        }
        for (int c : cps) {
            if (!Character.isJavaIdentifierPart(c)) {
                return false;
            }
        }
        return true;
    }

    // Nhảy xa

    // Có lệnh nhảy nào vượt offset 16 bit (±32767 byte) không, tính theo kích thước tối đa của lệnh.
    private static boolean hasFarJump(List<Insn> code) {
        Map<String, Integer> labels = new HashMap<>();
        int[] offset = new int[code.size()];
        int pc = 0;
        for (int i = 0; i < code.size(); i++) {
            offset[i] = pc;
            if (code.get(i).kind() == Insn.Kind.LABEL) {
                labels.put(code.get(i).text(), pc);
            }
            pc += code.get(i).size();
        }
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).isJump()) {
                int distance = labels.get(code.get(i).arg()) - offset[i];
                if (distance < Short.MIN_VALUE || distance > Short.MAX_VALUE) {
                    return true;
                }
            }
        }
        return false;
    }

    // Đổi mọi lệnh nhảy sang dạng nhảy xa như javac: goto L thành goto_w L, if_xx L thành if_(ngược xx) FARn; goto_w L; FARn:
    private static List<Insn> farJumps(List<Insn> code) {
        List<Insn> result = new ArrayList<>();
        int count = 0;
        for (Insn insn : code) {
            if (!insn.isJump()) {
                result.add(insn);
            } else if (insn.text().startsWith("goto")) {
                result.add(Insn.op("goto_w", insn.arg(), 0, 0));
            } else {
                String skip = "FAR" + (++count);
                result.add(Insn.op(negate(insn.text()), skip, insn.pop(), 0));
                result.add(Insn.op("goto_w", insn.arg(), 0, 0));
                result.add(Insn.label(skip));
            }
        }
        return result;
    }

    private static String negate(String jump) {
        return switch (jump) {
            case "ifeq" -> "ifne";
            case "ifne" -> "ifeq";
            case "if_icmpeq" -> "if_icmpne";
            case "if_icmpne" -> "if_icmpeq";
            case "if_icmplt" -> "if_icmpge";
            case "if_icmpge" -> "if_icmplt";
            case "if_icmpgt" -> "if_icmple";
            case "if_icmple" -> "if_icmpgt";
            default -> throw new IllegalArgumentException("Không phải lệnh nhảy có điều kiện: " + jump);
        };
    }

    private void translate(Quad q) {
        if (q.op() == Op.LABEL) {
            code.add(Insn.label(q.result().toString()));
            return;
        }
        code.add(Insn.comment(q.toString()));
        switch (q.op()) {
            case COPY -> {
                load(q.arg1());
                store(q.result());
            }
            case ADD, MUL -> {
                load(q.arg1());
                load(q.arg2());
                code.add(Insn.op(q.op() == Op.ADD ? "iadd" : "imul", 2, 1));
                store(q.result());
            }
            case GT, GE, EQ -> compare(q);
            case GOTO -> code.add(Insn.op("goto", q.result().toString(), 0, 0));
            case IF -> {
                load(q.arg1());
                code.add(Insn.op("ifne", q.result().toString(), 1, 0));
            }
            case IF_FALSE -> {
                load(q.arg1());
                code.add(Insn.op("ifeq", q.result().toString(), 1, 0));
            }
            case IF_GT, IF_GE, IF_EQ, IF_LT, IF_LE, IF_NE -> {
                load(q.arg1());
                load(q.arg2());
                code.add(Insn.op("if_icmp" + condition(q.op()), q.result().toString(), 2, 0));
            }
            case PRINT -> print(q.arg1());
            default -> throw new IllegalStateException("Lệnh TAC không xác định: " + q);
        }
    }

    // x = y relop z: so sánh rồi đẩy 1 (đúng) hoặc 0 (sai) lên stack, sau đó lưu vào x.
    private void compare(Quad q) {
        int n = ++compareCount;
        String yes = "CMP" + n + "_TRUE";
        String end = "CMP" + n + "_END";
        load(q.arg1());
        load(q.arg2());
        code.add(Insn.op("if_icmp" + condition(q.op()), yes, 2, 0));
        code.add(Insn.op("iconst_0", 0, 1));
        code.add(Insn.op("goto", end, 0, 0));
        code.add(Insn.label(yes));
        code.add(Insn.op("iconst_1", 0, 1));
        code.add(Insn.label(end));
        store(q.result());
    }

    private static String condition(Op op) {
        return switch (op) {
            case GT, IF_GT -> "gt";
            case GE, IF_GE -> "ge";
            case EQ, IF_EQ -> "eq";
            case IF_LT -> "lt";
            case IF_LE -> "le";
            case IF_NE -> "ne";
            default -> throw new IllegalArgumentException("Không phải phép so sánh: " + op);
        };
    }

    private void print(Addr value) {
        code.add(Insn.op("getstatic", "java/lang/System/out Ljava/io/PrintStream;", 0, 1));
        load(value);
        String descriptor = value.type() == Type.BOOL ? "(Z)V" : "(I)V";
        code.add(Insn.op("invokevirtual", "java/io/PrintStream/println" + descriptor, 2, 0));
    }

    private void load(Addr a) {
        if (a instanceof Const c) {
            pushConstant(c.value());
            return;
        }
        int slot = slots.slot(a);
        code.add(slot <= 3 ? Insn.op("iload_" + slot, 0, 1) : Insn.op("iload", String.valueOf(slot), 0, 1));
    }

    private void store(Operand target) {
        int slot = slots.slot((Addr) target);
        code.add(slot <= 3 ? Insn.op("istore_" + slot, 1, 0) : Insn.op("istore", String.valueOf(slot), 1, 0));
    }

    // Đẩy hằng bằng lệnh ngắn nhất: iconst (-1..5), bipush (1 byte), sipush (2 byte), hoặc ldc.
    private void pushConstant(int v) {
        if (v >= -1 && v <= 5) {
            code.add(Insn.op(v == -1 ? "iconst_m1" : "iconst_" + v, 0, 1));
        } else if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) {
            code.add(Insn.op("bipush", String.valueOf(v), 0, 1));
        } else if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) {
            code.add(Insn.op("sipush", String.valueOf(v), 0, 1));
        } else {
            code.add(Insn.op("ldc", String.valueOf(v), 0, 1));
        }
    }
}
