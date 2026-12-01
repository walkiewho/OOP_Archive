package archive;

import archive.compression.*;
import archive.filesystem.*;
import archive.model.*;
import archive.serialization.*;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;


public class Archiver {

    public void createArchive(List<String> inputPaths, String outputPath, Compression compression) throws IOException {
        FileCollector collector = new FileCollector();

        Archive archive = collector.collect(inputPaths);

        ArchiveWriter writer = new ArchiveWriter();
        writer.write(archive, compression, outputPath);

        System.out.println("Архив создан в " + outputPath);
    }

    public void extractArchive(String archivePath, String outputDir, Compression compression) throws IOException {
        ArchiveReader reader = new ArchiveReader();
        FileExtractor extractor = new FileExtractor(Paths.get(outputDir));
        reader.readAndExtract(archivePath, compression, extractor);

        System.out.println("Архив распакован в " + outputDir);
    }

    public static void main(String[] args) {
        Archiver archiver = new Archiver();
        Compression rle = new RleCompression();

        try {
            List<String> filesToArchive = Arrays.asList("test_folder", "file.txt");
            archiver.createArchive(filesToArchive, "archive.myar", rle);

            archiver.extractArchive("archive.myar", "extracted_directory", rle);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        Compression lzw = new RleCompression();

        try {
            List<String> filesToArchive = Arrays.asList("test_folder", "file.txt");
            archiver.createArchive(filesToArchive, "archive_lzw.myar", lzw);

            archiver.extractArchive("archive.myar", "extracted_directory_lzw", rle);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}