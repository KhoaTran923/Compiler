package upl.jvm;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

//  Dịch mã Jasmin thành class file bằng Jasmin 2.4. Jasmin được nạp bằng class loader riêng và gọi qua reflection.
public final class JasminAssembler {

    private static ClassLoader loader;

    private JasminAssembler() {
    }

    public static byte[] assemble(String source, String fileName) throws Exception {
        try {
            Class<?> type = loader().loadClass("jasmin.ClassFile");
            Object classFile = type.getConstructor().newInstance();
            type.getMethod("readJasmin", Reader.class, String.class, boolean.class)
                    .invoke(classFile, new StringReader(source), fileName, false);
            int errors = (Integer) type.getMethod("errorCount").invoke(classFile);
            if (errors > 0) {
                throw new IllegalStateException("Jasmin báo " + errors + " lỗi khi dịch " + fileName);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            type.getMethod("write", OutputStream.class).invoke(classFile, bytes);
            return bytes.toByteArray();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Jasmin không dịch được " + fileName + ": " + e.getCause(), e.getCause());
        }
    }

    private static synchronized ClassLoader loader() throws Exception {
        if (loader == null) {
            Path jar = jarPath();
            if (!Files.isRegularFile(jar)) {
                throw new IllegalStateException("Không tìm thấy " + jar + " (Jasmin 2.4, cần để sinh file .class)");
            }
            loader = new URLClassLoader(new URL[] {jar.toUri().toURL()}, ClassLoader.getPlatformClassLoader());
        }
        return loader;
    }

    private static Path jarPath() throws Exception {
        String path = System.getProperty("upl.jasmin");
        if (path != null) {
            return Path.of(path);
        }
        Path classes = Path.of(JasminAssembler.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return classes.getParent().resolve("lib").resolve("jasmin-2.4.jar");
    }
}
