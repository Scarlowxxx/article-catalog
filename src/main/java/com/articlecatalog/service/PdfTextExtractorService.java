package com.articlecatalog.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

/** Извлечение текста из PDF с помощью Apache PDFBox (п. 11.1, пункт 7). */
@Service
public class PdfTextExtractorService {

    private static final Logger log = LoggerFactory.getLogger(PdfTextExtractorService.class);

    /** Ограничение размера сохраняемого текста, символов. */
    private static final int MAX_CHARS = 500_000;

    /**
     * Возвращает текст статьи или null, если текст извлечь нельзя
     * (сканированный PDF без текстового слоя, повреждённый или зашифрованный файл).
     * Загрузка статьи при этом НЕ должна падать.
     */
    public String extract(Path pdfPath) {
        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                return null;
            }
            text = text.trim();
            return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
        } catch (IOException e) {
            log.warn("Не удалось извлечь текст из {}: {}", pdfPath.getFileName(), e.getMessage());
            return null;
        }
    }
}