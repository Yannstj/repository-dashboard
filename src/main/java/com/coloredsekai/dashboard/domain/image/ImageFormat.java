package com.coloredsekai.dashboard.domain.image;

import java.util.Optional;

// The accepted formats, recognised by the first bytes of the file: the name and the declared type
// sent by the client prove nothing. SVG is refused on purpose, it can carry a script
public enum ImageFormat {
    JPEG("image/jpeg"),
    PNG("image/png"),
    WEBP("image/webp"),
    AVIF("image/avif");

    private final String contentType;

    ImageFormat(String contentType) {
        this.contentType = contentType;
    }

    public String contentType() {
        return contentType;
    }

    public static Optional<ImageFormat> detect(byte[] content) {
        if (startsWith(content, 0, 0xFF, 0xD8, 0xFF)) {
            return Optional.of(JPEG);
        }
        if (startsWith(content, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return Optional.of(PNG);
        }
        // RIFF container whose type is WEBP
        if (startsWith(content, 0, 'R', 'I', 'F', 'F') && startsWith(content, 8, 'W', 'E', 'B', 'P')) {
            return Optional.of(WEBP);
        }
        // ISO base media file whose major brand is avif (still image) or avis (sequence)
        if (startsWith(content, 4, 'f', 't', 'y', 'p')
                && (startsWith(content, 8, 'a', 'v', 'i', 'f') || startsWith(content, 8, 'a', 'v', 'i', 's'))) {
            return Optional.of(AVIF);
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] content, int offset, int... expected) {
        if (content.length < offset + expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if ((content[offset + i] & 0xFF) != expected[i]) {
                return false;
            }
        }
        return true;
    }
}
