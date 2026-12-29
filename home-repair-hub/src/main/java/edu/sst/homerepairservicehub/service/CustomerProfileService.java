package edu.sst.homerepairservicehub.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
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
            throw new InvalidRequestException("Request body is required");
        }
        String name = validateText(req.name(), "name", 2, 100);
        String email = validateEmail(req.email());
        String description = validateText(req.description(), "description", 5, 1000);
        List<String> tags = normalizeTags(req.tags());

        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setTags(tags);

        return toResponse(saveHandlingDuplicateEmail(profile, email));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(repository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest req) {
        CustomerProfile profile = findProfileOrThrow(id);
        if (req == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String name = validateText(req.name(), "name", 2, 100);
        String email = validateEmail(req.email());
        String description = validateText(req.description(), "description", 5, 1000);
        List<String> tags = normalizeTags(req.tags());

        ensureEmailAvailable(email, id);

        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setTags(tags);

        return toResponse(saveHandlingDuplicateEmail(profile, email));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest req) {
        if (req == null) {
            throw new InvalidRequestException("Request body is required");
        }
        CustomerProfile profile = findProfileOrThrow(id);

        Map<String, String> errors = new LinkedHashMap<>();
        if (req.isNameProvided() && req.getName() == null) {
            errors.put("name", "must not be null");
        }
        if (req.isEmailProvided() && req.getEmail() == null) {
            errors.put("email", "must not be null");
        }
        if (req.isDescriptionProvided() && req.getDescription() == null) {
            errors.put("description", "must not be null");
        }
        if (req.isTagsProvided() && req.getTags() == null) {
            errors.put("tags", "must not be null");
        }
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Validation failed", errors);
        }

        String name = req.isNameProvided() ? validateText(req.getName(), "name", 2, 100) : null;
        String email = req.isEmailProvided() ? validateEmail(req.getEmail()) : null;
        String description = req.isDescriptionProvided()
                ? validateText(req.getDescription(), "description", 5, 1000)
                : null;
        List<String> tags = req.isTagsProvided() ? normalizeTags(req.getTags()) : null;

        if (email != null) {
            ensureEmailAvailable(email, id);
        }

        boolean changed = false;
        if (req.isNameProvided()) {
            profile.setName(name);
            changed = true;
        }
        if (req.isEmailProvided()) {
            profile.setEmail(email);
            changed = true;
        }
        if (req.isDescriptionProvided()) {
            profile.setDescription(description);
            changed = true;
        }
        if (req.isTagsProvided()) {
            profile.setTags(tags);
            changed = true;
        }

        if (!changed) {
            return toResponse(profile);
        }
        return toResponse(saveHandlingDuplicateEmail(profile, profile.getEmail()));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(repository.findDistinctByTag(normalizedTag, pageable));
    }

    private CustomerProfile findProfileOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerProfileNotFoundException(
                        "CustomerProfile not found with id: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateCustomerProfileEmailException(
                        "Contact email already exists: " + email);
            }
        });
    }

    private CustomerProfile saveHandlingDuplicateEmail(CustomerProfile profile, String email) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateCustomerProfileEmailException(
                    "Contact email already exists: " + email);
        }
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

    private String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidRequestException("Validation failed", Map.of("email", "must not be blank"));
        }
        String trimmed = email.trim();
        if (trimmed.length() > 254) {
            throw new InvalidRequestException("Validation failed", Map.of("email", "must be at most 254 characters"));
        }
        int atIndex = trimmed.indexOf('@');
        boolean hasWhitespace = trimmed.chars().anyMatch(Character::isWhitespace);
        if (hasWhitespace || atIndex <= 0 || atIndex != trimmed.lastIndexOf('@') || atIndex == trimmed.length() - 1) {
            throw new InvalidRequestException("Validation failed", Map.of("email", "must be a valid email address"));
        }
        String domain = trimmed.substring(atIndex + 1);
        if (!domain.contains(".") || domain.startsWith(".") || domain.endsWith(".")) {
            throw new InvalidRequestException("Validation failed", Map.of("email", "must be a valid email address"));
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

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                List.copyOf(profile.getTags()));
    }

    private CustomerProfilePageResponse toPageResponse(Page<CustomerProfile> page) {
        List<CustomerProfileResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = page.getTotalElements() == 0;
        return new CustomerProfilePageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                noMatches || page.isFirst(),
                noMatches || page.isLast());
    }
}
