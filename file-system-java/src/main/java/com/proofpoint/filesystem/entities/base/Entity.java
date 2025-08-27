package com.proofpoint.filesystem.entities.base;

import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.interfaces.IContainer;
import com.proofpoint.filesystem.enums.EntityType;

public abstract class Entity implements IEntity {
    protected String name;
    protected IContainer parent;
    
    public Entity(String name) {
        this.name = name;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public IContainer getParent() {
        return parent;
    }
    
    @Override
    public void setParent(IContainer parent) {
        this.parent = parent;
    }
    
    @Override
    public String getPath() {
        if (parent == null) {
            return name; // Root drive
        }
        return parent.getPath() + "\\" + name;
    }
    
    @Override
    public abstract EntityType getType();
}
