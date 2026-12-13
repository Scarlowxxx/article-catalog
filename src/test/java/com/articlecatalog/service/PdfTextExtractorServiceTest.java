package com.articlecatalog.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PdfTextExtractorServiceTest {

    private final PdfTextExtractorService service = new PdfTextExtractorService();

    @Test
    @DisplayName("Извлекает текстовый слой из PDF")
    void shouldExtractTextFromPdf() throws IOException {
        Path pdf = Files.createTempFile("article", ".pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 700);
                content.showText("Quantum computing and cryptography overview");
                content.endText();
            }
            document.save(pdf.toFile());
        }

        try {
            String text = service.extract(pdf);
            assertThat(text).contains("Quantum computing");
        } finally {
            Files.deleteIfExists(pdf);
        }
    }

    @Test
    @DisplayName("Для файла без текстового слоя возвращает null, не бросая исключение")
    void shouldReturnNullForNonPdf() throws IOException {
        Path junk = Files.createTempFile("junk", ".pdf");
        Files.writeString(junk, "this is definitely not a pdf document");

        try {
            assertThat(service.extract(junk)).isNull();
        } finally {
            Files.deleteIfExists(junk);
        }
    }
}