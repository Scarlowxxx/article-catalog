package com.articlecatalog.service;

import com.articlecatalog.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось создать каталог для загрузки: " + root, e);
        }
    }

    /** Защищает от выхода за пределы каталога через «../» в имени файла. */
    public Path resolve(String storedFileName) {
        Path target = root.resolve(storedFileName).normalize();
        if (!target.startsWith(root)) {
            throw new FileStorageException("Некорректное имя файла: " + storedFileName);
        }
        return target;
    }

    public Resource load(String storedFileName) {
        Path target = resolve(storedFileName);
        if (!Files.exists(target) || !Files.isReadable(target)) {
            throw new FileStorageException("PDF-файл не найден на сервере: " + storedFileName);
        }
        return new FileSystemResource(target);
    }
}