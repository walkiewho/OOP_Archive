package archive.filesystem;

import archive.model.ArchiveEntry;
import archive.model.Archive;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;


public class FileCollector {
    public Archive collect(List<String> paths) throws IOException {
        Archive archive = new Archive();
        for (String pathStr : paths) {
            Path path = Paths.get(pathStr);
            if (Files.isDirectory(path)) {
                Files.walk(path).filter(Files::isRegularFile).forEach(p -> {
                    try {
                        System.out.println("Добавлен файл " + p);
                        archive.addEntry(new ArchiveEntry(p.toString()));
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
            } else {
                System.out.println("Добавлен файл " + pathStr);
                archive.addEntry(new ArchiveEntry(pathStr));
            }
        }
        return archive;
    }
}
