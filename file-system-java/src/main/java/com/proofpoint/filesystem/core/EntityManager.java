package com.proofpoint.filesystem.core;

import java.util.ArrayList;
import java.util.List;
import com.proofpoint.filesystem.enums.EntityType;
import com.proofpoint.filesystem.interfaces.IContainer;
import com.proofpoint.filesystem.interfaces.IEntity;

public class EntityManager {
    
    public static List<IEntity> getAllEntities(IContainer container) {
        List<IEntity> allEntities = new ArrayList<>();
        collectEntitiesRecursive(container, allEntities);
        return allEntities;
    }
    
    private static void collectEntitiesRecursive(IContainer container, List<IEntity> entities) {
        entities.add(container);
        for (IEntity child : container.getChildren()) {
            if (child instanceof IContainer) {
                collectEntitiesRecursive((IContainer) child, entities);
            } else {
                entities.add(child);
            }
        }
    }
    
    public static List<IEntity> findByType(IContainer container, EntityType type) {
        List<IEntity> result = new ArrayList<>();
        List<IEntity> allEntities = getAllEntities(container);
        
        for (IEntity entity : allEntities) {
            if (entity.getType() == type) {
                result.add(entity);
            }
        }
        
        return result;
    }
    
    public static List<IEntity> findByName(IContainer container, String name) {
        List<IEntity> result = new ArrayList<>();
        List<IEntity> allEntities = getAllEntities(container);
        
        for (IEntity entity : allEntities) {
            if (entity.getName().equals(name)) {
                result.add(entity);
            }
        }
        
        return result;
    }
    
    public static void printTree(IContainer container, int depth) {
        String indent = "  ".repeat(depth);
        System.out.println(indent + container.getName() + " (" + container.getType() + ")");
        
        for (IEntity child : container.getChildren()) {
            if (child instanceof IContainer) {
                printTree((IContainer) child, depth + 1);
            } else {
                String childIndent = "  ".repeat(depth + 1);
                System.out.println(childIndent + child.getName() + " (" + child.getType() + ")");
            }
        }
    }
}
