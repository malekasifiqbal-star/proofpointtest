package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.enums.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPInputStream;

class ZipFileTest {
    private ZipFile zipFile;
    
    @BeforeEach
    void setUp() {
        zipFile = new ZipFile("archive.zip");
    }
    
    @Test
    void shouldCreateZipFileWithName() {
        assertThat(zipFile.getName()).isEqualTo("archive.zip");
        assertThat(zipFile.getType()).isEqualTo(EntityType.ZIP_FILE);
    }
    
    @Test
    void shouldActAsBothFileAndContainer() {
        // It's a file
        assertThat(zipFile).isInstanceOf(com.proofpoint.filesystem.interfaces.IFile.class);
        
        // It's also a container
        assertThat(zipFile).isInstanceOf(com.proofpoint.filesystem.interfaces.IContainer.class);
    }
    
    @Test
    void shouldStoreContentFromString() throws IOException {
        String content = "This is the content that will be compressed using GZIP";
        
        zipFile.setContentFromString(content);
        
        byte[] compressedContent = zipFile.getZipContent();
        assertThat(compressedContent).isNotEmpty();
        
        // Verify we can decompress it back to original content
        String decompressed = decompressGzipContent(compressedContent);
        assertThat(decompressed).isEqualTo(content);
    }
    
    @Test
    void shouldHandleEmptyContent() throws IOException {
        zipFile.setContentFromString("");
        
        byte[] compressedContent = zipFile.getZipContent();
        assertThat(compressedContent).isEmpty();
    }
    
    @Test
    void shouldHandleNullContent() throws IOException {
        zipFile.setContentFromString(null);
        
        byte[] compressedContent = zipFile.getZipContent();
        assertThat(compressedContent).isEmpty();
    }
    
    @Test
    void shouldCompressLargeContent() throws IOException {
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeContent.append("This is line ").append(i).append(" with repeated content for compression testing.\n");
        }
        String originalContent = largeContent.toString();
        
        zipFile.setContentFromString(originalContent);
        
        byte[] compressedContent = zipFile.getZipContent();
        assertThat(compressedContent).isNotEmpty();
        assertThat(compressedContent.length).isLessThan(originalContent.length()); // Should be compressed
        
        // Verify decompression works
        String decompressed = decompressGzipContent(compressedContent);
        assertThat(decompressed).isEqualTo(originalContent);
    }
    
    @Test
    void shouldCompressUnicodeContent() throws IOException {
        String unicodeContent = "Hello 世界! 🌍 Здравствуй мир! مرحبا بالعالم!";
        
        zipFile.setContentFromString(unicodeContent);
        
        byte[] compressedContent = zipFile.getZipContent();
        assertThat(compressedContent).isNotEmpty();
        
        String decompressed = decompressGzipContent(compressedContent);
        assertThat(decompressed).isEqualTo(unicodeContent);
    }
    
    @Test
    void shouldGenerateValidGzipContent() throws IOException {
        String content = "Test content for GZIP compression";
        
        zipFile.setContentFromString(content);
        
        byte[] gzipContent = zipFile.getZipContent();
        
        assertThat(gzipContent).isNotEmpty();
        // Verify it's a valid GZIP by checking the GZIP magic number
        assertThat(gzipContent[0]).isEqualTo((byte) 0x1F);
        assertThat(gzipContent[1]).isEqualTo((byte) 0x8B);
    }
    
    @Test
    void shouldHandleSpecialCharacters() throws IOException {
        String content = "Special chars: \n\t\r\"'\\;:{}[]()!@#$%^&*";
        
        zipFile.setContentFromString(content);
        
        byte[] compressedContent = zipFile.getZipContent();
        String decompressed = decompressGzipContent(compressedContent);
        assertThat(decompressed).isEqualTo(content);
    }
    
    @Test
    void shouldHaveCorrectPathWhenParentIsSet() {
        Drive drive = new Drive("C");
        Folder folder = new Folder("Documents");
        
        drive.addChild(folder);
        folder.addChild(zipFile);
        
        assertThat(zipFile.getPath()).isEqualTo("C\\Documents\\archive.zip");
    }
    
    @Test
    void shouldReturnClonedZipContent() throws IOException {
        String content = "Original content";
        zipFile.setContentFromString(content);
        
        byte[] content1 = zipFile.getZipContent();
        byte[] content2 = zipFile.getZipContent();
        
        // Should be equal but not the same reference
        assertThat(content1).isEqualTo(content2);
        assertThat(content1).isNotSameAs(content2);
        
        // Modifying one shouldn't affect the other
        content1[0] = (byte) 0xFF;
        assertThat(content1).isNotEqualTo(content2);
    }
    
    /**
     * Helper method to decompress GZIP content for testing
     */
    private String decompressGzipContent(byte[] gzipData) throws IOException {
        if (gzipData.length == 0) {
            return "";
        }
        
        try (ByteArrayInputStream bais = new ByteArrayInputStream(gzipData);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = gis.read(buffer)) > 0) {
                baos.write(buffer, 0, length);
            }
            
            return baos.toString("UTF-8");
        }
    }
}
