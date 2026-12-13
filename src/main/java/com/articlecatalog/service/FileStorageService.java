package com.articlecatalog.service;

import com.articlecatalog.exception.FileStorageException;
import com.articlecatalog.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось создать каталог для загрузки: " + root, e);
        }
    }

    /** Защита от выхода за пределы каталога через «../» в имени файла. */
    public Path resolve(String storedFileName) {
        Path target = root.resolve(storedFileName).normalize();
        if (!target.startsWith(root)) {
            throw new FileStorageException("Некорректное имя файла: " + storedFileName);
        }
        return target;
    }

    /** Сохраняет PDF под уникальным именем и возвращает это имя. */
    public String store(MultipartFile file) {
        FileUtil.validatePdf(file);
        String storedName = FileUtil.generateStoredName();
        Path target = resolve(storedName);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось сохранить PDF-файл на сервере", e);
        }
        return storedName;
    }

    public Resource load(String storedFileName) {
        Path target = resolve(storedFileName);
        if (!Files.exists(target) || !Files.isReadable(target)) {
            throw new FileStorageException("PDF-файл не найден на сервере: " + storedFileName);
        }
        return new FileSystemResource(target);
    }

    public void delete(String storedFileName) {
        try {
            Files.deleteIfExists(resolve(storedFileName));
        } catch (IOException e) {
            throw new FileStorageException("Не удалось удалить PDF-файл: " + storedFileName, e);
        }
    }

    /** Откат файловой операции, когда запись в БД не удалась. Ошибку только логируем. */
    public void deleteQuietly(String storedFileName) {
        try {
            Files.deleteIfExists(resolve(storedFileName));
        } catch (Exception e) {
            log.warn("Не удалось удалить файл при откате: {}", storedFileName, e);
        }
    }

    /** Сохраняет готовый массив байтов как PDF под уникальным именем. */
    public String storeBytes(byte[] content) {
        String storedName = FileUtil.generateStoredName();
        Path target = resolve(storedName);
        try {
            Files.write(target, content);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось сохранить PDF-файл на сервере", e);
        }
        return storedName;
    }
}