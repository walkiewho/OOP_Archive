package archive.model;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class ArchiveEntry {
    private final Path filePath;
    private final long checksum;


    public ArchiveEntry(String filePath) throws IOException {
        this.filePath = getPath(filePath);
        this.checksum = Checksum.calcChecksum(this.filePath);

    }

    private Path getPath(String filePathString) throws FileNotFoundException {
        Path filePath = Paths.get(filePathString);

        if (Files.exists(filePath)) {
            return filePath;
        } else {
            throw new FileNotFoundException("No file or path");
        }
    }


    private long getFileSize() throws IOException {
        return Files.size(this.filePath);
    }

    public Path getFilePath() { return filePath; }
    public long getChecksum() { return checksum; }
}
