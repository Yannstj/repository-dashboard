package com.coloredsekai.dashboard.application.port.out;

import java.util.UUID;

// Where the bytes of the images are kept (local disk, later an S3-compatible store)
public interface ImageStorage {

    void store(UUID id, byte[] content);

    byte[] load(UUID id);

    // A file already gone is not an error
    void delete(UUID id);
}
