package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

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

import com.coloredsekai.dashboard.application.port.in.PackingItemUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/packing-items")
@Tag(name = "Packing items")
public class PackingItemController {

    private final PackingItemUseCase packingItems;

    public PackingItemController(PackingItemUseCase packingItems) {
        this.packingItems = packingItems;
    }

    @GetMapping
    @Operation(summary = "List the packing list")
    @ApiResponse(responseCode = "200", description = "Items sorted by position")
    public List<PackingItemResponse> list() {
        return packingItems.list().stream().map(PackingItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an item to the end of the list")
    @ApiResponse(responseCode = "201", description = "Item created")
    @ApiResponse(responseCode = "400", description = "Missing or too long label, notes too long")
    public CreatedResponse create(@Valid @RequestBody CreatePackingItemRequest request) {
        return new CreatedResponse(packingItems.create(request.label(), request.notes()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update an item", description = "Replaces the label, notes and checked state")
    @ApiResponse(responseCode = "204", description = "Item updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label, notes or state")
    @ApiResponse(responseCode = "404", description = "Item not found")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody PackingItemRequest request) {
        packingItems.update(itemId, request.label(), request.notes(), request.done());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an item")
    @ApiResponse(responseCode = "204", description = "Item deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Item not found")
    public void delete(@PathVariable UUID itemId) {
        packingItems.delete(itemId);
    }
}
