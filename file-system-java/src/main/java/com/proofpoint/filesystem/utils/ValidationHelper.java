package com.proofpoint.filesystem.utils;

import java.util.regex.Pattern;

public class ValidationHelper {
    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._\\s-]+$");
    
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && VALID_NAME_PATTERN.matcher(name).matches();
    }
    
    public static void validateName(String name) {
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Invalid name: " + name + ". Names must be alphanumeric and can contain dots, underscores, spaces, and hyphens.");
        }
    }
}
