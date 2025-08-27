package com.proofpoint.filesystem.entities;

import com.proofpoint.filesystem.entities.base.Container;
import com.proofpoint.filesystem.enums.EntityType;

public class Drive extends Container {
    
    public Drive(String name) {
        super(name);
    }
    
    @Override
    public EntityType getType() {
        return EntityType.DRIVE;
    }
    
    @Override
    public void setParent(com.proofpoint.filesystem.interfaces.IContainer parent) {
        if (parent != null) {
            throw new IllegalArgumentException("A drive cannot have a parent");
        }
        super.setParent(parent);
    }
}
