package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.GroceryUseCase;
import com.coloredsekai.dashboard.domain.GroceryCategory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/grocery-items")
@Tag(name = "Groceries")
public class GroceryController {

    private final GroceryUseCase groceries;

    public GroceryController(GroceryUseCase groceries) {
        this.groceries = groceries;
    }

    @GetMapping
    @Operation(summary = "Lister les articles de courses", description = "Tous rayons confondus, triés par position")
    @ApiResponse(responseCode = "200", description = "Articles")
    public List<GroceryItemResponse> list() {
        return groceries.list().stream().map(GroceryItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un article en fin de liste")
    @ApiResponse(responseCode = "201", description = "Article créé, non coché")
    @ApiResponse(responseCode = "400", description = "Catégorie ou libellé invalide")
    public CreatedResponse create(@Valid @RequestBody CreateGroceryItemRequest request) {
        return new CreatedResponse(groceries.create(GroceryCategory.fromValue(request.category()), request.label()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier un article", description = "Remplace le libellé et l'état coché")
    @ApiResponse(responseCode = "204", description = "Article modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, libellé ou état invalide")
    @ApiResponse(responseCode = "404", description = "Article inconnu")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody GroceryItemRequest request) {
        groceries.update(itemId, request.label(), request.done());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un article")
    @ApiResponse(responseCode = "204", description = "Article supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Article inconnu")
    public void delete(@PathVariable UUID itemId) {
        groceries.delete(itemId);
    }
}
