package com.articlecatalog.util;

import com.articlecatalog.exception.FileStorageException;
import com.articlecatalog.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

/** Вспомогательные операции с файлами (п. 7 ТЗ, пакет util). */
public final class FileUtil {

    public static final long MAX_FILE_SIZE = 30L * 1024 * 1024; // 30 МБ
    private static final byte[] PDF_SIGNATURE = {'%', 'P', 'D', 'F'};
    private static final int MAX_ORIGINAL_NAME_LENGTH = 255;

    private FileUtil() {
    }

    /** Проверка загруженного файла: непустой, не больше 30 МБ, расширение .pdf, сигнатура %PDF. */
    public static void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Выберите PDF-файл для загрузки");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException("Размер файла превышает 30 МБ");
        }
        String name = originalName(file.getOriginalFilename());
        if (!name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new InvalidFileException("Допускаются только файлы формата PDF");
        }
        if (!hasPdfSignature(file)) {
            throw new InvalidFileException("Содержимое файла не является PDF-документом");
        }
    }

    private static boolean hasPdfSignature(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return Arrays.equals(in.readNBytes(4), PDF_SIGNATURE);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось прочитать загруженный файл", e);
        }
    }

    /** Уникальное имя для хранения на сервере — защита от коллизий (п. 4 ТЗ). */
    public static String generateStoredName() {
        return UUID.randomUUID() + ".pdf";
    }

    /** Исходное имя файла: без пути, ограниченной длины. */
    public static String originalName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "article.pdf";
        }
        String name = rawName.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        if (name.isBlank()) {
            return "article.pdf";
        }
        return name.length() > MAX_ORIGINAL_NAME_LENGTH
                ? name.substring(name.length() - MAX_ORIGINAL_NAME_LENGTH)
                : name;
    }
}