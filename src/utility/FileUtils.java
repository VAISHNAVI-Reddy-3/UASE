
package utility;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;

public class FileUtils {

    
    public static List<String> read(String path) throws IOException {
        return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
    }

    
    public static void write(String path, List<String> lines) throws IOException {

        Path p = Paths.get(path);

       
        if (p.getParent() != null && !Files.exists(p.getParent())) {
            Files.createDirectories(p.getParent());
        }
        Files.write(p, lines, StandardCharsets.UTF_8);
    }
}