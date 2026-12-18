package edu.sst.homerepairservicehub.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.RepairRequestService;

@RestController
@RequestMapping("/api/listings")
public class RepairRequestController {

    private final RepairRequestService service;

    public RepairRequestController(RepairRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairRequestResponse create(@RequestBody RepairRequestCreateRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<RepairRequestResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public RepairRequestResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public RepairRequestResponse replace(@PathVariable Long id, @RequestBody RepairRequestReplaceRequest req) {
        return service.replace(id, req);
    }

    @PatchMapping("/{id}")
    public RepairRequestResponse patch(@PathVariable Long id, @RequestBody RepairRequestPatchRequest req) {
        return service.patch(id, req);
    }

    @GetMapping("/search")
    public List<RepairRequestResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<RepairRequestResponse> findByOwnerId(@PathVariable Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}