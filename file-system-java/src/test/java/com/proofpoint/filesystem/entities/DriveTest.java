package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.enums.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class DriveTest {
    private Drive drive;
    
    @BeforeEach
    void setUp() {
        drive = new Drive("C");
    }
    
    @Test
    void shouldCreateDriveWithName() {
        assertThat(drive.getName()).isEqualTo("C");
        assertThat(drive.getType()).isEqualTo(EntityType.DRIVE);
    }
    
    @Test
    void shouldHaveCorrectPath() {
        assertThat(drive.getPath()).isEqualTo("C");
    }
    
    @Test
    void shouldNotAllowParent() {
        assertThatThrownBy(() -> drive.setParent(new Folder("test")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("A drive cannot have a parent");
    }
    
    @Test
    void shouldAddAndRetrieveChildren() {
        Folder folder = new Folder("Documents");
        drive.addChild(folder);
        
        assertThat(drive.hasChild("Documents")).isTrue();
        assertThat(drive.getChild("Documents")).isEqualTo(folder);
        assertThat(drive.getChildren()).hasSize(1);
    }
    
    @Test
    void shouldNotAllowDuplicateChildNames() {
        drive.addChild(new Folder("Documents"));
        
        assertThatThrownBy(() -> drive.addChild(new Folder("Documents")))
            .isInstanceOf(com.proofpoint.filesystem.exceptions.DuplicateNameException.class);
    }
    
    @Test
    void shouldRemoveChildren() {
        Folder folder = new Folder("Documents");
        drive.addChild(folder);
        
        drive.removeChild("Documents");
        
        assertThat(drive.hasChild("Documents")).isFalse();
        assertThat(folder.getParent()).isNull();
    }
}
