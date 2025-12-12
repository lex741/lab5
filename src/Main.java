import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        FileService fileService = new FileService();
        TagCounter tagCounter = new TagCounter();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Лабораторна 5 =====");
            System.out.println("1) Знайти рядок з максимальною кількістю слів у файлі");
            System.out.println("2) Зашифрувати файл");
            System.out.println("3) Дешифрувати файл");
            System.out.println("4) Порахувати теги на сторінці по URL");
            System.out.println("0) Вихід");
            System.out.print("Обери пункт меню: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleMaxWordsInFile(scanner, fileService);
                case "2" -> handleEncrypt(scanner, fileService);
                case "3" -> handleDecrypt(scanner, fileService);
                case "4" -> handleTagStats(scanner, fileService, tagCounter);
                case "0" -> {
                    System.out.println("Завершення роботи.");
                    return;
                }
                default -> System.out.println("Невірний вибір, спробуй ще раз.");
            }
        }
    }

    // ====== Меню 1: Рядок з максимальною кількістю слів ======
    private static void handleMaxWordsInFile(Scanner scanner, FileService fileService) {
        try {
            System.out.print("Введи шлях до вхідного файлу: ");
            String inputPath = scanner.nextLine().trim();

            TextAnalysisResult result = fileService.findLineWithMaxWords(inputPath);
            System.out.println("Результат:");
            System.out.println(result);

            System.out.print("Введи шлях до файлу для збереження результату (або порожньо, щоб не зберігати): ");
            String savePath = scanner.nextLine().trim();
            if (!savePath.isEmpty()) {
                fileService.saveObjectToFile(savePath, result);
                System.out.println("Результат збережено через об’єктний потік.");
            }

        } catch (IOException e) {
            System.out.println("Помилка роботи з файлом: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неочікувана помилка: " + e.getMessage());
        }
    }

    // ====== Меню 2: Шифрування ======
    private static void handleEncrypt(Scanner scanner, FileService fileService) {
        try {
            System.out.print("Введи шлях до вхідного текстового файлу: ");
            String inputPath = scanner.nextLine().trim();

            System.out.print("Введи шлях до вихідного (зашифрованого) файлу: ");
            String outputPath = scanner.nextLine().trim();

            System.out.print("Введи ключовий символ для шифрування (один символ): ");
            String keyStr = scanner.nextLine();
            if (keyStr.isEmpty()) {
                System.out.println("Ключ не може бути порожнім.");
                return;
            }
            char key = keyStr.charAt(0);

            fileService.encryptFile(inputPath, outputPath, key);
            System.out.println("Файл успішно зашифровано.");

        } catch (IOException e) {
            System.out.println("Помилка I/O при шифруванні: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неочікувана помилка: " + e.getMessage());
        }
    }

    // ====== Меню 3: Дешифрування ======
    private static void handleDecrypt(Scanner scanner, FileService fileService) {
        try {
            System.out.print("Введи шлях до зашифрованого файлу: ");
            String inputPath = scanner.nextLine().trim();

            System.out.print("Введи шлях до вихідного (дешифрованого) файлу: ");
            String outputPath = scanner.nextLine().trim();

            System.out.print("Введи ключовий символ для дешифрування (той самий, що й при шифруванні): ");
            String keyStr = scanner.nextLine();
            if (keyStr.isEmpty()) {
                System.out.println("Ключ не може бути порожнім.");
                return;
            }
            char key = keyStr.charAt(0);

            fileService.decryptFile(inputPath, outputPath, key);
            System.out.println("Файл успішно дешифровано.");

        } catch (IOException e) {
            System.out.println("Помилка I/O при дешифруванні: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неочікувана помилка: " + e.getMessage());
        }
    }

    // ====== Меню 4: Теги по URL ======
    private static void handleTagStats(Scanner scanner, FileService fileService, TagCounter tagCounter) {
        try {
            System.out.print("Введи URL сторінки (починаючи з http/https): ");
            String url = scanner.nextLine().trim();

            TagStats stats = tagCounter.analyze(url);

            System.out.println("\n--- Вивід за тегами (лексикографічно) ---");
            tagCounter.printByTagName(stats);

            System.out.println("\n--- Вивід за частотою ---");
            tagCounter.printByFrequency(stats);

            System.out.print("\nВведи шлях до файлу для збереження результату (або порожньо, щоб не зберігати): ");
            String savePath = scanner.nextLine().trim();
            if (!savePath.isEmpty()) {
                fileService.saveObjectToFile(savePath, stats);
                System.out.println("Результат збережено через об’єктний потік.");
            }

        } catch (IOException e) {
            System.out.println("Помилка при зверненні до URL або записі файлу: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректний URL: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неочікувана помилка: " + e.getMessage());
        }
    }
}
