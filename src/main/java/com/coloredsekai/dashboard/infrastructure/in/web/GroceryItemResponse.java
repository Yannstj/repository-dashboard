package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.GroceryItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record GroceryItemResponse(
        @Schema(description = "Identifiant de l'article") UUID id,
        @Schema(description = "Catégorie du rayon") String category,
        @Schema(description = "Libellé de l'article (vide si pas encore écrit)") String label,
        @Schema(description = "Article coché") boolean done) {

    static GroceryItemResponse from(GroceryItem item) {
        return new GroceryItemResponse(item.id(), item.category().value(), item.label(), item.done());
    }
}
