package com.tetraxchange.media.service.impl;

import com.tetraxchange.media.dto.response.MediaResponse;
import com.tetraxchange.media.service.IMediaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class MediaServiceImpl implements IMediaService {

    private static final Pattern IMAGE_ID_PATTERN = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)"
    );
    private static final long MAX_PIXELS = 12_000_000;

    private final Path storageDirectory;

    public MediaServiceImpl(@Value("${media.storage-directory}") String directory) {
        this.storageDirectory = Path.of(directory).toAbsolutePath().normalize();
    }

    @Override
    public MediaResponse upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image file is empty");
        }

        try (InputStream input = file.getInputStream();
             ImageInputStream stream = ImageIO.createImageInputStream(input)) {

            if (stream == null) {
                throw unsupportedImage();
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw unsupportedImage();
            }

            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                boolean jpeg = "jpeg".equalsIgnoreCase(format);
                if (!jpeg && !"png".equalsIgnoreCase(format)) {
                    throw unsupportedImage();
                }

                reader.setInput(stream, true, true);
                BufferedImage image;
                try {
                    long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                    if (pixels > MAX_PIXELS) {
                        throw new ResponseStatusException(
                                HttpStatus.PAYLOAD_TOO_LARGE, "Image exceeds 12 megapixels");
                    }
                    image = reader.read(0);
                } catch (IOException ex) {
                    throw new ResponseStatusException(
                            HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Invalid image file", ex);
                }

                if (jpeg && image.getType() != BufferedImage.TYPE_INT_RGB) {
                    BufferedImage rgb = new BufferedImage(
                            image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                    Graphics2D graphics = rgb.createGraphics();
                    try {
                        graphics.drawImage(image, 0, 0, null);
                    } finally {
                        graphics.dispose();
                    }
                    image = rgb;
                }

                return saveImage(image, jpeg);
            } finally {
                reader.dispose();
            }
        }
    }

    @Override
    public Resource findById(String id) {
        if (!IMAGE_ID_PATTERN.matcher(id).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        Path file = storageDirectory.resolve(id);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        return new FileSystemResource(file);
    }

    private MediaResponse saveImage(BufferedImage image, boolean jpeg) throws IOException {
        Files.createDirectories(storageDirectory);

        String id = UUID.randomUUID() + (jpeg ? ".jpg" : ".png");
        Path temporaryFile = Files.createTempFile(storageDirectory, "upload-", ".tmp");

        try {
            if (!ImageIO.write(image, jpeg ? "jpeg" : "png", temporaryFile.toFile())) {
                throw new IOException("Could not encode the image");
            }

            long size = Files.size(temporaryFile);
            Files.move(temporaryFile, storageDirectory.resolve(id), StandardCopyOption.ATOMIC_MOVE);

            return new MediaResponse(
                    id, "/media/" + id, jpeg ? "image/jpeg" : "image/png", size);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private ResponseStatusException unsupportedImage() {
        return new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Upload a JPEG or PNG image");
    }
}