package br.com.labor.service;

import br.com.labor.models.FileCategory;
import br.com.labor.models.FileType;
import java.nio.file.Path;
import org.springframework.web.multipart.MultipartFile;

/** Stores uploaded files. Implementations may be local disk or object storage. */
public interface FileStorageService {

    /**
     * Validates size and real type (magic bytes) of the upload and stores it under a random name.
     *
     * @param field request field name, used in validation messages
     */
    StoredFile store(MultipartFile file, FileCategory category, String field);

    /** Deletes a stored file; missing files are ignored. */
    void delete(String relativePath);

    /** Public URL of a stored file, or {@code null} when there is none (the UI shows a placeholder). */
    String publicUrl(String relativePath);

    /** Root directory served under {@code /storage/**}. */
    Path root();

    record StoredFile(String path, FileType type) {
    }
}
