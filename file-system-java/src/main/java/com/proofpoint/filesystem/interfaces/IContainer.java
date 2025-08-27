package com.proofpoint.filesystem.interfaces;

import java.util.List;

public interface IContainer extends IEntity {
    void addChild(IEntity child);
    void removeChild(String name);
    IEntity getChild(String name);
    List<IEntity> getChildren();
    boolean hasChild(String name);
}
