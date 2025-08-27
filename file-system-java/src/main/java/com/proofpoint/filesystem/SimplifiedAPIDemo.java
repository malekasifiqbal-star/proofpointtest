package com.proofpoint.filesystem;

import com.proofpoint.filesystem.core.EntityManager;
import com.proofpoint.filesystem.core.FileSystem;
import com.proofpoint.filesystem.interfaces.IFile;

/**
 * Demo showcasing the simplified createFile API that automatically determines 
 * file type based on extension.
 */
public class SimplifiedAPIDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Simplified File Creation API Demo ===\n");
        
        FileSystem fs = new FileSystem();
        EntityManager em = new EntityManager();
        
        // Create drive
        System.out.println("1. Create drive C and contents");
        fs.createDrive("C");
        fs.createFolder("C", "C", "texts");
        fs.createFolder("C", "C", "backup");

        System.out.println("Printing C drive content:");
        em.printTree(fs.getDrive("C"),0);
        
        // Create different file types

       System.out.println("2. Create files:");

        // Zip files (.zip) - automatically get GZIP compression
        IFile backup = fs.createFile("C", "C\\backup", "backup.zip", "Large text content that will be compressed efficiently!");
        IFile textFile = fs.createFile("C", "C\\texts", "file.txt", "Hello World!");

        System.out.println("Printing created files and their types:");
        em.printTree(fs.getDrive("C"),0);

        // Demo Move and Delete Operations
       System.out.println("\n3. File System Operations Demo:");
        
        // Create a folder structure for move/delete demo
        fs.create(com.proofpoint.filesystem.enums.EntityType.FOLDER, "temp", "C");
        fs.create(com.proofpoint.filesystem.enums.EntityType.FOLDER, "archive", "C");
        
        // Create some files to move around
        fs.createFile("C", "C", "temp-file.txt", "This is a temporary file that will be moved.");
        fs.createFile("C", "C\\temp", "old-backup.zip", "Old backup data that will be archived.");
        fs.createFile("C", "C\\temp", "delete-me.txt", "This file will be deleted.");
        
        System.out.println("   Created folder structure:");
        System.out.println("   C\\temp\\old-backup.zip");
        System.out.println("   C\\temp\\delete-me.txt");
        System.out.println("   C\\temp-file.txt");
        em.printTree(fs.getDrive("C"),0);
        
        // Move operations
        System.out.println("\n   Moving files:");
        fs.move("C\\temp-file.txt", "C\\temp");
        System.out.println("   ✓ Moved temp-file.txt to temp folder");

        em.printTree(fs.getDrive("C"),0);
        

        // Delete operations
        System.out.println("\n   Deleting files:");
        fs.delete("C\\temp\\delete-me.txt");
        System.out.println("   ✓ Deleted delete-me.txt");
        
        fs.delete("C\\temp");  // Delete the entire temp folder (and its contents)
        System.out.println("   ✓ Deleted temp folder and all its contents");

        em.printTree(fs.getDrive("C"),0);

        
        // Demonstrate error handling
        System.out.println("\n4. Error handling demo:");
        try {
            fs.delete("C\\nonexistent-file.txt");
        } catch (Exception e) {
            System.out.println("   ✓ Properly caught error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        try {
            fs.move("C\\missing.txt", "C\\archive");
        } catch (Exception e) {
            System.out.println("   ✓ Properly caught error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        System.out.println("\n=== Demo completed successfully! ===");
    }
}
