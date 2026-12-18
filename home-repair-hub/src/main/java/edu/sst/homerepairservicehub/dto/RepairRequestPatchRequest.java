package edu.sst.homerepairservicehub.dto;

import java.util.List;

public record RepairRequestPatchRequest(String title, String description, List<String> tags, Long ownerId) {}
