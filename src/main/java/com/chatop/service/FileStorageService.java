package com.chatop.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chatop.exception.FileStorageException;
import com.chatop.exception.InvalidRequestException;

@Service
public class FileStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileStorageService.class);

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final int MAX_DIMENSION = 1200;
    private static final long MAX_PIXELS = 25_000_000L;
    private static final float JPEG_QUALITY = 0.85f;

    private final Path uploadDirectory;

    public FileStorageService(
            @Value("${app.upload.dir}") String uploadDir) {

        this.uploadDirectory = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file) {

        validateFile(file);

        try {
            BufferedImage image = readImage(file);
            BufferedImage resizedImage = resizeImage(image);

            Files.createDirectories(uploadDirectory);

            String filename = UUID.randomUUID() + ".jpg";
            Path destination = uploadDirectory.resolve(filename);

            try {
                writeJpeg(resizedImage, destination);
            } catch (IOException | RuntimeException e) {
                try {
                    Files.deleteIfExists(destination);
                } catch (IOException cleanupException) {
                    LOGGER.warn("Impossible de supprimer une image partiellement enregistrée");

                    e.addSuppressed(cleanupException);
                }
                throw e;
            }

            LOGGER.info("Image enregistrée : filename={}", filename);

            return filename;

        } catch (IOException e) {

            LOGGER.error("Erreur technique lors du traitement de l'image", e);

            throw new FileStorageException(
            "Impossible de traiter l'image", e);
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

    private BufferedImage readImage(MultipartFile file)
            throws IOException {

        try (var inputStream = file.getInputStream();
                ImageInputStream imageInput = ImageIO.createImageInputStream(inputStream)) {

            if (imageInput == null) {

                LOGGER.warn("Upload refusé : format d'image invalide");

                throw new InvalidRequestException(
                        "Format d'image invalide");
            }

            var readers = ImageIO.getImageReaders(imageInput);

            if (!readers.hasNext()) {

                LOGGER.warn("Upload refusé : format d'image non reconnu");

                throw new InvalidRequestException(
                        "Format d'image invalide");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(imageInput);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0
                        || (long) width * height > MAX_PIXELS) {

                    LOGGER.warn("Upload refusé : dimensions invalides, width={}, height={}",
                            width, height);

                    throw new InvalidRequestException(
                            "Dimensions de l'image trop importantes");
                }

                return reader.read(0);

            } finally {
                reader.dispose();
            }
        }
    }

    private BufferedImage resizeImage(BufferedImage image) {

        int width = image.getWidth();
        int height = image.getHeight();

        double ratio = Math.min(
                1.0,
                (double) MAX_DIMENSION / Math.max(width, height));

        int newWidth = Math.max(1,
                (int) Math.round(width * ratio));

        int newHeight = Math.max(1,
                (int) Math.round(height * ratio));

        BufferedImage resizedImage = new BufferedImage(
                newWidth,
                newHeight,
                BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = resizedImage.createGraphics();

        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, newWidth, newHeight);

            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            graphics.drawImage(
                    image, 0, 0, newWidth, newHeight, null);

        } finally {
            graphics.dispose();
        }

        LOGGER.debug("Traitement des dimensions de l'image : {}x{} vers {}x{}",
                width, height, newWidth, newHeight);

        return resizedImage;
    }

    private void writeJpeg(
            BufferedImage image, Path destination)
            throws IOException {

        var writers = ImageIO.getImageWritersByFormatName("jpeg");

        if (!writers.hasNext()) {
            throw new IOException(
                    "Encodeur JPEG indisponible");
        }

        ImageWriter writer = writers.next();

        try (ImageOutputStream output = ImageIO.createImageOutputStream(
                destination.toFile())) {

            if (output == null) {
                throw new IOException(
                        "Impossible d'enregistrer l'image");
            }

            writer.setOutput(output);

            ImageWriteParam parameters = writer.getDefaultWriteParam();

            parameters.setCompressionMode(
                    ImageWriteParam.MODE_EXPLICIT);

            parameters.setCompressionQuality(JPEG_QUALITY);

            writer.write(
                    null,
                    new IIOImage(image, null, null),
                    parameters);

        } finally {
            writer.dispose();
        }
    }
}
