package ir.platform.iam.application;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class MediaStorageService {

    private static final Map<String, String> ALLOWED = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path root;

    public MediaStorageService(@Value("${app.media.directory:uploads}") String directory) {
        this.root = Paths.get(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create media directory", e);
        }
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleViolationException(Messages.get("media.empty"), "EMPTY_FILE");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessRuleViolationException(Messages.get("media.tooLarge"), "FILE_TOO_LARGE");
        }
        String extension = ALLOWED.get(file.getContentType());
        if (extension == null) {
            throw new BusinessRuleViolationException(Messages.get("media.unsupported"), "UNSUPPORTED_MEDIA_TYPE");
        }
        String name = UUID.randomUUID().toString().replace("-", "") + extension;
        Path target = root.resolve(name).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessRuleViolationException(Messages.get("media.invalidPath"), "INVALID_PATH");
        }
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot store media file", e);
        }
        return "/media/" + name;
    }

    public Resource load(String name) {
        if (name == null || !name.matches("[a-z0-9]+(\\.jpg|\\.png|\\.webp|\\.gif)")) {
            throw new ResourceNotFoundException("Media not found");
        }
        Path file = root.resolve(name).normalize();
        if (!file.startsWith(root) || !Files.exists(file)) {
            throw new ResourceNotFoundException("Media not found");
        }
        try {
            return new UrlResource(file.toUri());
        } catch (IOException e) {
            throw new ResourceNotFoundException("Media not found");
        }
    }
}
