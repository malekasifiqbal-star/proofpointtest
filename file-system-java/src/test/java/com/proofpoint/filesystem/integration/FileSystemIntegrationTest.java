package com.proofpoint.filesystem.integration;

import com.proofpoint.filesystem.core.FileSystem;
import com.proofpoint.filesystem.core.EntityManager;
import com.proofpoint.filesystem.entities.*;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.enums.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class FileSystemIntegrationTest {
    private FileSystem fileSystem;
    
    @BeforeEach
    void setUp() {
        fileSystem = new FileSystem();
    }
    
    @Test
    void shouldCreateComplexFileSystemStructure() {
        // Create drives
        fileSystem.createDrive("C");
        fileSystem.createDrive("D");

        // Create folder structure
        fileSystem.createFolder("C", "C", "Program Files");
        fileSystem.createFolder("C", "C", "Users");
        fileSystem.createFolder("C", "C\\Users", "john");
        fileSystem.createFolder("C", "C\\Users\\john", "Documents");
        fileSystem.createFolder("C", "C\\Users\\john", "Pictures");
        
        // Create text files
        fileSystem.createFile("C", "C\\Users\\john\\Documents", "resume.txt", "John's Resume");
        fileSystem.createFile("C", "C\\Users\\john\\Documents", "notes.txt", "Personal notes");
        
        // Create zip file with contents
        fileSystem.createFile("C", "C\\Users\\john\\Documents", "backup.zip", "Temp");
        fileSystem.createFile("C", "C\\Users\\john\\Documents\\backup.zip", "old_resume.txt", "Old resume");
        fileSystem.createFolder("C", "C\\Users\\john\\Documents\\backup.zip", "old_pictures");
        
        // Verify structure
        IEntity resume = fileSystem.findByPath("C\\Users\\john\\Documents\\resume.txt");
        assertThat(resume).isInstanceOf(TextFile.class);
        assertThat(((TextFile) resume).getContent()).isEqualTo("John's Resume");
        
        IEntity zipFile = fileSystem.findByPath("C\\Users\\john\\Documents\\backup.zip");
        assertThat(zipFile).isInstanceOf(ZipFile.class);
        
        IEntity archivedFile = fileSystem.findByPath("C\\Users\\john\\Documents\\backup.zip\\old_resume.txt");
        assertThat(archivedFile).isInstanceOf(TextFile.class);
    }
    
    @Test
    void shouldFindEntitiesByType() {
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        fileSystem.createFile("C", "C", "file1.txt", "content1");
        fileSystem.createFile("C", "C\\Documents", "file2.txt", "content2");
        fileSystem.createFile("C", "C", "archive.zip","zip content");
        
        Drive drive = fileSystem.getDrive("C");
        var textFiles = EntityManager.findByType(drive, EntityType.TEXT_FILE);
        var folders = EntityManager.findByType(drive, EntityType.FOLDER);
        var zipFiles = EntityManager.findByType(drive, EntityType.ZIP_FILE);
        
        assertThat(textFiles).hasSize(2);
        assertThat(folders).hasSize(1);
        assertThat(zipFiles).hasSize(1);
    }
    
    @Test
    void shouldFindEntitiesByName() {
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        fileSystem.createFile("C", "C", "test.txt", "content1");
        fileSystem.createFile("C", "C\\Documents", "test.txt", "content2");
        
        Drive drive = fileSystem.getDrive("C");
        var entities = EntityManager.findByName(drive, "test.txt");
        
        assertThat(entities).hasSize(2);
        assertThat(entities).allMatch(e -> e.getName().equals("test.txt"));
    }
    
    @Test
    void shouldHandleComplexZipStructure() {
        fileSystem.createDrive("C");
        
        // Create nested zip structure
        fileSystem.createFile("C", "C", "outer.zip","zip content");
        fileSystem.createFile("C", "C\\outer.zip", "inner.zip","zip content");
        fileSystem.createFolder("C", "C\\outer.zip\\inner.zip", "deep_folder");
        fileSystem.createFile("C", "C\\outer.zip\\inner.zip\\deep_folder", "deep_file.txt", "Deep content");
        
        IEntity deepFile = fileSystem.findByPath("C\\outer.zip\\inner.zip\\deep_folder\\deep_file.txt");
        assertThat(deepFile).isInstanceOf(TextFile.class);
        assertThat(((TextFile) deepFile).getContent()).isEqualTo("Deep content");
        assertThat(deepFile.getPath()).isEqualTo("C\\outer.zip\\inner.zip\\deep_folder\\deep_file.txt");
    }
    
    @Test
    void shouldMaintainParentChildRelationships() {
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        TextFile textFile = (TextFile) fileSystem.createFile("C", "C\\Documents", "test.txt", "content");
        
        Drive drive = fileSystem.getDrive("C");
        Folder documentsFolder = (Folder) fileSystem.findByPath("C\\Documents");
        
        // Verify parent-child relationships
        assertThat(textFile.getParent()).isEqualTo(documentsFolder);
        assertThat(documentsFolder.getParent()).isEqualTo(drive);
        assertThat(drive.getParent()).isNull();
        
        // Verify children collections
        assertThat(drive.getChildren()).hasSize(1);
        assertThat(documentsFolder.getChildren()).hasSize(1);
        assertThat(drive.getChildren()).contains(documentsFolder);
        assertThat(documentsFolder.getChildren()).contains(textFile);
    }
    
    @Test
    void shouldDeleteEntitiesAndUpdateRelationships() {
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        fileSystem.createFile("C", "C\\Documents", "test.txt", "content");
        
        Drive drive = fileSystem.getDrive("C");
        assertThat(drive.getChildren()).hasSize(1);
        
        // Delete the text file
        fileSystem.delete("C\\Documents\\test.txt");
        
        Folder documentsFolder = (Folder) fileSystem.findByPath("C\\Documents");
        assertThat(documentsFolder.getChildren()).isEmpty();
        
        // Delete the folder
        fileSystem.delete("C\\Documents");
        
        assertThat(drive.getChildren()).isEmpty();
    }
}
