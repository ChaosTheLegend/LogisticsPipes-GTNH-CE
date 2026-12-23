package logisticspipes;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * BuildCraft is optional: only the proxy and the BC late mixins may reference its classes. A BC reference anywhere
 * else compiles fine and then crashes a game without BC, so this test reads the compiled classes' constant pools.
 */
class BuildCraftIsolationTest {

    private static final String[] ALLOWED = { "logisticspipes/proxy/", "logisticspipes/mixins/late/buildcraft/" };

    @Test
    void onlyProxyAndBcMixinsReferenceBuildCraft() throws Exception {
        URL marker = getClass().getClassLoader().getResource("logisticspipes/LogisticsPipes.class");
        assertTrue(marker != null && "file".equals(marker.getProtocol()), "main classes not found as files: " + marker);
        Path root = Paths.get(marker.toURI()).getParent().getParent();

        List<String> offenders = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".class"))::iterator) {
                String name = root.relativize(file).toString().replace('\\', '/');
                if (isAllowed(name)) {
                    continue;
                }
                String ref = firstBuildCraftReference(file);
                if (ref != null) {
                    offenders.add(name + " -> " + ref);
                }
            }
        }
        assertTrue(offenders.isEmpty(), "BuildCraft used outside the proxy:\n" + String.join("\n", offenders));
    }

    private static boolean isAllowed(String name) {
        for (String prefix : ALLOWED) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /** The first class reference or descriptor in the constant pool that names a BuildCraft class, or null. */
    private static String firstBuildCraftReference(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file); DataInputStream data = new DataInputStream(in)) {
            data.readInt(); // magic
            data.readUnsignedShort(); // minor
            data.readUnsignedShort(); // major
            int count = data.readUnsignedShort();
            for (int i = 1; i < count; i++) {
                int tag = data.readUnsignedByte();
                switch (tag) {
                    case 1: // Utf8
                        String text = data.readUTF();
                        if (text.startsWith("buildcraft/") || text.contains("Lbuildcraft/")) {
                            return text;
                        }
                        break;
                    case 3: // Integer
                    case 4: // Float
                    case 9: // Fieldref
                    case 10: // Methodref
                    case 11: // InterfaceMethodref
                    case 12: // NameAndType
                    case 18: // InvokeDynamic
                        data.skipBytes(4);
                        break;
                    case 5: // Long
                    case 6: // Double
                        data.skipBytes(8);
                        i++;
                        break;
                    case 7: // Class
                    case 8: // String
                    case 16: // MethodType
                        data.skipBytes(2);
                        break;
                    case 15: // MethodHandle
                        data.skipBytes(3);
                        break;
                    default:
                        throw new IOException("unknown constant pool tag " + tag + " in " + file);
                }
            }
        }
        return null;
    }
}
