package com.chatop.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import javax.imageio.IIOException;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chatop.exception.InvalidRequestException;

@Service
public class ImageProcessingService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ImageProcessingService.class);

    private static final int MAX_DIMENSION = 1200;
    private static final long MAX_PIXELS = 25_000_000L;
    private static final float JPEG_QUALITY = 0.85f;

    public BufferedImage readImage(MultipartFile file)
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

            } catch (IIOException e) {

                LOGGER.warn("Upload refusé : image illisible ou corrompue");

                throw new InvalidRequestException(
                "Image illisible ou corrompue");

            } finally {
                reader.dispose();
            }
        }
    }

    public BufferedImage resizeImage(BufferedImage image) {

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

    public void writeJpeg(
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
