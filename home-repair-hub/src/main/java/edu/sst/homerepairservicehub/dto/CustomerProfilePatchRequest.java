package edu.sst.homerepairservicehub.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "must be between 2 and 100 characters")
    private String name;
    private boolean nameProvided;

    @Size(min = 1, max = 254, message = "must be between 1 and 254 characters")
    @Email(message = "must be a valid email address")
    private String email;
    private boolean emailProvided;

    @Size(min = 5, max = 1000, message = "must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "must contain at most 10 tags")
    private List<@NotBlank(message = "tag must not be blank")
            @Size(min = 1, max = 40, message = "tag must be between 1 and 40 characters") String> tags;
    private boolean tagsProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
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
}
