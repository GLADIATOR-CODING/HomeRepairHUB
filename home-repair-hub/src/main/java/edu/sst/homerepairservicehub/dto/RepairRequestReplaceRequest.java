package edu.sst.homerepairservicehub.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RepairRequestReplaceRequest(
        @NotBlank(message = "must not be blank")
        @Size(min = 2, max = 100, message = "must be between 2 and 100 characters")
        String title,
        @NotBlank(message = "must not be blank")
        @Size(min = 5, max = 1000, message = "must be between 5 and 1000 characters")
        String description,
        @NotNull(message = "must not be null")
        @Size(max = 10, message = "must contain at most 10 tags")
        List<@NotBlank(message = "tag must not be blank")
                @Size(min = 1, max = 40, message = "tag must be between 1 and 40 characters") String> tags,
        @NotNull(message = "must not be null")
        @Positive(message = "must be a positive integer")
        Long ownerId) {

    public RepairRequestReplaceRequest {
        title = title == null ? null : title.trim();
        description = description == null ? null : description.trim();
        if (tags != null) {
            List<String> trimmed = new ArrayList<>(tags.size());
            for (String tag : tags) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            tags = trimmed;
        }
    }
}
