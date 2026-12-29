package edu.sst.homerepairservicehub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/listings")
@Validated
public class RepairRequestController {

    private final RepairRequestService service;

    public RepairRequestController(RepairRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairRequestResponse create(@Valid @RequestBody RepairRequestCreateRequest req) {
        return service.create(req);
    }

    @GetMapping
    public RepairRequestPageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int size) {
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public RepairRequestResponse findById(
            @PathVariable @Positive(message = "must be a positive integer") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public RepairRequestResponse replace(
            @PathVariable @Positive(message = "must be a positive integer") Long id,
            @Valid @RequestBody RepairRequestReplaceRequest req) {
        return service.replace(id, req);
    }

    @PatchMapping("/{id}")
    public RepairRequestResponse patch(
            @PathVariable @Positive(message = "must be a positive integer") Long id,
            @Valid @RequestBody RepairRequestPatchRequest req) {
        return service.patch(id, req);
    }

    @GetMapping("/search")
    public RepairRequestPageResponse searchByTag(
            @RequestParam @NotBlank(message = "must not be blank") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int size) {
        return service.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public RepairRequestPageResponse findByOwnerId(
            @PathVariable @Positive(message = "must be a positive integer") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int size) {
        return service.findByOwnerId(ownerId, page, size);
    }
}
