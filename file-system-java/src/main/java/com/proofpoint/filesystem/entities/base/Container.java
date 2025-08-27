package com.proofpoint.filesystem.entities.base;

import com.proofpoint.filesystem.interfaces.IContainer;
import com.proofpoint.filesystem.interfaces.IEntity;
import com.proofpoint.filesystem.exceptions.DuplicateNameException;
import java.util.*;

public abstract class Container extends Entity implements IContainer {
    protected Map<String, IEntity> children;
    
    public Container(String name) {
        super(name);
        this.children = new HashMap<>();
    }
    
    @Override
    public void addChild(IEntity child) {
        if (hasChild(child.getName())) {
            throw new DuplicateNameException("Entity with name '" + child.getName() + "' already exists");
        }
        children.put(child.getName(), child);
        child.setParent(this);
    }
    
    @Override
    public void removeChild(String name) {
        IEntity child = children.remove(name);
        if (child != null) {
            child.setParent(null);
        }
    }
    
    @Override
    public IEntity getChild(String name) {
        return children.get(name);
    }
    
    @Override
    public List<IEntity> getChildren() {
        return new ArrayList<>(children.values());
    }
    
    @Override
    public boolean hasChild(String name) {
        return children.containsKey(name);
    }
}
