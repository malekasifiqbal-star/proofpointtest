package com.proofpoint.filesystem.core;

import java.util.List;
import com.proofpoint.filesystem.entities.Drive;
import com.proofpoint.filesystem.exceptions.InvalidPathException;
import com.proofpoint.filesystem.interfaces.IContainer;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.utils.PathHelper;

public class PathResolver {
    
    public static IEntity resolvePath(Drive rootDrive, String path) {
        if (path == null || path.isEmpty()) {
            throw new InvalidPathException("Path cannot be null or empty");
        }
        
        List<String> pathParts = PathHelper.splitPath(path);
        
        // First part should be the drive name
        if (!pathParts.get(0).equals(rootDrive.getName())) {
            throw new InvalidPathException("Path must start with drive name: " + rootDrive.getName());
        }
        
        IEntity current = rootDrive;
        
        // Traverse the path
        for (int i = 1; i < pathParts.size(); i++) {
            if (!(current instanceof IContainer)) {
                throw new InvalidPathException("Cannot traverse into non-container entity: " + current.getName());
            }
            
            IContainer container = (IContainer) current;
            current = container.getChild(pathParts.get(i));
            
            if (current == null) {
                throw new InvalidPathException("Entity not found: " + pathParts.get(i));
            }
        }
        
        return current;
    }
    
    public static IContainer getParentContainer(Drive rootDrive, String path) {
        String parentPath = PathHelper.getParentPath(path);
        if (parentPath == null) {
            return null; // Root has no parent
        }
        
        IEntity parent = resolvePath(rootDrive, parentPath);
        if (!(parent instanceof IContainer)) {
            throw new InvalidPathException("Parent is not a container: " + parentPath);
        }
        
        return (IContainer) parent;
    }
}
