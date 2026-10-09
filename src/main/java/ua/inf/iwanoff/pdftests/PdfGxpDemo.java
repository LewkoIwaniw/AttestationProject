package ua.inf.iwanoff.pdftests;

import org.openpdf.text.Document;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

public class PdfGxpDemo {

    public static void main(String[] args) {
        Path samplePdfPath = Paths.get("Gxp_Report_Test.pdf");

        try {
            System.out.println("1. Генерація тестового PDF-звіту...");
            createTestPdf(samplePdfPath);
            System.out.println("Файл успішно створено: " + samplePdfPath.toAbsolutePath());

            // У реальному застосунку цей хеш ви берете з вашого захищеного audit.log
            String expectedHashFromLog = calculateFileHash(samplePdfPath);
            System.out.println("Зафіксований SHA-256 у логах: " + expectedHashFromLog);

            System.out.println("\n2. Виконання перевірки документа (Audit / Verification)...");
            boolean isValid = verifyPdfReport(samplePdfPath, expectedHashFromLog);

            if (isValid) {
                System.out.println("\n[ВИСНОВОК] Документ повністю відповідає вимогам ALCOA+ (цілісність і авторство підтверджено).");
            } else {
                System.out.println("\n[ВИСНОВОК] Помилка верифікації документа!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Створення PDF з метаданими (OpenPDF)
     */
    private static void createTestPdf(Path path) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(path.toFile()));

        document.open();
        // Атрибутивність: записуємо автора та систему в метадані файлу
        document.addAuthor("Аналітик: Іван Петренко (ID: Analyst_01)");
        document.addCreator("GxP Desktop Application v1.0");
        document.addCreationDate(); // Contemporaneous (своєчасність)

        // Вміст звіту
        document.add(new Paragraph("ПРОТОКОЛ ЕКСПЕРИМЕНТАЛЬНИХ ДАНИХ"));
        document.add(new Paragraph("--------------------------------------------------"));
        document.add(new Paragraph("Зразок: WRS-2026-A"));
        document.add(new Paragraph("Результат аналізу: 99.82% (Норма)"));

        document.close();
    }

    /**
     * Перевірка цілісності та читання метаданих
     */
    public static boolean verifyPdfReport(Path pdfPath, String expectedHashFromLog) {
        try {
            // КРОК 1. Перевірка цілісності (Original) через порівняння SHA-256 хешів
            String currentHash = calculateFileHash(pdfPath);
            if (!currentHash.equalsIgnoreCase(expectedHashFromLog)) {
                System.err.println("⚠️ Помилка цілісності: файл було змінено після створення!");
                return false;
            }

            // КРОК 2. Читання метаданих через OpenPDF
            PdfReader reader = new PdfReader(pdfPath.toString());
            Map<String, String> info = reader.getInfo();

            String author = info.get("Author");
            String creationDate = info.get("CreationDate");
            String creator = info.get("Creator");

            System.out.println("--------------------------------------------------");
            System.out.println("Автор (Attributable)        : " + (author != null ? author : "Не вказано"));
            System.out.println("Дата створення (Contemporaneous): " + (creationDate != null ? creationDate : "Не вказано"));
            System.out.println("Програмна система (Consistent): " + (creator != null ? creator : "Не вказано"));
            System.out.println("Цілісність даних (Original)   : ПІДТВЕРДЖЕНО (Хеш збігається з логом)");
            System.out.println("--------------------------------------------------");

            return true;

        } catch (Exception e) {
            System.err.println("Помилка читання PDF: " + e.getMessage());
            return false;
        }
    }

    /**
     * Утиліта для розрахунку SHA-256 хешу файлу
     */
    private static String calculateFileHash(Path filePath) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = Files.readAllBytes(filePath);
        byte[] hashBytes = digest.digest(fileBytes);
        return HexFormat.of().withLowerCase().formatHex(hashBytes);
    }
}