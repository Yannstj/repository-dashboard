package com.coloredsekai.dashboard.infrastructure.in.web.food;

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

import com.coloredsekai.dashboard.application.port.in.GroceryItemUseCase;
import com.coloredsekai.dashboard.domain.food.GroceryCategory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/grocery-items")
@Tag(name = "Grocery items")
public class GroceryItemController {

    private final GroceryItemUseCase groceryItems;

    public GroceryItemController(GroceryItemUseCase groceryItems) {
        this.groceryItems = groceryItems;
    }

    @GetMapping
    @Operation(summary = "List grocery items", description = "All aisles, sorted by position")
    @ApiResponse(responseCode = "200", description = "Items")
    public List<GroceryItemResponse> list() {
        return groceryItems.list().stream().map(GroceryItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an item to the end of the list")
    @ApiResponse(responseCode = "201", description = "Item created, unchecked")
    @ApiResponse(responseCode = "400", description = "Invalid category or label")
    public CreatedResponse create(@Valid @RequestBody CreateGroceryItemRequest request) {
        return new CreatedResponse(groceryItems.create(GroceryCategory.fromValue(request.category()), request.label()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update an item", description = "Replaces the label and the checked state")
    @ApiResponse(responseCode = "204", description = "Item updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label or state")
    @ApiResponse(responseCode = "404", description = "Item not found")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody GroceryItemRequest request) {
        groceryItems.update(itemId, request.label(), request.done());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an item")
    @ApiResponse(responseCode = "204", description = "Item deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Item not found")
    public void delete(@PathVariable UUID itemId) {
        groceryItems.delete(itemId);
    }
}
