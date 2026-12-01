package archive.serialization;

import archive.compression.Compression;
import archive.filesystem.FileExtractor;
import archive.model.Checksum;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

public class ArchiveReader {
    private static final byte[] MAGIC = "MYAR".getBytes(StandardCharsets.UTF_8);
    private static final int CURRENT_VERSION = 1;

    public void readAndExtract(String archivePath, Compression compression, FileExtractor extractor) throws IOException {
        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(archivePath)))) {
            byte[] magic = new byte[4];
            dis.readFully(magic);
            if (!java.util.Arrays.equals(magic, MAGIC)) {
                throw new IOException("Invalid archive format");
            }

            int version = dis.readInt();

            if (version != CURRENT_VERSION) throw new IOException("Неподдерживаемая версия архива: " + version);

            int fileCount = dis.readInt();

            for (int i = 0; i < fileCount; i++) {
                int pathLen = dis.readInt();
                byte[] pathBytes = new byte[pathLen];
                dis.readFully(pathBytes);
                String relativePath = new String(pathBytes, StandardCharsets.UTF_8);

                long size = dis.readLong();
                long checksum = dis.readLong();

                byte[] compressedData = new byte[(int) size];
                dis.readFully(compressedData);

                byte[] rawData = compression.decompress(compressedData);
                extractor.extractFile(relativePath, rawData);

                if (Checksum.calcChecksum(Paths.get(relativePath)) != checksum) {
                    throw new IOException("Ошибка: чексумма в файле " + relativePath + "не соответствует заявленной");
                };
            }
        }
    }
}