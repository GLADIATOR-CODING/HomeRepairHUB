package edu.sst.homerepairservicehub.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;

@Service
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest req) {
        if (req == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String title = validateText(req.title(), "title", 2, 100);
        String description = validateText(req.description(), "description", 5, 1000);
        List<String> tags = normalizeTags(req.tags());
        Long ownerId = validateOwnerId(req.ownerId());
        CustomerProfile owner = findOwnerOrThrow(ownerId);

        RepairRequest repairRequest = new RepairRequest();
        repairRequest.setTitle(title);
        repairRequest.setDescription(description);
        repairRequest.setTags(tags);
        repairRequest.setOwner(owner);

        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(repairRequestRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(findRequestOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest req) {
        RepairRequest repairRequest = findRequestOrThrow(id);
        if (req == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String title = validateText(req.title(), "title", 2, 100);
        String description = validateText(req.description(), "description", 5, 1000);
        List<String> tags = normalizeTags(req.tags());
        Long ownerId = validateOwnerId(req.ownerId());
        CustomerProfile owner = findOwnerOrThrow(ownerId);

        repairRequest.setTitle(title);
        repairRequest.setDescription(description);
        repairRequest.setTags(tags);
        repairRequest.setOwner(owner);

        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest req) {
        if (req == null) {
            throw new InvalidRequestException("Request body is required");
        }
        RepairRequest repairRequest = findRequestOrThrow(id);

        Map<String, String> errors = new LinkedHashMap<>();
        if (req.isTitleProvided() && req.getTitle() == null) {
            errors.put("title", "must not be null");
        }
        if (req.isDescriptionProvided() && req.getDescription() == null) {
            errors.put("description", "must not be null");
        }
        if (req.isTagsProvided() && req.getTags() == null) {
            errors.put("tags", "must not be null");
        }
        if (req.isOwnerIdProvided() && req.getOwnerId() == null) {
            errors.put("ownerId", "must not be null");
        }
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Validation failed", errors);
        }

        String title = req.isTitleProvided() ? validateText(req.getTitle(), "title", 2, 100) : null;
        String description = req.isDescriptionProvided()
                ? validateText(req.getDescription(), "description", 5, 1000)
                : null;
        List<String> tags = req.isTagsProvided() ? normalizeTags(req.getTags()) : null;
        CustomerProfile owner = req.isOwnerIdProvided()
                ? findOwnerOrThrow(validateOwnerId(req.getOwnerId()))
                : null;

        boolean changed = false;
        if (req.isTitleProvided()) {
            repairRequest.setTitle(title);
            changed = true;
        }
        if (req.isDescriptionProvided()) {
            repairRequest.setDescription(description);
            changed = true;
        }
        if (req.isTagsProvided()) {
            repairRequest.setTags(tags);
            changed = true;
        }
        if (req.isOwnerIdProvided()) {
            repairRequest.setOwner(owner);
            changed = true;
        }

        if (!changed) {
            return toResponse(repairRequest);
        }
        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(repairRequestRepository.findDistinctByTag(normalizedTag, pageable));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        Long validOwnerId = validateOwnerId(ownerId);
        Pageable pageable = buildPageable(page, size);
        if (!customerProfileRepository.existsById(validOwnerId)) {
            throw new CustomerProfileNotFoundException(
                    "CustomerProfile not found with id: " + validOwnerId);
        }
        return toPageResponse(repairRequestRepository.findByOwner_Id(validOwnerId, pageable));
    }

    private RepairRequest findRequestOrThrow(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new RepairRequestNotFoundException(
                        "RepairRequest not found with id: " + id));
    }

    private CustomerProfile findOwnerOrThrow(Long ownerId) {
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new CustomerProfileNotFoundException(
                        "CustomerProfile not found with id: " + ownerId));
    }

    private Long validateOwnerId(Long ownerId) {
        if (ownerId == null) {
            throw new InvalidRequestException("Validation failed", Map.of("ownerId", "must not be null"));
        }
        if (ownerId <= 0) {
            throw new InvalidRequestException("Validation failed", Map.of("ownerId", "must be a positive integer"));
        }
        return ownerId;
    }

    private Pageable buildPageable(int page, int size) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (page < 0) {
            errors.put("page", "must be 0 or greater");
        }
        if (size < 1 || size > 100) {
            errors.put("size", "must be between 1 and 100");
        }
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Validation failed", errors);
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private String validateText(String value, String fieldName, int min, int max) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException("Validation failed", Map.of(fieldName, "must not be blank"));
        }
        String trimmed = value.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(
                    "Validation failed",
                    Map.of(fieldName, "must be between " + min + " and " + max + " characters"));
        }
        return trimmed;
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            throw new InvalidRequestException("Validation failed", Map.of("tags", "must not be null"));
        }
        if (tags.size() > 10) {
            throw new InvalidRequestException("Validation failed", Map.of("tags", "must contain at most 10 tags"));
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new InvalidRequestException("Validation failed", Map.of("tags", "tag must not be blank"));
            }
            String trimmed = tag.trim();
            if (trimmed.length() > 40) {
                throw new InvalidRequestException(
                        "Validation failed",
                        Map.of("tags", "tag must be between 1 and 40 characters"));
            }
            deduplicated.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        return new ArrayList<>(deduplicated.values());
    }

    private RepairRequestResponse toResponse(RepairRequest repairRequest) {
        return new RepairRequestResponse(
                repairRequest.getId(),
                repairRequest.getTitle(),
                repairRequest.getDescription(),
                List.copyOf(repairRequest.getTags()),
                repairRequest.getOwner().getId());
    }

    private RepairRequestPageResponse toPageResponse(Page<RepairRequest> page) {
        List<RepairRequestResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = page.getTotalElements() == 0;
        return new RepairRequestPageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                noMatches || page.isFirst(),
                noMatches || page.isLast());
    }
}
