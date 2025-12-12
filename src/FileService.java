import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

public class FileService {

    private static final Pattern WORD_SPLIT = Pattern.compile("\\s+");

    /**
     * Завдання 1:
     * Прочитати файл і знайти рядок з максимальною кількістю слів.
     */
    public TextAnalysisResult findLineWithMaxWords(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new FileNotFoundException("Файл не знайдено: " + filePath);
        }

        String maxLine = null;
        int maxWords = 0;
        int maxLineNumber = -1;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = WORD_SPLIT.split(trimmed);
                int count = 0;
                for (String p : parts) {
                    if (!p.isEmpty()) {
                        count++;
                    }
                }
                if (count > maxWords) {
                    maxWords = count;
                    maxLine = line;
                    maxLineNumber = lineNumber;
                }
            }
        }

        if (maxLine == null) {
            maxLine = "";
        }

        return new TextAnalysisResult(filePath, maxLine, maxWords, maxLineNumber);
    }

    /**
     * Вимога: серіалізація за замовчуванням, об’єктні потоки
     */
    public void saveObjectToFile(String filePath, Serializable object) throws IOException {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(object);
        }
    }

    public Object readObjectFromFile(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(filePath))) {
            return ois.readObject();
        }
    }

    // ====== ШИФРУВАННЯ / ДЕШИФРУВАННЯ ЧЕРЕЗ FilterReader / FilterWriter ======

    /**
     * Клас-обгортка для шифрування: замінюємо кожен символ на (символ + keyCode).
     */
    public static class ShiftCipherWriter extends FilterWriter {

        private final int keyCode;

        public ShiftCipherWriter(Writer out, char key) {
            super(out);
            this.keyCode = (int) key;
        }

        @Override
        public void write(int c) throws IOException {
            int encrypted = c + keyCode;
            super.write(encrypted);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            for (int i = off; i < off + len; i++) {
                write(cbuf[i]);
            }
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            for (int i = off; i < off + len; i++) {
                write(str.charAt(i));
            }
        }
    }

    /**
     * Клас-обгортка для дешифрування: замінюємо (символ - keyCode).
     */
    public static class ShiftCipherReader extends FilterReader {

        private final int keyCode;

        public ShiftCipherReader(Reader in, char key) {
            super(in);
            this.keyCode = (int) key;
        }

        @Override
        public int read() throws IOException {
            int c = super.read();
            if (c == -1) {
                return -1;
            }
            return c - keyCode;
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            int read = 0;
            for (int i = 0; i < len; i++) {
                int ch = read();
                if (ch == -1) {
                    if (read == 0) {
                        return -1;
                    }
                    break;
                }
                cbuf[off + i] = (char) ch;
                read++;
            }
            return read;
        }
    }

    /**
     * a) метод шифрування: читаємо з inFile, пишемо в outFile використовуючи ShiftCipherWriter.
     */
    public void encryptFile(String inputFile, String outputFile, char key) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(inputFile), StandardCharsets.UTF_8));
             ShiftCipherWriter writer = new ShiftCipherWriter(
                     new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8),
                     key)) {

            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                writer.write(buffer, 0, read);
            }
        }
    }

    /**
     * b) метод дешифрування: читаємо з зашифрованого файлу через ShiftCipherReader.
     */
    public void decryptFile(String inputFile, String outputFile, char key) throws IOException {
        try (ShiftCipherReader reader = new ShiftCipherReader(
                new InputStreamReader(new FileInputStream(inputFile), StandardCharsets.UTF_8),
                key);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {

            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                writer.write(buffer, 0, read);
            }
        }
    }
}
