package com.coloredsekai.dashboard.infrastructure.in.web.image;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.coloredsekai.dashboard.application.port.in.UserImageUseCase;
import com.coloredsekai.dashboard.domain.image.ImageContent;
import com.coloredsekai.dashboard.domain.image.ImageKind;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/images")
@Tag(name = "Images")
public class UserImageController {

    private final UserImageUseCase userImages;

    public UserImageController(UserImageUseCase userImages) {
        this.userImages = userImages;
    }

    @GetMapping
    @Operation(summary = "List the uploaded images", description = "Without kind: all of them. No image means the default one")
    @ApiResponse(responseCode = "200", description = "Images, oldest first")
    @ApiResponse(responseCode = "400", description = "Unknown kind")
    public List<UserImageResponse> list(@RequestParam(required = false) String kind) {
        ImageKind imageKind = kind == null ? null : ImageKind.fromValue(kind);
        return userImages.list(imageKind).stream().map(UserImageResponse::from).toList();
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an image", description = "Replaces the images of the same kind. JPEG, PNG, WebP or AVIF, 5 MB at most")
    @ApiResponse(responseCode = "200", description = "Image stored")
    @ApiResponse(responseCode = "400", description = "Unknown kind, missing file, empty file or unsupported format")
    @ApiResponse(responseCode = "413", description = "File larger than 5 MB")
    public UserImageResponse replace(@RequestParam String kind, @RequestPart("file") MultipartFile file) {
        return UserImageResponse.from(userImages.replace(ImageKind.fromValue(kind), bytesOf(file)));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove the uploaded images of a kind", description = "Back to the default image; idempotent")
    @ApiResponse(responseCode = "204", description = "Images removed")
    @ApiResponse(responseCode = "400", description = "Unknown kind")
    public void reset(@RequestParam String kind) {
        userImages.reset(ImageKind.fromValue(kind));
    }

    @GetMapping("/{imageId}")
    @Operation(summary = "Read an image")
    @ApiResponse(responseCode = "200", description = "Image bytes")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Image not found")
    public ResponseEntity<byte[]> content(@PathVariable UUID imageId) {
        ImageContent image = userImages.content(imageId);
        // An image never changes (a new upload gets a new ID): the browser can keep it
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate().immutable())
                .body(image.bytes());
    }

    private static byte[] bytesOf(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
