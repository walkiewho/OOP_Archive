package archive.filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileExtractor {
    private final Path outputDir;

    public FileExtractor(Path outputDir) {
        this.outputDir = outputDir;
    }

    // В FileExtractor.java
    public void extractFile(String relativePath, byte[] data) throws IOException {
        Path target = outputDir.resolve(relativePath);
        Files.createDirectories(target.getParent());
        Files.write(target, data);
    }

    public void extractDirectory(String relativePath) throws IOException {
        Path target = outputDir.resolve(relativePath);
        Files.createDirectories(target);
    }
}