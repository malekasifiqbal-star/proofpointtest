package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.entities.base.Entity;
import com.proofpoint.filesystem.interfaces.IFile;
import com.proofpoint.filesystem.enums.EntityType;

public class TextFile extends Entity implements IFile {
    private String content;
    
    public TextFile(String name) {
        super(name);
        this.content = "";
    }
    
    public TextFile(String name, String content) {
        super(name);
        this.content = content != null ? content : "";
    }
    
    @Override
    public EntityType getType() {
        return EntityType.TEXT_FILE;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content != null ? content : "";
    }
}
