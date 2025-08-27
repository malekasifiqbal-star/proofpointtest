package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.enums.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class FolderTest {
    private Folder folder;
    private Drive parentDrive;
    
    @BeforeEach
    void setUp() {
        folder = new Folder("Documents");
        parentDrive = new Drive("C");
    }
    
    @Test
    void shouldCreateFolderWithName() {
        assertThat(folder.getName()).isEqualTo("Documents");
        assertThat(folder.getType()).isEqualTo(EntityType.FOLDER);
    }
    
    @Test
    void shouldHaveCorrectPathWhenParentIsSet() {
        parentDrive.addChild(folder);
        assertThat(folder.getPath()).isEqualTo("C\\Documents");
    }
    
    @Test
    void shouldAddAndRetrieveChildren() {
        TextFile textFile = new TextFile("test.txt");
        folder.addChild(textFile);
        
        assertThat(folder.hasChild("test.txt")).isTrue();
        assertThat(folder.getChild("test.txt")).isEqualTo(textFile);
        assertThat(folder.getChildren()).hasSize(1);
    }
    
    @Test
    void shouldNotAllowDuplicateChildNames() {
        folder.addChild(new TextFile("test.txt"));
        
        assertThatThrownBy(() -> folder.addChild(new TextFile("test.txt")))
            .isInstanceOf(com.proofpoint.filesystem.exceptions.DuplicateNameException.class);
    }
    
    @Test
    void shouldAllowNestedFolders() {
        Folder subFolder = new Folder("SubFolder");
        folder.addChild(subFolder);
        
        parentDrive.addChild(folder);
        
        assertThat(subFolder.getPath()).isEqualTo("C\\Documents\\SubFolder");
    }
}
