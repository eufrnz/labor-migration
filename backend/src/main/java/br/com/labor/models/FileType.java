package br.com.labor.models;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * Accepted media types, detected from the file signature (magic bytes) instead of the
 * extension or the Content-Type sent by the client.
 */
public enum FileType {
    JPEG("jpg", true),
    PNG("png", true),
    GIF("gif", true),
    WEBP("webp", true),
    MP4("mp4", false),
    MOV("mov", false),
    AVI("avi", false),
    WMV("wmv", false);

    public static final Set<FileType> IMAGES = EnumSet.of(JPEG, PNG, GIF, WEBP);
    public static final Set<FileType> ALL = EnumSet.allOf(FileType.class);

    private static final byte[] ASF_HEADER = {0x30, 0x26, (byte) 0xB2, 0x75, (byte) 0x8E, 0x66, (byte) 0xCF, 0x11};

    private final String extension;
    private final boolean image;

    FileType(String extension, boolean image) {
        this.extension = extension;
        this.image = image;
    }

    public String extension() {
        return extension;
    }

    public boolean isImage() {
        return image;
    }

    public static Optional<FileType> detect(byte[] header) {
        if (header == null || header.length < 12) {
            return Optional.empty();
        }
        if (unsigned(header[0]) == 0xFF && unsigned(header[1]) == 0xD8 && unsigned(header[2]) == 0xFF) {
            return Optional.of(JPEG);
        }
        if (unsigned(header[0]) == 0x89 && startsWith(header, 1, "PNG")) {
            return Optional.of(PNG);
        }
        if (startsWith(header, 0, "GIF8")) {
            return Optional.of(GIF);
        }
        if (startsWith(header, 0, "RIFF") && startsWith(header, 8, "WEBP")) {
            return Optional.of(WEBP);
        }
        if (startsWith(header, 0, "RIFF") && startsWith(header, 8, "AVI ")) {
            return Optional.of(AVI);
        }
        if (startsWith(header, 4, "ftyp")) {
            return Optional.of(startsWith(header, 8, "qt  ") ? MOV : MP4);
        }
        if (Arrays.equals(Arrays.copyOf(header, ASF_HEADER.length), ASF_HEADER)) {
            return Optional.of(WMV);
        }
        return Optional.empty();
    }

    public static Optional<FileType> fromPath(String path) {
        if (path == null || !path.contains(".")) {
            return Optional.empty();
        }
        String extension = path.substring(path.lastIndexOf('.') + 1).toLowerCase();
        String normalized = "jpeg".equals(extension) ? "jpg" : extension;
        return Arrays.stream(values()).filter(type -> type.extension.equals(normalized)).findFirst();
    }

    private static int unsigned(byte value) {
        return value & 0xFF;
    }

    private static boolean startsWith(byte[] header, int offset, String ascii) {
        for (int i = 0; i < ascii.length(); i++) {
            if (header[offset + i] != ascii.charAt(i)) {
                return false;
            }
        }
        return true;
    }
}
