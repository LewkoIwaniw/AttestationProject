package ua.inf.iwanoff.pdftests;

import org.openpdf.text.pdf.PdfReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

public class PdfGxpVerifier {

    public static boolean verifyPdfReport(Path pdfPath, String expectedHashFromLog) {
        try {
            // КРОК 1. Перевірка цілісності (Original) через SHA-256
            String currentHash = calculateFileHash(pdfPath);
            if (!currentHash.equalsIgnoreCase(expectedHashFromLog)) {
                System.err.println("Помилка цілісності: файл було змінено після створення!");
                return false;
            }

            // КРОК 2. Читання метаданих через OpenPDF
            PdfReader reader = new PdfReader(pdfPath.toString());
            Map<String, String> info = reader.getInfo();

            String author = info.get("Author");          // Хто створив (Attributable)
            String creationDate = info.get("CreationDate"); // Коли створено (Contemporaneous)
            String creator = info.get("Creator");        // Якою програмою

            System.out.println("--- Результат перевірки PDF ---");
            System.out.println("Автор (Attributable): " + (author != null ? author : "Не вказано"));
            System.out.println("Дата створення (Contemporaneous): " + (creationDate != null ? creationDate : "Не вказано"));
            System.out.println("Система (Consistent): " + (creator != null ? creator : "Не вказано"));
            System.out.println("Цілісність даних (Original): ПІДТВЕРДЖЕНО (SHA-256 збігається)");

            return true;

        } catch (Exception e) {
            System.err.println("Помилка читання PDF: " + e.getMessage());
            return false;
        }
    }

    private static String calculateFileHash(Path filePath) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = Files.readAllBytes(filePath);
        byte[] hashBytes = digest.digest(fileBytes);
        return HexFormat.of().withLowerCase().formatHex(hashBytes);
    }
}