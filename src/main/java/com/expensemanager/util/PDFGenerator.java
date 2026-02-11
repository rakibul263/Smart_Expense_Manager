package com.expensemanager.util;

import com.expensemanager.model.Transaction;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class PDFGenerator {

    public static void generateReport(String filePath, List<Transaction> transactions) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Smart Expense Manager - Report");
                contentStream.endText();

                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 730);
                contentStream.showText("Generated on: " + LocalDate.now());
                contentStream.endText();

                int yPosition = 700;
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, yPosition);
                contentStream.showText("Date | Type | Category | Amount | Note");
                contentStream.endText();

                yPosition -= 20;
                contentStream.setFont(PDType1Font.HELVETICA, 12);

                for (Transaction t : transactions) {
                    if (yPosition < 50) {
                        // Create new page if needed (simplified for now)
                        break;
                    }
                    contentStream.beginText();
                    contentStream.newLineAtOffset(50, yPosition);
                    String line = String.format("%s | %s | %s | %.2f | %s",
                        t.getDate(), t.getType(), t.getCategoryName(), t.getAmount(), t.getNote());
                    contentStream.showText(line);
                    contentStream.endText();
                    yPosition -= 15;
                }
            }

            document.save(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
