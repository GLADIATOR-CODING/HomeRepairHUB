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

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest req) {
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = requireNonBlank(req.name(), "name");
        String email = validateEmail(req.email());
        String description = requireNonBlank(req.description(), "description");
        List<String> tags = normalizeTags(req.tags());

        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setTags(tags);

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest req) {
        CustomerProfile profile = findProfileOrThrow(id);
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = requireNonBlank(req.name(), "name");
        String email = validateEmail(req.email());
        String description = requireNonBlank(req.description(), "description");
        List<String> tags = normalizeTags(req.tags());

        ensureEmailAvailable(email, id);

        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setTags(tags);

        return toResponse(repository.save(profile));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest req) {
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        CustomerProfile profile = findProfileOrThrow(id);

        if (req.name() != null) {
            profile.setName(requireNonBlank(req.name(), "name"));
        }
        if (req.email() != null) {
            String email = validateEmail(req.email());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (req.description() != null) {
            profile.setDescription(requireNonBlank(req.description(), "description"));
        }
        if (req.tags() != null) {
            profile.setTags(normalizeTags(req.tags()));
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "tag");
        return repository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private CustomerProfile findProfileOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Contact email already exists: " + email);
            }
        });
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private String validateEmail(String email) {
        String trimmed = requireNonBlank(email, "email");
        int atIndex = trimmed.indexOf('@');
        boolean hasWhitespace = trimmed.chars().anyMatch(Character::isWhitespace);
        if (hasWhitespace || atIndex <= 0 || atIndex != trimmed.lastIndexOf('@') || atIndex == trimmed.length() - 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be a valid email address");
        }
        String domain = trimmed.substring(atIndex + 1);
        if (!domain.contains(".") || domain.startsWith(".") || domain.endsWith(".")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be a valid email address");
        }
        return trimmed;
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

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                List.copyOf(profile.getTags()));
    }
}
