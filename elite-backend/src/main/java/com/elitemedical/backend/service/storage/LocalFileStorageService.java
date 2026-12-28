package com.elitemedical.backend.service.storage;

import com.elitemedical.backend.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import java.util.UUID;

/**
 * Saves uploaded files to a directory on local disk and serves them back
 * out at /uploads/** (see WebConfig's resource handler).
 *
 * Every file is renamed to a random UUID before saving - this sidesteps
 * two problems at once: path traversal via a crafted original filename
 * (e.g. "../../evil.sh"), and two admins uploading a file with the same
 * name overwriting each other.
 */
@Service
public class LocalFileStorageService implements StorageService {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp", "gif", "pdf");

    private final Path rootLocation;

    public LocalFileStorageService(@Value("${elitemedical.storage.location}") String storageLocation) {
        this.rootLocation = Path.of(storageLocation).toAbsolutePath().normalize();
    }

    @Override
    public String store(MultipartFile file, String subdirectory) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("No file was uploaded.");
        }

        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new FileStorageException(
                    "Unsupported file type ." + extension + " - allowed types are: " + ALLOWED_EXTENSIONS);
        }

        validateContent(file, extension, subdirectory);
        String generatedFilename = UUID.randomUUID() + "." + extension;

        try {
            Path targetDirectory = rootLocation.resolve(subdirectory).normalize();
            if (!targetDirectory.startsWith(rootLocation)) {
                // Defense in depth: subdirectory is always a fixed, code-controlled
                // value today, but this guards against it ever becoming user input.
                throw new FileStorageException("Invalid storage subdirectory.");
            }
            Files.createDirectories(targetDirectory);

            Path targetFile = targetDirectory.resolve(generatedFilename);
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new FileStorageException("Could not save uploaded file.", e);
        }

        return "/uploads/" + subdirectory + "/" + generatedFilename;
    }

    // Inspect the format without resizing or re-encoding the uploaded original.
    private void validateContent(MultipartFile file, String ext, String directory) {
        boolean sheet = "products/spec-sheets".equals(directory);
        if (sheet != ext.equals("pdf")) {
            throw new FileStorageException("Select an image for a product photo and a PDF for a specification sheet.");
        }
        try (var stream = file.getInputStream()) {
            if (sheet || ext.equals("webp")) {
                byte[] header = stream.readNBytes(16);
                String signature = new String(header, StandardCharsets.ISO_8859_1);
                boolean valid = sheet ? signature.startsWith("%PDF-")
                        : signature.startsWith("RIFF") && signature.startsWith("WEBPVP8", 8)
                            && file.getSize() > 24;
                if (!valid) throw new FileStorageException("Invalid file header.");
                return;
            }
            try (var input = ImageIO.createImageInputStream(stream)) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw new FileStorageException("Unrecognised image.");
                var reader = readers.next();
                try {
                    reader.setInput(input);
                    if (!reader.getFormatName().equalsIgnoreCase(ext.equals("jpg") ? "jpeg" : ext)
                            || (long) reader.getWidth(0) * reader.getHeight(0) > 40000000L) {
                        throw new FileStorageException("Check the image format and use a photo up to 40 megapixels.");
                    }
                    var parameters = reader.getDefaultReadParam();
                    parameters.setSourceSubsampling(8, 8, 0, 0);
                    reader.read(0, parameters);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            throw new FileStorageException("Cannot read uploaded file.", e);
        }
    }

    private String extractExtension(String originalFilename) {
        String cleaned = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int lastDot = cleaned.lastIndexOf('.');
        if (lastDot < 0 || lastDot == cleaned.length() - 1) {
            throw new FileStorageException("Uploaded file has no file extension.");
        }
        return cleaned.substring(lastDot + 1).toLowerCase();
    }
}
