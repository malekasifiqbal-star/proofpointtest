package com.proofpoint.filesystem.core;

import com.proofpoint.filesystem.entities.*;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.exceptions.DuplicateNameException;
import com.proofpoint.filesystem.exceptions.InvalidPathException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class FileSystemTest {
    private FileSystem fileSystem;
    
    @BeforeEach
    void setUp() {
        fileSystem = new FileSystem();
    }
    
    @Test
    void shouldCreateDrive() {
        Drive drive = fileSystem.createDrive("C");
        
        assertThat(drive.getName()).isEqualTo("C");
        assertThat(fileSystem.getDrive("C")).isEqualTo(drive);
    }
    
    @Test
    void shouldNotAllowDuplicateDriveNames() {
        fileSystem.createDrive("C");
        
        assertThatThrownBy(() -> fileSystem.createDrive("C"))
            .isInstanceOf(DuplicateNameException.class);
    }
    
    @Test
    void shouldGetAllDrives() {
        Drive driveC = fileSystem.createDrive("C");
        Drive driveD = fileSystem.createDrive("D");
        
        assertThat(fileSystem.getAllDrives()).containsExactlyInAnyOrder(driveC, driveD);
    }
    
    @Test
    void shouldRemoveDrive() {
        fileSystem.createDrive("C");
        
        boolean removed = fileSystem.removeDrive("C");
        
        assertThat(removed).isTrue();
        assertThat(fileSystem.getDrive("C")).isNull();
    }
    
    @Test
    void shouldCreateFolder() {
        fileSystem.createDrive("C");
        
        Folder folder = fileSystem.createFolder("C", "C", "Documents");
        
        assertThat(folder.getName()).isEqualTo("Documents");
        assertThat(folder.getPath()).isEqualTo("C\\Documents");
    }
    
    @Test
    void shouldCreateTextFile() {
        fileSystem.createDrive("C");
        
        TextFile textFile = (TextFile) fileSystem.createFile("C", "C", "readme.txt", "Hello World");
        
        assertThat(textFile.getName()).isEqualTo("readme.txt");
        assertThat(textFile.getContent()).isEqualTo("Hello World");
        assertThat(textFile.getPath()).isEqualTo("C\\readme.txt");
    }
    
    @Test
    void shouldCreateZipFile() {
        fileSystem.createDrive("C");
        
        ZipFile zipFile = (ZipFile) fileSystem.createFile("C", "C", "archive.zip", null);
        
        assertThat(zipFile.getName()).isEqualTo("archive.zip");
        assertThat(zipFile.getPath()).isEqualTo("C\\archive.zip");
    }
    
    @Test
    void shouldFindEntityByPath() {
        fileSystem.createDrive("C");
        fileSystem.createFolder("C", "C", "Documents");
        TextFile textFile = (TextFile) fileSystem.createFile("C", "C\\Documents", "test.txt", "content");
        
        IEntity found = fileSystem.findByPath("C\\Documents\\test.txt");
        
        assertThat(found).isEqualTo(textFile);
    }
    
    @Test
    void shouldThrowExceptionForInvalidPath() {
        fileSystem.createDrive("C");
        
        assertThatThrownBy(() -> fileSystem.findByPath("C\\NonExistent\\file.txt"))
            .isInstanceOf(InvalidPathException.class);
    }
    
    @Test
    void shouldDeleteEntity() {
        fileSystem.createDrive("C");
        fileSystem.createFile("C", "C", "delete-me.txt", "content");
        
        fileSystem.delete("C\\delete-me.txt");
        
        assertThatThrownBy(() -> fileSystem.findByPath("C\\delete-me.txt"))
            .isInstanceOf(InvalidPathException.class);
    }
    
    @Test
    void shouldDeleteDrive() {
        fileSystem.createDrive("C");
        
        fileSystem.delete("C");
        
        assertThat(fileSystem.getDrive("C")).isNull();
    }
}
