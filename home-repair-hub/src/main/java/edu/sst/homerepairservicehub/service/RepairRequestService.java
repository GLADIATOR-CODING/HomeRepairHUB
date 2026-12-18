package edu.sst.homerepairservicehub.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = requireNonBlank(req.title(), "title");
        String description = requireNonBlank(req.description(), "description");
        List<String> tags = normalizeTags(req.tags());
        if (req.ownerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must not be null");
        }
        CustomerProfile owner = findOwnerOrThrow(req.ownerId());

        RepairRequest repairRequest = new RepairRequest();
        repairRequest.setTitle(title);
        repairRequest.setDescription(description);
        repairRequest.setTags(tags);
        repairRequest.setOwner(owner);

        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(findRequestOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest req) {
        RepairRequest repairRequest = findRequestOrThrow(id);
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = requireNonBlank(req.title(), "title");
        String description = requireNonBlank(req.description(), "description");
        List<String> tags = normalizeTags(req.tags());
        if (req.ownerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must not be null");
        }
        CustomerProfile owner = findOwnerOrThrow(req.ownerId());

        repairRequest.setTitle(title);
        repairRequest.setDescription(description);
        repairRequest.setTags(tags);
        repairRequest.setOwner(owner);

        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest req) {
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        RepairRequest repairRequest = findRequestOrThrow(id);

        if (req.title() != null) {
            repairRequest.setTitle(requireNonBlank(req.title(), "title"));
        }
        if (req.description() != null) {
            repairRequest.setDescription(requireNonBlank(req.description(), "description"));
        }
        if (req.tags() != null) {
            repairRequest.setTags(normalizeTags(req.tags()));
        }
        if (req.ownerId() != null) {
            repairRequest.setOwner(findOwnerOrThrow(req.ownerId()));
        }

        return toResponse(repairRequestRepository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "tag");
        return repairRequestRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + ownerId);
        }
        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private RepairRequest findRequestOrThrow(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found with id: " + id));
    }

    private CustomerProfile findOwnerOrThrow(Long ownerId) {
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + ownerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must not be null");
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must not contain blank entries");
            }
            String trimmed = tag.trim();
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
}
