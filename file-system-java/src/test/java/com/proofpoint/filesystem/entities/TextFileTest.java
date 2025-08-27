package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.enums.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

class TextFileTest {
    private TextFile textFile;
    
    @BeforeEach
    void setUp() {
        textFile = new TextFile("test.txt");
    }
    
    @Test
    void shouldCreateTextFileWithName() {
        assertThat(textFile.getName()).isEqualTo("test.txt");
        assertThat(textFile.getType()).isEqualTo(EntityType.TEXT_FILE);
    }
    
    @Test
    void shouldHaveEmptyContentByDefault() {
        assertThat(textFile.getContent()).isEmpty();
    }
    
    @Test
    void shouldCreateTextFileWithContent() {
        TextFile fileWithContent = new TextFile("readme.txt", "Hello World");
        assertThat(fileWithContent.getContent()).isEqualTo("Hello World");
    }
    
    @Test
    void shouldSetAndGetContent() {
        textFile.setContent("New content");
        assertThat(textFile.getContent()).isEqualTo("New content");
    }
    
    @Test
    void shouldHandleNullContent() {
        textFile.setContent(null);
        assertThat(textFile.getContent()).isEmpty();
        
        TextFile nullContentFile = new TextFile("null.txt", null);
        assertThat(nullContentFile.getContent()).isEmpty();
    }
    
    @Test
    void shouldHaveCorrectPathWhenParentIsSet() {
        Drive drive = new Drive("C");
        Folder folder = new Folder("Documents");
        
        drive.addChild(folder);
        folder.addChild(textFile);
        
        assertThat(textFile.getPath()).isEqualTo("C\\Documents\\test.txt");
    }
}
