package br.com.labor.service.impl;

import br.com.labor.config.StorageProperties;
import br.com.labor.exception.BusinessException;
import br.com.labor.models.FileCategory;
import br.com.labor.models.FileType;
import br.com.labor.service.FileStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Local disk storage. Paths saved in the database are relative ({@code worker-photos/<uuid>.jpg}). */
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageService.class);
    private static final int SIGNATURE_BYTES = 16;

    private final Path root;
    private final String publicBaseUrl;

    public LocalFileStorageService(StorageProperties properties) {
        this.root = Path.of(properties.dir()).toAbsolutePath().normalize();
        this.publicBaseUrl = properties.publicUrl().replaceAll("/+$", "") + "/storage/";
    }

    @Override
    public StoredFile store(MultipartFile file, FileCategory category, String field) {
        FileType type = validate(file, category, field);
        String relativePath = category.directory() + "/" + UUID.randomUUID() + "." + type.extension();
        Path target = resolve(relativePath);
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store upload", e);
        }
        return new StoredFile(relativePath, type);
    }

    @Override
    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(relativePath));
        } catch (IOException | IllegalArgumentException e) {
            log.warn("Could not delete stored file {}", relativePath);
        }
    }

    @Override
    public String publicUrl(String relativePath) {
        return relativePath == null || relativePath.isBlank() ? null : publicBaseUrl + relativePath;
    }

    @Override
    public Path root() {
        return root;
    }

    private FileType validate(MultipartFile file, FileCategory category, String field) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.field(field, "O campo " + field + " deve conter um arquivo.");
        }
        if (file.getSize() > category.maxBytes()) {
            throw BusinessException.field(field, "O campo " + field + " não pode conter um arquivo com mais de "
                    + category.maxBytes() / 1024 + " kilobytes.");
        }
        try (InputStream input = file.getInputStream()) {
            return FileType.detect(input.readNBytes(SIGNATURE_BYTES))
                    .filter(category.allowedTypes()::contains)
                    .orElseThrow(() -> BusinessException.field(field,
                            "O campo " + field + " deve conter um arquivo do tipo: " + extensions(category) + "."));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read upload", e);
        }
    }

    private Path resolve(String relativePath) {
        Path path = root.resolve(relativePath).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Path outside the storage root");
        }
        return path;
    }

    private static String extensions(FileCategory category) {
        return category.allowedTypes().stream().map(FileType::extension).sorted().collect(Collectors.joining(", "));
    }
}
