package com.aipo.bookstoremanager.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class BookCoverStorageService {

    private static final int TARGET_WIDTH = 720;
    private static final int TARGET_HEIGHT = 960;
    private static final float JPEG_QUALITY = 0.86f;
    private static final long MAX_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final Path uploadDirectory;

    public BookCoverStorageService(@Value("${bookstore.storage.book-cover-dir}") String uploadDirectory) {
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
    }

    @PostConstruct
    void createUploadDirectory() throws IOException {
        Files.createDirectories(uploadDirectory);
    }

    public String store(MultipartFile file, String title, String isbn) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        validate(file);

        BufferedImage source = readImage(file);
        BufferedImage optimized = optimize(source);
        String filename = slug(title, isbn) + "-" + UUID.randomUUID() + ".jpg";
        Path target = uploadDirectory.resolve(filename).normalize();
        if (!target.startsWith(uploadDirectory)) {
            throw new BusinessException("Ten file anh bia khong hop le.");
        }
        writeJpeg(optimized, target);
        return "/images/book-covers/" + filename;
    }

    private void validate(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BusinessException("Chi ho tro anh bia dinh dang JPG hoac PNG.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException("Anh bia khong duoc vuot qua 5MB.");
        }
    }

    private BufferedImage readImage(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                throw new BusinessException("File anh bia khong hop le.");
            }
            return image;
        } catch (IOException exception) {
            throw new BusinessException("Khong the doc file anh bia.");
        }
    }

    private BufferedImage optimize(BufferedImage source) {
        BufferedImage target = new BufferedImage(TARGET_WIDTH, TARGET_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, TARGET_WIDTH, TARGET_HEIGHT);

            double scale = Math.max(
                    (double) TARGET_WIDTH / source.getWidth(),
                    (double) TARGET_HEIGHT / source.getHeight()
            );
            int scaledWidth = (int) Math.round(source.getWidth() * scale);
            int scaledHeight = (int) Math.round(source.getHeight() * scale);
            int x = (TARGET_WIDTH - scaledWidth) / 2;
            int y = (TARGET_HEIGHT - scaledHeight) / 2;
            graphics.drawImage(source, x, y, scaledWidth, scaledHeight, null);
        } finally {
            graphics.dispose();
        }
        return target;
    }

    private void writeJpeg(BufferedImage image, Path target) {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new BusinessException("Khong tim thay bo ghi anh JPG.");
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream outputStream = ImageIO.createImageOutputStream(Files.newOutputStream(target))) {
            ImageWriteParam params = writer.getDefaultWriteParam();
            params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            params.setCompressionQuality(JPEG_QUALITY);
            writer.setOutput(outputStream);
            writer.write(null, new IIOImage(image, null, null), params);
        } catch (IOException exception) {
            throw new BusinessException("Khong the luu anh bia.");
        } finally {
            writer.dispose();
        }
    }

    private String slug(String title, String isbn) {
        String source = title == null || title.isBlank() ? isbn : title;
        String normalized = Normalizer.normalize(source == null ? "book" : source, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "book" : normalized;
    }
}
