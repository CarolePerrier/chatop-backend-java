package com.chatop.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chatop.exception.FileStorageException;
import com.chatop.exception.InvalidRequestException;

@Service
public class FileStorageService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(FileStorageService.class);

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final Path uploadDirectory;
    private final ImageProcessingService imageProcessingService;

    public FileStorageService(
            @Value("${app.upload.dir}") String uploadDir,
            ImageProcessingService imageProcessingService) {

        this.uploadDirectory = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();

        this.imageProcessingService = imageProcessingService;
    }

    public String store(MultipartFile file) {

        validateFile(file);

        try {
            BufferedImage image = imageProcessingService.readImage(file);

            BufferedImage resizedImage =
                    imageProcessingService.resizeImage(image);

            Files.createDirectories(uploadDirectory);

            String filename = UUID.randomUUID() + ".jpg";
            Path destination = uploadDirectory.resolve(filename);

            saveImage(resizedImage, destination);

            LOGGER.info("Image enregistrée : filename={}", filename);

            return filename;

        } catch (InvalidRequestException e) {

            throw e;

        } catch (IOException | RuntimeException e) {

            LOGGER.error("Erreur technique lors du traitement de l'image", e);

            throw new FileStorageException(
                "Impossible de traiter l'image", e);
        }
    }

    public void delete(String filename) {

        Path destination = uploadDirectory.resolve(filename).normalize();

        if (!uploadDirectory.equals(destination.getParent())) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }

        try {
            if (Files.deleteIfExists(destination)) {
                LOGGER.info("Image supprimée : filename={}", filename);
            }

        } catch (IOException | SecurityException e) {

            LOGGER.error("Impossible de supprimer l'image : filename={}",
                    filename, e);

            throw new FileStorageException(
                "Impossible de supprimer l'image", e);
        }
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            LOGGER.warn("Upload refusé : image absente ou vide");

            throw new InvalidRequestException(
                    "Une image est obligatoire");
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            LOGGER.warn("Upload refusé : taille excessive, sizeBytes={}",
                    file.getSize());

            throw new InvalidRequestException(
                    "L'image ne doit pas dépasser 5 Mo");
        }
    }

    private void saveImage(
            BufferedImage image, Path destination)
            throws IOException {

        try {
            imageProcessingService.writeJpeg(image, destination);

        } catch (IOException | RuntimeException e) {

            cleanupPartialFile(destination, e);

            throw e;
        }
    }

    private void cleanupPartialFile(
            Path destination, Throwable originalException) {

        try {
            Files.deleteIfExists(destination);

        } catch (IOException | SecurityException cleanupException) {

            LOGGER.warn("Impossible de supprimer une image partiellement enregistrée");

            originalException.addSuppressed(cleanupException);
        }
    }
}
