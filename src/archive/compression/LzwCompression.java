package archive.compression;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.nio.charset.StandardCharsets;

public class LzwCompression implements Compression {

    @Override
    public byte[] compress(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }

        Map<String, Integer> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put(new String(new byte[]{(byte) i}, StandardCharsets.UTF_8), i);
        }

        String w = "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        for (byte b : data) {
            String k = w + new String(new byte[]{b}, StandardCharsets.UTF_8);
            if (dictionary.containsKey(k)) {
                w = k;
            } else {
                int code = dictionary.get(w);
                out.write(code >> 8);
                out.write(code & 0xFF);

                dictionary.put(k, dictionary.size());

                if (dictionary.size() == 65535) {
                    dictionary.clear();
                    for (int i = 0; i < 256; i++) {
                        dictionary.put(new String(new byte[]{(byte) i}, StandardCharsets.UTF_8), i);
                    }
                }
                w = new String(new byte[]{b}, StandardCharsets.UTF_8);
            }
        }

        if (!w.isEmpty()) {
            int code = dictionary.get(w);
            out.write(code >> 8);
            out.write(code & 0xFF);
        }

        return out.toByteArray();
    }

    @Override
    public byte[] decompress(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }
        if (data.length % 2 != 0) {
            throw new IllegalArgumentException("Некорректная длина сжатых данных: ожидается четное количество байт");
        }

        Map<Integer, String> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put(i, new String(new byte[]{(byte) i}, StandardCharsets.UTF_8));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int i = 0;
        
        int firstCode = (data[i++] & 0xFF) << 8 | (data[i++] & 0xFF);
        if (!dictionary.containsKey(firstCode)) {
            throw new IllegalArgumentException("Некорректный первый код сжатия: " + firstCode);
        }

        String w = dictionary.get(firstCode);
        try {
            out.write(w.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        while (i < data.length) {
            int code = (data[i++] & 0xFF) << 8 | (data[i++] & 0xFF);
            String entry;

            if (dictionary.containsKey(code)) {
                entry = dictionary.get(code);
            } else if (code == dictionary.size()) {
                entry = w + w.charAt(0);
            } else {
                throw new IllegalArgumentException("Некорректный код сжатия: " + code);
            }

            try {
                out.write(entry.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            dictionary.put(dictionary.size(), w + entry.charAt(0));
            
            if (dictionary.size() == 65535) {
                dictionary.clear();
                for (int j = 0; j < 256; j++) {
                    dictionary.put(j, new String(new byte[]{(byte) j}, StandardCharsets.UTF_8));
                }
            }

            w = entry;
        }

        return out.toByteArray();
    }
}