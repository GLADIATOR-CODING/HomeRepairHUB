package edu.sst.homerepairservicehub.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class RepairRequestPatchRequest {

    @Size(min = 2, max = 100, message = "must be between 2 and 100 characters")
    private String title;
    private boolean titleProvided;

    @Size(min = 5, max = 1000, message = "must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "must contain at most 10 tags")
    private List<@NotBlank(message = "tag must not be blank")
            @Size(min = 1, max = 40, message = "tag must be between 1 and 40 characters") String> tags;
    private boolean tagsProvided;

    @Positive(message = "must be a positive integer")
    private Long ownerId;
    private boolean ownerIdProvided;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? null : title.trim();
        this.titleProvided = true;
    }

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        if (tags == null) {
            this.tags = null;
        } else {
            List<String> trimmed = new ArrayList<>(tags.size());
            for (String tag : tags) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            this.tags = trimmed;
        }
        this.tagsProvided = true;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }
}
