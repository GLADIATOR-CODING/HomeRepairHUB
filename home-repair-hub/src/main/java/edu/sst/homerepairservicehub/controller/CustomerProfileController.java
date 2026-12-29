package edu.sst.homerepairservicehub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class CustomerProfileController {

    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerProfileResponse create(@Valid @RequestBody CustomerProfileCreateRequest req) {
        return service.create(req);
    }

    @GetMapping
    public CustomerProfilePageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int size) {
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public CustomerProfileResponse findById(
            @PathVariable @Positive(message = "must be a positive integer") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerProfileResponse replace(
            @PathVariable @Positive(message = "must be a positive integer") Long id,
            @Valid @RequestBody CustomerProfileReplaceRequest req) {
        return service.replace(id, req);
    }

    @PatchMapping("/{id}")
    public CustomerProfileResponse patch(
            @PathVariable @Positive(message = "must be a positive integer") Long id,
            @Valid @RequestBody CustomerProfilePatchRequest req) {
        return service.patch(id, req);
    }

    @GetMapping("/search")
    public CustomerProfilePageResponse searchByTag(
            @RequestParam @NotBlank(message = "must not be blank") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int size) {
        return service.searchByTag(tag, page, size);
    }
}
