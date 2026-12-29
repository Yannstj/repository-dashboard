package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.image.ImageContent;
import com.coloredsekai.dashboard.domain.image.ImageKind;
import com.coloredsekai.dashboard.domain.image.UserImage;

public interface UserImageUseCase {

    List<UserImage> list(ImageKind kind);

    // The new image replaces those of the same kind
    UserImage replace(ImageKind kind, byte[] content);

    // Back to the default image: nothing left to remove is not an error
    void reset(ImageKind kind);

    ImageContent content(UUID imageId);
}
