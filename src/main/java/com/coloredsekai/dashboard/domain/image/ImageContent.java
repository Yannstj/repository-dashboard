package com.coloredsekai.dashboard.domain.image;

// An image ready to be served. A plain class rather than a record: a record holding an array
// would compare the array by reference
public final class ImageContent {

    private final String contentType;
    private final byte[] bytes;

    public ImageContent(String contentType, byte[] bytes) {
        this.contentType = contentType;
        this.bytes = bytes;
    }

    public String contentType() {
        return contentType;
    }

    public byte[] bytes() {
        return bytes;
    }
}
