package upl.jvm;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;

//  Dịch mã Jasmin thành class file bằng Jasmin 2.4. Jasmin được nạp bằng class loader riêng và gọi qua reflection.
public final class JasminAssembler {

    private static final String BUNDLED_JAR = "/lib/jasmin-2.4.jar";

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
                throw new IllegalStateException("Jasmin reported " + errors + " error(s) while assembling " + fileName);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            type.getMethod("write", OutputStream.class).invoke(classFile, bytes);
            return bytes.toByteArray();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Jasmin could not assemble " + fileName + ": " + e.getCause(), e.getCause());
        }
    }

    private static synchronized ClassLoader loader() throws Exception {
        if (loader == null) {
            Path jar = jarPath();
            if (Files.isRegularFile(jar)) {
                loader = new URLClassLoader(new URL[] {jar.toUri().toURL()}, ClassLoader.getPlatformClassLoader());
            } else {
                // upl.jar mang sẵn một bản jasmin-2.4.jar bên trong, nên vẫn dịch được khi upl.jar được chép đi một mình
                InputStream bundled = JasminAssembler.class.getResourceAsStream(BUNDLED_JAR);
                if (bundled == null) {
                    throw new IllegalStateException("Cannot find " + jar + " (Jasmin 2.4 is required to generate .class files)");
                }
                loader = new BundledJarLoader(bundled);
            }
        }
        return loader;
    }

    /*	Class loader đọc các lớp của Jasmin từ jar nằm bên trong upl.jar, không cần giải nén ra đĩa.
    	Giống URLClassLoader ở trên, cha của nó là platform class loader nên không thấy CUP 11b của trình biên dịch.
    */
    private static final class BundledJarLoader extends ClassLoader {

        private final Map<String, byte[]> classes = new HashMap<>();

        BundledJarLoader(InputStream jar) throws IOException {
            super(ClassLoader.getPlatformClassLoader());
            try (JarInputStream in = new JarInputStream(jar)) {
                for (JarEntry entry = in.getNextJarEntry(); entry != null; entry = in.getNextJarEntry()) {
                    if (entry.getName().endsWith(".class")) {
                        classes.put(entry.getName(), in.readAllBytes());
                    }
                }
            }
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            byte[] bytes = classes.get(name.replace('.', '/') + ".class");
            if (bytes == null) {
                throw new ClassNotFoundException(name);
            }
            return defineClass(name, bytes, 0, bytes.length);
        }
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
