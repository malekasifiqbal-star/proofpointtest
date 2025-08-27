package com.proofpoint.filesystem.entities;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import com.proofpoint.filesystem.entities.base.Container;
import com.proofpoint.filesystem.interfaces.IFile;
import com.proofpoint.filesystem.enums.EntityType;

public class ZipFile extends Container implements IFile {
    private byte[] zipContent;

    public ZipFile(String name) {
        super(name);
    }

    @Override
    public EntityType getType() {
        return EntityType.ZIP_FILE;
    }
    
    /**
     * Creates zip content from a string.
     */
    public void setContentFromString(String content) throws IOException {
        if (content == null || content.isEmpty()) {
            this.zipContent = new byte[0];
            return;
        }
        // write content to zip
        this.zipContent = gzipString(content);
    }

    private byte[] gzipString(String content) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(content.getBytes("UTF-8"));
        }
        return baos.toByteArray();
    }

    
    /**
     * Returns the zip content as byte array
     */
    public byte[] getZipContent() {
        return zipContent != null ? zipContent.clone() : new byte[0];
    }

}
