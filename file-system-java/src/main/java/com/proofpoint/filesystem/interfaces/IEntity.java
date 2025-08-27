package com.proofpoint.filesystem.interfaces;

import com.proofpoint.filesystem.enums.EntityType;

public interface IEntity {
    EntityType getType();
    String getName();
    String getPath();
    IContainer getParent();
    void setParent(IContainer parent);
}
