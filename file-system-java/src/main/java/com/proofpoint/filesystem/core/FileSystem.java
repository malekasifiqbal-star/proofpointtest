package com.proofpoint.filesystem.core;

import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.interfaces.IContainer;
import com.proofpoint.filesystem.interfaces.IFile;
import com.proofpoint.filesystem.entities.*;
import com.proofpoint.filesystem.enums.EntityType;
import com.proofpoint.filesystem.exceptions.*;
import com.proofpoint.filesystem.utils.ValidationHelper;

import java.io.IOException;
import java.util.*;

public class FileSystem {
    private Map<String, Drive> drives;
    
    public FileSystem() {
        this.drives = new HashMap<>();
    }
    
    public Drive createDrive(String name) {
        ValidationHelper.validateName(name);
        
        if (drives.containsKey(name)) {
            throw new DuplicateNameException("Drive with name '" + name + "' already exists");
        }
        
        Drive drive = new Drive(name);
        drives.put(name, drive);
        return drive;
    }
    
    public Drive getDrive(String name) {
        return drives.get(name);
    }
    
    public List<Drive> getAllDrives() {
        return new ArrayList<>(drives.values());
    }
    
    public boolean removeDrive(String name) {
        return drives.remove(name) != null;
    }
    
    // ===========================================
    // FILE SYSTEM OPERATIONS (as per requirements)
    // ===========================================
    
    /**
     * Creates a new entity.
     * Arguments: Type, Name, Path of parent.
     * Exceptions: Path not found; Path already exists; Illegal File System Operation
     */
    public IEntity create(EntityType type, String name, String parentPath) {
        ValidationHelper.validateName(name);
        
        // Validate entity type
        if (type == null) {
            throw new IllegalArgumentException("Entity type cannot be null");
        }
        
        // Handle drive creation separately
        if (type == EntityType.DRIVE) {
            if (parentPath != null && !parentPath.isEmpty()) {
                throw new IllegalFileSystemOperationException("A drive cannot have a parent");
            }
            return createDrive(name);
        }
        
        // For non-drive entities, parent path is required
        if (parentPath == null || parentPath.isEmpty()) {
            throw new IllegalFileSystemOperationException("Non-drive entities must have a parent");
        }
        
        // Find parent container
        IEntity parentEntity;
        try {
            parentEntity = findByPath(parentPath);
        } catch (InvalidPathException e) {
            throw new EntityNotFoundException("Parent path not found: " + parentPath);
        }
        
        if (!(parentEntity instanceof IContainer)) {
            throw new IllegalFileSystemOperationException("Parent is not a container: " + parentPath);
        }
        
        IContainer parent = (IContainer) parentEntity;
        
        // Check if entity already exists
        if (parent.hasChild(name)) {
            throw new EntityAlreadyExistsException("Entity with name '" + name + "' already exists at path: " + parentPath);
        }
        
        // Create the entity based on type
        IEntity newEntity;
        switch (type) {
            case FOLDER:
                newEntity = new Folder(name);
                break;
            case TEXT_FILE:
                newEntity = new TextFile(name);
                break;
            case ZIP_FILE:
                newEntity = new ZipFile(name);
                break;
            default:
                throw new IllegalArgumentException("Unsupported entity type: " + type);
        }
        
        parent.addChild(newEntity);
        return newEntity;
    }
    
    /**
     * Deletes an existing entity (and all the entities it contains).
     * Arguments: Path
     * Exceptions: Path not found.
     */
    public void delete(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        IEntity entity;
        try {
            entity = findByPath(path);
        } catch (InvalidPathException e) {
            throw new EntityNotFoundException("Path not found: " + path);
        }
        
        if (entity.getType() == EntityType.DRIVE) {
            if (!removeDrive(entity.getName())) {
                throw new EntityNotFoundException("Drive not found: " + entity.getName());
            }
        } else {
            IContainer parent = entity.getParent();
            if (parent == null) {
                throw new IllegalFileSystemOperationException("Entity has no parent: " + path);
            }
            parent.removeChild(entity.getName());
        }
    }
    
    /**
     * Changes the parent of an entity (Move operation).
     * Arguments: Source Path, Destination Path.
     * Exceptions: Path not found; Path already exists, Illegal File System Operation.
     */
    public void move(String sourcePath, String destinationPath) {
        if (sourcePath == null || sourcePath.isEmpty()) {
            throw new IllegalArgumentException("Source path cannot be null or empty");
        }
        if (destinationPath == null || destinationPath.isEmpty()) {
            throw new IllegalArgumentException("Destination path cannot be null or empty");
        }
        
        // Find source entity
        IEntity sourceEntity;
        try {
            sourceEntity = findByPath(sourcePath);
        } catch (InvalidPathException e) {
            throw new EntityNotFoundException("Source path not found: " + sourcePath);
        }
        
        // Cannot move drives
        if (sourceEntity.getType() == EntityType.DRIVE) {
            throw new IllegalFileSystemOperationException("Cannot move a drive");
        }
        
        // Find destination parent
        IEntity destinationParent;
        try {
            destinationParent = findByPath(destinationPath);
        } catch (InvalidPathException e) {
            throw new EntityNotFoundException("Destination path not found: " + destinationPath);
        }
        
        if (!(destinationParent instanceof IContainer)) {
            throw new IllegalFileSystemOperationException("Destination is not a container: " + destinationPath);
        }
        
        IContainer destContainer = (IContainer) destinationParent;
        
        // Check if entity with same name already exists at destination
        if (destContainer.hasChild(sourceEntity.getName())) {
            throw new EntityAlreadyExistsException("Entity with name '" + sourceEntity.getName() + 
                "' already exists at destination: " + destinationPath);
        }
        
        // Check for circular reference (entity cannot be moved into itself or its descendants)
        if (isDescendantOf(destinationParent, sourceEntity)) {
            throw new IllegalFileSystemOperationException("Cannot move entity into itself or its descendants");
        }
        
        // Remove from current parent
        IContainer currentParent = sourceEntity.getParent();
        if (currentParent != null) {
            currentParent.removeChild(sourceEntity.getName());
        }
        
        // Add to new parent
        destContainer.addChild(sourceEntity);
    }
    
    /**
     * Changes the content of a text file.
     * Arguments: Path, Content
     * Exceptions: Path not found; Not a text file.
     */
    public void writeToFile(String path, String content) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        IEntity entity;
        try {
            entity = findByPath(path);
        } catch (InvalidPathException e) {
            throw new EntityNotFoundException("Path not found: " + path);
        }
        
        if (entity instanceof TextFile) {
            TextFile textFile = (TextFile) entity;
            textFile.setContent(content);
        } else if (entity instanceof ZipFile) {
            if (content == null) {
                throw new IllegalArgumentException("Content cannot be null for zip file");
            }
            
            try {
                ZipFile zipFile = (ZipFile) entity;
                zipFile.setContentFromString(content);
            } catch (java.io.IOException e) {
                throw new RuntimeException("Failed to create zip content: " + e.getMessage(), e);
            }
        } else {
            throw new InvalidFileException("Entity at path is not a text file or zip file: " + path);
        }
    }
    

    // ===========================================
    // HELPER METHODS
    // ===========================================

    /**
     * Checks if potential ancestor is a descendant of entity (prevents circular references)
     */
    private boolean isDescendantOf(IEntity potentialAncestor, IEntity entity) {
        if (!(entity instanceof IContainer)) {
            return false;
        }
        
        IContainer container = (IContainer) entity;
        for (IEntity child : container.getChildren()) {
            if (child == potentialAncestor) {
                return true;
            }
            if (isDescendantOf(potentialAncestor, child)) {
                return true;
            }
        }
        return false;
    }
    
    // ===========================================
    // LEGACY METHODS (for backward compatibility)
    // ===========================================
    
    public Folder createFolder(String driveName, String path, String folderName) {
        ValidationHelper.validateName(folderName);
        
        Drive drive = getDrive(driveName);
        if (drive == null) {
            throw new InvalidPathException("Drive not found: " + driveName);
        }
        
        IContainer parent = PathResolver.getParentContainer(drive, path + "\\" + folderName);
        if (parent == null) {
            parent = drive; // Creating in root
        }
        
        Folder folder = new Folder(folderName);
        parent.addChild(folder);
        return folder;
    }
    
    /**
     * Creates a file (TextFile or ZipFile) with optional content.
     * File type is automatically determined by the file extension:
     * - .zip files create ZipFile entities with GZIP compression
     * - All other extensions create TextFile entities
     * 
     * @param driveName The name of the drive
     * @param path The path where to create the file
     * @param fileName The name of the file (extension determines type)
     * @param content Optional content for the file (can be null)
     * @return The created file entity
     */
    public IFile createFile(String driveName, String path, String fileName, String content) {
        ValidationHelper.validateName(fileName);
        
        Drive drive = getDrive(driveName);
        if (drive == null) {
            throw new InvalidPathException("Drive not found: " + driveName);
        }
        
        IContainer parent = PathResolver.getParentContainer(drive, path + "\\" + fileName);
        if (parent == null) {
            parent = drive; // Creating in root
        }
        
        // Determine file type from extension
        IFile file;
        if (fileName.toLowerCase().endsWith(".zip")) {
            ZipFile zipFile = new ZipFile(fileName);
            if (content != null) {
                try {
                    zipFile.setContentFromString(content);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to set zip file content: " + e.getMessage(), e);
                }
            }
            file = zipFile;
        } else {
            // Default to TextFile for all other extensions
            file = new TextFile(fileName, content);
        }
        
        parent.addChild((IEntity) file);
        return file;
    }
    
    public IEntity findByPath(String path) {
        if (path == null || path.isEmpty()) {
            throw new InvalidPathException("Path cannot be null or empty");
        }
        
        String[] pathParts = path.split("\\\\");
        String driveName = pathParts[0];
        
        Drive drive = getDrive(driveName);
        if (drive == null) {
            throw new InvalidPathException("Drive not found: " + driveName);
        }
        
        return PathResolver.resolvePath(drive, path);
    }
    
    /**
     * Legacy delete method - returns boolean for backward compatibility
     */
    public boolean deleteLegacy(String path) {
        try {
            delete(path);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
