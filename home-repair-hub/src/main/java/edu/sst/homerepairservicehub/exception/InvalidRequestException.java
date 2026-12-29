package edu.sst.homerepairservicehub.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class InvalidRequestException extends RuntimeException {

    private final Map<String, String> errors;

    public InvalidRequestException(String message) {
        super(message);
        this.errors = Map.of();
    }

    public InvalidRequestException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors == null ? Map.of() : new LinkedHashMap<>(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
