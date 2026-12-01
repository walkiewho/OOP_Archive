package archive.compression;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.nio.charset.StandardCharsets;

public class LzwCompression implements Compression {

    @Override
    public byte[] compress(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }

        // Инициализация словаря всеми возможными однобайтовыми значениями (0-255)
        Map<String, Integer> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put(new String(new byte[]{(byte) i}, StandardCharsets.ISO_8859_1), i);
        }

        String w = "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        for (byte b : data) {
            String k = w + new String(new byte[]{b}, StandardCharsets.ISO_8859_1);
            if (dictionary.containsKey(k)) {
                w = k;
            } else {
                // Записываем код для известной последовательности (16 бит, старший байт первый)
                int code = dictionary.get(w);
                out.write(code >> 8);
                out.write(code & 0xFF);

                // Добавляем новую последовательность в словарь
                dictionary.put(k, dictionary.size());

                // Защита от переполнения 16-битного кода (макс. 65535)
                if (dictionary.size() == 65535) {
                    dictionary.clear();
                    for (int i = 0; i < 256; i++) {
                        dictionary.put(new String(new byte[]{(byte) i}, StandardCharsets.ISO_8859_1), i);
                    }
                }
                w = new String(new byte[]{b}, StandardCharsets.ISO_8859_1);
            }
        }

        // Записываем код для последней оставшейся последовательности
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

        // Инициализация словаря декодера аналогично кодеру
        Map<Integer, String> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put(i, new String(new byte[]{(byte) i}, StandardCharsets.ISO_8859_1));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int i = 0;

        // Чтение первого кода
        int firstCode = (data[i++] & 0xFF) << 8 | (data[i++] & 0xFF);
        if (!dictionary.containsKey(firstCode)) {
            throw new IllegalArgumentException("Некорректный первый код сжатия: " + firstCode);
        }

        String w = dictionary.get(firstCode);
        out.write(w.getBytes(StandardCharsets.ISO_8859_1));

        while (i < data.length) {
            int code = (data[i++] & 0xFF) << 8 | (data[i++] & 0xFF);
            String entry;

            if (dictionary.containsKey(code)) {
                entry = dictionary.get(code);
            } else if (code == dictionary.size()) {
                // Специальный случай LZW: код ссылается на последовательность, которая только что должна быть добавлена
                entry = w + w.charAt(0);
            } else {
                throw new IllegalArgumentException("Некорректный код сжатия: " + code);
            }

            out.write(entry.getBytes(StandardCharsets.ISO_8859_1));

            // Добавляем новую запись в словарь декодера
            dictionary.put(dictionary.size(), w + entry.charAt(0));

            // Синхронная очистка словаря при достижении лимита
            if (dictionary.size() == 65535) {
                dictionary.clear();
                for (int j = 0; j < 256; j++) {
                    dictionary.put(j, new String(new byte[]{(byte) j}, StandardCharsets.ISO_8859_1));
                }
            }

            w = entry;
        }

        return out.toByteArray();
    }
}