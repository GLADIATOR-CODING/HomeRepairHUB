package edu.sst.homerepairservicehub.dto;

import java.util.Map;

public record ErrorResponse(
        int status,
        String message,
        String path,
        Map<String, String> errors) {}
