package upl.jvm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/*	Chạy class đã sinh trong một máy ảo Java riêng, đúng như khi người dùng gõ "java -cp thư_mục Tên".
	Class được nạp qua classpath nên luôn đi qua bộ kiểm tra bytecode (verifier) của JVM.
*/
public final class JvmRunner {

    public record Output(int exitCode, List<String> lines) {
    }

    private JvmRunner() {
    }

    // Chạy và thu toàn bộ output; dừng hẳn tiến trình nếu chạy quá thời gian cho phép.
    public static Output run(Path classDir, String className, Duration timeout) throws IOException, InterruptedException {
        Path log = Files.createTempFile("upl-run", ".txt");
        try {
            Process p = command(classDir, className).redirectErrorStream(true).redirectOutput(log.toFile()).start();
            if (!p.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                p.destroyForcibly().waitFor();
                throw new IllegalStateException("execution exceeded " + timeout.toSeconds() + " seconds (possible infinite loop)");
            }
            return new Output(p.exitValue(), Files.readAllLines(log, StandardCharsets.UTF_8));
        } finally {
            Files.deleteIfExists(log);
        }
    }

    // Chạy với output in thẳng ra console hiện tại; trả về mã thoát.
    public static int runInConsole(Path classDir, String className) throws IOException, InterruptedException {
        return command(classDir, className).inheritIO().start().waitFor();
    }

    private static ProcessBuilder command(Path classDir, String className) {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        return new ProcessBuilder(java, "-cp", classDir.toAbsolutePath().toString(), className);
    }
}
