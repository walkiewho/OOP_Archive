package archive.model;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Checksum {
    private static final int BUFFER_SIZE = 8192;

    private static final long FNV_OFFSET_BASIS = 0xcbf29ce484222325L;
    private static final long FNV_PRIME = 0x100000001b3L;

    public static long calcChecksum(Path filePath) throws IOException {
        long hash = FNV_OFFSET_BASIS;
        byte[] buffer = new byte[BUFFER_SIZE];

        try (InputStream in = new BufferedInputStream(Files.newInputStream(filePath))) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {
                    hash ^= (buffer[i] & 0xff);
                    hash *= FNV_PRIME;
                }
            }
        }
        return hash;
    }
}