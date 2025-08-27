package com.proofpoint.filesystem.core;

import com.proofpoint.filesystem.entities.*;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.enums.EntityType;
import com.proofpoint.filesystem.exceptions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class FileSystemOperationsTest {
    private FileSystem fileSystem;
    
    @BeforeEach
    void setUp() {
        fileSystem = new FileSystem();
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        fileSystem.createFolder("C", "C\\Documents", "Work");
        fileSystem.createFile("C", "C\\Documents", "readme.txt", "Original content");
    }
    
    // ===========================================
    // CREATE OPERATION TESTS
    // ===========================================
    
    @Test
    void shouldCreateFolder() {
        IEntity folder = fileSystem.create(EntityType.FOLDER, "Projects", "C\\Documents");
        
        assertThat(folder).isInstanceOf(Folder.class);
        assertThat(folder.getName()).isEqualTo("Projects");
        assertThat(folder.getPath()).isEqualTo("C\\Documents\\Projects");
    }
    
    @Test
    void shouldCreateTextFile() {
        IEntity textFile = fileSystem.create(EntityType.TEXT_FILE, "notes.txt", "C\\Documents\\Work");
        
        assertThat(textFile).isInstanceOf(TextFile.class);
        assertThat(textFile.getName()).isEqualTo("notes.txt");
        assertThat(textFile.getPath()).isEqualTo("C\\Documents\\Work\\notes.txt");
        assertThat(((TextFile) textFile).getContent()).isEmpty();
    }
    
    @Test
    void shouldCreateZipFile() {
        IEntity zipFile = fileSystem.create(EntityType.ZIP_FILE, "archive.zip", "C\\Documents");
        
        assertThat(zipFile).isInstanceOf(ZipFile.class);
        assertThat(zipFile.getName()).isEqualTo("archive.zip");
        assertThat(zipFile.getPath()).isEqualTo("C\\Documents\\archive.zip");
    }
    
    @Test
    void shouldCreateDrive() {
        IEntity drive = fileSystem.create(EntityType.DRIVE, "D", null);
        
        assertThat(drive).isInstanceOf(Drive.class);
        assertThat(drive.getName()).isEqualTo("D");
        assertThat(drive.getPath()).isEqualTo("D");
    }
    
    @Test
    void shouldThrowExceptionWhenCreatingDriveWithParent() {
        assertThatThrownBy(() -> fileSystem.create(EntityType.DRIVE, "D", "C"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("A drive cannot have a parent");
    }
    
    @Test
    void shouldThrowExceptionWhenParentPathNotFound() {
        assertThatThrownBy(() -> fileSystem.create(EntityType.FOLDER, "NewFolder", "C\\NonExistent"))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Parent path not found");
    }
    
    @Test
    void shouldThrowExceptionWhenParentIsNotContainer() {
        assertThatThrownBy(() -> fileSystem.create(EntityType.FOLDER, "NewFolder", "C\\Documents\\readme.txt"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Parent is not a container");
    }
    
    @Test
    void shouldThrowExceptionWhenEntityAlreadyExists() {
        assertThatThrownBy(() -> fileSystem.create(EntityType.FOLDER, "Work", "C\\Documents"))
            .isInstanceOf(EntityAlreadyExistsException.class)
            .hasMessageContaining("Entity with name 'Work' already exists");
    }
    
    @Test
    void shouldThrowExceptionForNonDriveWithoutParent() {
        assertThatThrownBy(() -> fileSystem.create(EntityType.FOLDER, "Orphan", null))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Non-drive entities must have a parent");
    }
    
    // ===========================================
    // DELETE OPERATION TESTS
    // ===========================================
    
    @Test
    void shouldDeleteTextFile() {
        fileSystem.delete("C\\Documents\\readme.txt");
        
        assertThatThrownBy(() -> fileSystem.findByPath("C\\Documents\\readme.txt"))
            .isInstanceOf(InvalidPathException.class);
    }
    
    @Test
    void shouldDeleteFolder() {
        fileSystem.delete("C\\Documents\\Work");
        
        assertThatThrownBy(() -> fileSystem.findByPath("C\\Documents\\Work"))
            .isInstanceOf(InvalidPathException.class);
    }
    
    @Test
    void shouldDeleteDrive() {
        fileSystem.delete("C");
        
        assertThat(fileSystem.getDrive("C")).isNull();
    }
    
    @Test
    void shouldThrowExceptionWhenDeletingNonExistentPath() {
        assertThatThrownBy(() -> fileSystem.delete("C\\NonExistent\\file.txt"))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Path not found");
    }
    
    // ===========================================
    // MOVE OPERATION TESTS
    // ===========================================
    
    @Test
    void shouldMoveFileToAnotherFolder() {
        fileSystem.move("C\\Documents\\readme.txt", "C\\Documents\\Work");
        
        IEntity movedFile = fileSystem.findByPath("C\\Documents\\Work\\readme.txt");
        assertThat(movedFile).isNotNull();
        assertThat(movedFile.getName()).isEqualTo("readme.txt");
        assertThat(((TextFile) movedFile).getContent()).isEqualTo("Original content");
        
        // Original location should be empty
        assertThatThrownBy(() -> fileSystem.findByPath("C\\Documents\\readme.txt"))
            .isInstanceOf(InvalidPathException.class);
    }
    
    @Test
    void shouldMoveFolderWithContents() {
        fileSystem.createFile("C", "C\\Documents\\Work", "nested.txt", "nested content");
        fileSystem.createDrive("D");
        
        fileSystem.move("C\\Documents\\Work", "D");
        
        IEntity movedFolder = fileSystem.findByPath("D\\Work");
        assertThat(movedFolder).isNotNull();
        assertThat(movedFolder.getName()).isEqualTo("Work");
        
        // Check nested content is preserved
        IEntity nestedFile = fileSystem.findByPath("D\\Work\\nested.txt");
        assertThat(nestedFile).isNotNull();
        assertThat(((TextFile) nestedFile).getContent()).isEqualTo("nested content");
    }
    
    @Test
    void shouldThrowExceptionWhenMovingDrive() {
        fileSystem.createDrive("D");
        
        assertThatThrownBy(() -> fileSystem.move("C", "D"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Cannot move a drive");
    }
    
    @Test
    void shouldThrowExceptionWhenSourcePathNotFound() {
        assertThatThrownBy(() -> fileSystem.move("C\\NonExistent\\file.txt", "C\\Documents"))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Source path not found");
    }
    
    @Test
    void shouldThrowExceptionWhenDestinationPathNotFound() {
        assertThatThrownBy(() -> fileSystem.move("C\\Documents\\readme.txt", "C\\NonExistent"))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Destination path not found");
    }
    
    @Test
    void shouldThrowExceptionWhenDestinationIsNotContainer() {
        assertThatThrownBy(() -> fileSystem.move("C\\Documents\\Work", "C\\Documents\\readme.txt"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Destination is not a container");
    }
    
    @Test
    void shouldThrowExceptionWhenEntityAlreadyExistsAtDestination() {
        fileSystem.createFile("C", "C\\Documents\\Work", "readme.txt", "different content");
        
        assertThatThrownBy(() -> fileSystem.move("C\\Documents\\readme.txt", "C\\Documents\\Work"))
            .isInstanceOf(EntityAlreadyExistsException.class)
            .hasMessageContaining("Entity with name 'readme.txt' already exists at destination");
    }
    
    @Test
    void shouldThrowExceptionWhenMovingIntoSelf() {
        assertThatThrownBy(() -> fileSystem.move("C\\Documents", "C\\Documents\\Work"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Cannot move entity into itself or its descendants");
    }
    
    @Test
    void shouldThrowExceptionWhenMovingIntoDescendant() {
        fileSystem.createFolder("C", "C\\Documents\\Work", "SubWork");
        
        assertThatThrownBy(() -> fileSystem.move("C\\Documents", "C\\Documents\\Work\\SubWork"))
            .isInstanceOf(IllegalFileSystemOperationException.class)
            .hasMessageContaining("Cannot move entity into itself or its descendants");
    }
    
    // ===========================================
    // WRITE TO FILE OPERATION TESTS
    // ===========================================
    
    @Test
    void shouldWriteContentToTextFile() {
        String newContent = "This is new content for the file.";
        
        fileSystem.writeToFile("C\\Documents\\readme.txt", newContent);
        
        IEntity file = fileSystem.findByPath("C\\Documents\\readme.txt");
        assertThat(((TextFile) file).getContent()).isEqualTo(newContent);
    }
    
    @Test
    void shouldOverwriteExistingContent() {
        String firstContent = "First content";
        String secondContent = "Second content";
        
        fileSystem.writeToFile("C\\Documents\\readme.txt", firstContent);
        fileSystem.writeToFile("C\\Documents\\readme.txt", secondContent);
        
        IEntity file = fileSystem.findByPath("C\\Documents\\readme.txt");
        assertThat(((TextFile) file).getContent()).isEqualTo(secondContent);
    }
    
    @Test
    void shouldThrowExceptionWhenWritingToNonExistentFile() {
        assertThatThrownBy(() -> fileSystem.writeToFile("C\\Documents\\nonexistent.txt", "content"))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Path not found");
    }
    
    @Test
    void shouldThrowExceptionWhenWritingToNonTextFile() {
        assertThatThrownBy(() -> fileSystem.writeToFile("C\\Documents\\Work", "content"))
            .isInstanceOf(InvalidFileException.class)
            .hasMessageContaining("Entity at path is not a text file or zip file");
    }
    
    @Test
    void shouldWriteContentToZipFile() {
        // Create a zip file
        fileSystem.create(EntityType.ZIP_FILE, "archive.zip", "C\\Documents");
        
        // Write content to the zip file (now GZIP compressed)
        String zipContent = "This is content that will be compressed using GZIP compression algorithm";
        fileSystem.writeToFile("C\\Documents\\archive.zip", zipContent);
        
        // Verify the zip file was updated
        IEntity zipEntity = fileSystem.findByPath("C\\Documents\\archive.zip");
        assertThat(zipEntity).isInstanceOf(ZipFile.class);
        
        ZipFile zipFile = (ZipFile) zipEntity;
        byte[] compressedData = zipFile.getZipContent();
        assertThat(compressedData).isNotEmpty();
        
        // Verify it's GZIP compressed (check magic number)
        assertThat(compressedData[0]).isEqualTo((byte) 0x1F);
        assertThat(compressedData[1]).isEqualTo((byte) 0x8B);
    }
    
    @Test
    void shouldOverwriteZipFileContent() {
        // Create a zip file
        fileSystem.create(EntityType.ZIP_FILE, "archive.zip", "C\\Documents");
        
        // Write initial content
        String initialContent = "Initial content for compression";
        fileSystem.writeToFile("C\\Documents\\archive.zip", initialContent);
        
        ZipFile zipFile = (ZipFile) fileSystem.findByPath("C\\Documents\\archive.zip");
        byte[] initialCompressed = zipFile.getZipContent();
        
        // Overwrite with new content
        String newContent = "New content that replaces the old content completely";
        fileSystem.writeToFile("C\\Documents\\archive.zip", newContent);
        
        // Verify content was overwritten
        byte[] newCompressed = zipFile.getZipContent();
        assertThat(newCompressed).isNotEqualTo(initialCompressed);
        assertThat(newCompressed).isNotEmpty();
    }
    
    @Test
    void shouldHandleEmptyContentInZipFile() {
        fileSystem.create(EntityType.ZIP_FILE, "archive.zip", "C\\Documents");
        
        // Empty content should result in empty byte array for ZipFile
        fileSystem.writeToFile("C\\Documents\\archive.zip", "");
        
        ZipFile zipFile = (ZipFile) fileSystem.findByPath("C\\Documents\\archive.zip");
        byte[] content = zipFile.getZipContent();
        assertThat(content).isEmpty();
    }
    
    @Test
    void shouldThrowExceptionWhenWritingNullContentToZipFile() {
        fileSystem.create(EntityType.ZIP_FILE, "archive.zip", "C\\Documents");
        
        assertThatThrownBy(() -> fileSystem.writeToFile("C\\Documents\\archive.zip", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Content cannot be null for zip file");
    }
    
    // ===========================================
    // INTEGRATION TESTS
    // ===========================================
    
    @Test
    void shouldPerformComplexOperationsSequence() {
        // Create a complex structure
        fileSystem.create(EntityType.FOLDER, "Projects", "C");
        fileSystem.create(EntityType.FOLDER, "Java", "C\\Projects");
        fileSystem.create(EntityType.TEXT_FILE, "Main.java", "C\\Projects\\Java");
        
        // Write content
        fileSystem.writeToFile("C\\Projects\\Java\\Main.java", "public class Main { }");
        
        // Move to Documents
        fileSystem.move("C\\Projects\\Java", "C\\Documents");
        
        // Verify the result
        IEntity javaFile = fileSystem.findByPath("C\\Documents\\Java\\Main.java");
        assertThat(javaFile).isNotNull();
        assertThat(((TextFile) javaFile).getContent()).isEqualTo("public class Main { }");
        
        // Clean up
        fileSystem.delete("C\\Documents\\Java");
        fileSystem.delete("C\\Projects");
        
        // Verify cleanup
        assertThatThrownBy(() -> fileSystem.findByPath("C\\Documents\\Java"))
            .isInstanceOf(InvalidPathException.class);
        assertThatThrownBy(() -> fileSystem.findByPath("C\\Projects"))
            .isInstanceOf(InvalidPathException.class);
    }
}
