package com.proofpoint.filesystem.utils;

import com.proofpoint.filesystem.interfaces.IEntity;
import java.util.Arrays;
import java.util.List;

public class PathHelper {
    public static final String PATH_SEPARATOR = "\\";
    
    public static List<String> splitPath(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        return Arrays.asList(path.split("\\\\"));
    }
    
    public static String joinPath(String... parts) {
        return String.join(PATH_SEPARATOR, parts);
    }
    
    public static String getParentPath(String path) {
        List<String> parts = splitPath(path);
        if (parts.size() <= 1) {
            return null; // No parent for root
        }
        return String.join(PATH_SEPARATOR, parts.subList(0, parts.size() - 1));
    }
    
    public static String getFileName(String path) {
        List<String> parts = splitPath(path);
        return parts.get(parts.size() - 1);
    }
}
