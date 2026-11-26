package br.com.labor.models;

import java.util.EnumSet;
import java.util.Set;

/** Upload categories with the size/type limits of the legacy validation rules. */
public enum FileCategory {
    WORKER_PHOTO("worker-photos", 5L * 1024 * 1024, FileType.IMAGES),
    COMPANY_LOGO("company-logos", 5L * 1024 * 1024, FileType.IMAGES),
    JOB_IMAGE("job-images", 2L * 1024 * 1024, EnumSet.of(FileType.JPEG, FileType.PNG, FileType.WEBP)),
    CHAT_ATTACHMENT("chat-attachments", 20L * 1024 * 1024, FileType.ALL);

    private final String directory;
    private final long maxBytes;
    private final Set<FileType> allowedTypes;

    FileCategory(String directory, long maxBytes, Set<FileType> allowedTypes) {
        this.directory = directory;
        this.maxBytes = maxBytes;
        this.allowedTypes = allowedTypes;
    }

    public String directory() {
        return directory;
    }

    public long maxBytes() {
        return maxBytes;
    }

    public Set<FileType> allowedTypes() {
        return allowedTypes;
    }
}
