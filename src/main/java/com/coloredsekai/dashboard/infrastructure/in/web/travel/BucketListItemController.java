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

import com.coloredsekai.dashboard.application.port.in.BucketListItemUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bucket-list-items")
@Tag(name = "Bucket list items")
public class BucketListItemController {

    private final BucketListItemUseCase bucketListItems;

    public BucketListItemController(BucketListItemUseCase bucketListItems) {
        this.bucketListItems = bucketListItems;
    }

    @GetMapping
    @Operation(summary = "List the bucket list")
    @ApiResponse(responseCode = "200", description = "Wishes sorted by position")
    public List<BucketListItemResponse> list() {
        return bucketListItems.list().stream().map(BucketListItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a wish to the end of the list")
    @ApiResponse(responseCode = "201", description = "Wish created")
    @ApiResponse(responseCode = "400", description = "Missing or too long label")
    public CreatedResponse create(@Valid @RequestBody CreateBucketListItemRequest request) {
        return new CreatedResponse(bucketListItems.create(request.label()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a wish", description = "Replaces the label and the checked state")
    @ApiResponse(responseCode = "204", description = "Wish updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label or state")
    @ApiResponse(responseCode = "404", description = "Wish not found")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody BucketListItemRequest request) {
        bucketListItems.update(itemId, request.label(), request.done());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a wish")
    @ApiResponse(responseCode = "204", description = "Wish deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Wish not found")
    public void delete(@PathVariable UUID itemId) {
        bucketListItems.delete(itemId);
    }
}
