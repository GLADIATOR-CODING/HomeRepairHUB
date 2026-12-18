package edu.sst.homerepairservicehub.dto;

import java.util.List;

public record CustomerProfileCreateRequest(String name, String email, String description, List<String> tags) {
}
