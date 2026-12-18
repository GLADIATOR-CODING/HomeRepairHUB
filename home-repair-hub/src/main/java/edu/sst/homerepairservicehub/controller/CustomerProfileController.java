package edu.sst.homerepairservicehub.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.CustomerProfileService;

@RestController
@RequestMapping("/api/profiles")
public class CustomerProfileController {

    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerProfileResponse create(@RequestBody CustomerProfileCreateRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<CustomerProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CustomerProfileResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerProfileResponse replace(@PathVariable Long id, @RequestBody CustomerProfileReplaceRequest req) {
        return service.replace(id, req);
    }

    @PatchMapping("/{id}")
    public CustomerProfileResponse patch(@PathVariable Long id, @RequestBody CustomerProfilePatchRequest req) {
        return service.patch(id, req);
    }

    @GetMapping("/search")
    public List<CustomerProfileResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }
}