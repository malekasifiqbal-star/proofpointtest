package com.proofpoint.filesystem.core;

import com.proofpoint.filesystem.entities.*;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.exceptions.InvalidPathException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class PathResolverTest {
    private Drive drive;
    private Folder documentsFolder;
    private TextFile textFile;
    
    @BeforeEach
    void setUp() {
        drive = new Drive("C");
        documentsFolder = new Folder("Documents");
        textFile = new TextFile("test.txt", "content");
        
        drive.addChild(documentsFolder);
        documentsFolder.addChild(textFile);
    }
    
    @Test
    void shouldResolveRootPath() {
        IEntity resolved = PathResolver.resolvePath(drive, "C");
        
        assertThat(resolved).isEqualTo(drive);
    }
    
    @Test
    void shouldResolveNestedPath() {
        IEntity resolved = PathResolver.resolvePath(drive, "C\\Documents\\test.txt");
        
        assertThat(resolved).isEqualTo(textFile);
    }
    
    @Test
    void shouldThrowExceptionForInvalidDriveName() {
        assertThatThrownBy(() -> PathResolver.resolvePath(drive, "D\\Documents"))
            .isInstanceOf(InvalidPathException.class)
            .hasMessageContaining("Path must start with drive name");
    }
    
    @Test
    void shouldThrowExceptionForNonExistentEntity() {
        assertThatThrownBy(() -> PathResolver.resolvePath(drive, "C\\NonExistent"))
            .isInstanceOf(InvalidPathException.class)
            .hasMessageContaining("Entity not found");
    }
    
    @Test
    void shouldThrowExceptionForTraversingIntoFile() {
        assertThatThrownBy(() -> PathResolver.resolvePath(drive, "C\\Documents\\test.txt\\invalid"))
            .isInstanceOf(InvalidPathException.class)
            .hasMessageContaining("Cannot traverse into non-container entity");
    }
    
    @Test
    void shouldGetParentContainer() {
        var parent = PathResolver.getParentContainer(drive, "C\\Documents\\test.txt");
        
        assertThat(parent).isEqualTo(documentsFolder);
    }
    
    @Test
    void shouldReturnNullForRootParent() {
        var parent = PathResolver.getParentContainer(drive, "C");
        
        assertThat(parent).isNull();
    }
    
    @Test
    void shouldThrowExceptionForNullOrEmptyPath() {
        assertThatThrownBy(() -> PathResolver.resolvePath(drive, null))
            .isInstanceOf(InvalidPathException.class);
            
        assertThatThrownBy(() -> PathResolver.resolvePath(drive, ""))
            .isInstanceOf(InvalidPathException.class);
    }
}
