package com.coloredsekai.dashboard.infrastructure.out.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.coloredsekai.dashboard.application.port.out.ImageStorage;

// Images as files of a local directory (a Docker volume). Each file is named after its UUID:
// nothing coming from the client ever reaches the path
@Component
class LocalImageStorage implements ImageStorage {

    private final Path directory;

    LocalImageStorage(@Value("${app.storage.images-dir}") Path directory) throws IOException {
        this.directory = Files.createDirectories(directory);
    }

    @Override
    public void store(UUID id, byte[] content) {
        try {
            Files.write(fileOf(id), content);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot store image " + id, e);
        }
    }

    @Override
    public byte[] load(UUID id) {
        try {
            return Files.readAllBytes(fileOf(id));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read image " + id, e);
        }
    }

    @Override
    public void delete(UUID id) {
        try {
            Files.deleteIfExists(fileOf(id));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot delete image " + id, e);
        }
    }

    private Path fileOf(UUID id) {
        return directory.resolve(id.toString());
    }
}
