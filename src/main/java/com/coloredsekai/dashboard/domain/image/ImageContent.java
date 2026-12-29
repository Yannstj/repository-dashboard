package com.coloredsekai.dashboard.domain.image;

// An image ready to be served
public record ImageContent(String contentType, byte[] bytes) {
}
