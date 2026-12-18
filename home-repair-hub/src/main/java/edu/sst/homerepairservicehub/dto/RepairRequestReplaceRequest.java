package edu.sst.homerepairservicehub.dto;

import java.util.List;

public record RepairRequestReplaceRequest(String title, String description, List<String> tags, Long ownerId) {}
