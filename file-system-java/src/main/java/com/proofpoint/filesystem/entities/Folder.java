package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.entities.base.Container;
import com.proofpoint.filesystem.enums.EntityType;

public class Folder extends Container {
    
    public Folder(String name) {
        super(name);
    }
    
    @Override
    public EntityType getType() {
        return EntityType.FOLDER;
    }
}
