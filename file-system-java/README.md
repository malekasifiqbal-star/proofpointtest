# In-Memory File System

A Java implementation of an in-memory file system that supports drives, folders, text files, and zip files with GZIP compression.

## Overview

This file system consists of 4 types of entities:
- **Drives**: Root containers that cannot be contained in any other entity
- **Folders**: Containers that can hold other folders and files
- **Text Files**: Files with string content that cannot contain other entities
- **Zip Files**: Files that store string content using GZIP compression

## Features

- Hierarchical file system structure with proper parent-child relationships
- Path-based entity resolution (using `\` as separator)
- Name validation and duplicate prevention
- **GZIP compression for Zip Files**: Efficient text compression with industry-standard GZIP algorithm
- Comprehensive error handling with custom exceptions
- **Four core file-system operations**: Create, Delete, Move, WriteToFile
- **Advanced validation**: Circular reference prevention, type checking, rule enforcement
- **Comprehensive testing**: 60+ tests covering all functionality

## Entity Relationships

- A folder or drive may contain zero to many other folders or files
- A text file does not contain any other entity
- A zip file stores compressed string content as binary data
- A drive is not contained in any entity (root level)
- Any non-drive entity must be contained in another entity

## Class Structure

![alt text](image.png)



## Usage 

```java
// Create file system
FileSystem fs = new FileSystem();

// Create drives
fs.create(EntityType.DRIVE, "C", null);

// Create folders
fs.create(EntityType.FOLDER, "Documents", "C");

// Create text files - new simplified API!
fs.createFile("C", "C\\Documents", "readme.txt", "This is a readme file");

// Create zip file with GZIP compressed content - type auto-detected from .zip extension!
String largeContent = "This is important document content that will be compressed using GZIP.\n" +
                     "Multiple lines of text are stored efficiently.\n" +
                     "Unicode characters like 🗜️ and émojis are supported!";
fs.createFile("C", "C\\Documents", "backup.zip", largeContent);

// Access zip file and view compression
ZipFile zipFile = (ZipFile) fs.findByPath("C\\Documents\\backup.zip");
byte[] compressedData = zipFile.getZipContent();
System.out.println("Original size: " + largeContent.length() + " chars");
System.out.println("Compressed size: " + compressedData.length + " bytes");
System.out.println("Compression ratio: " + (100.0 * compressedData.length / largeContent.length()) + "%");


```


### File System Operations

The system supports four core operations as per file-system requirements:

### 1. Create Operation
```java
IEntity entity = fs.create(EntityType.FOLDER, "NewFolder", "C\\Documents");
```
- **Arguments**: Type, Name, Path of parent
- **Exceptions**: Path not found, Path already exists, Illegal File System Operation

### 2. Delete Operation  
```java
fs.delete("C\\Documents\\OldFolder");
```
- **Arguments**: Path
- **Exceptions**: Path not found

### 3. Move Operation
```java
fs.move("C\\Documents\\file.txt", "C\\Documents\\Work");
```
- **Arguments**: Source Path, Destination Path
- **Exceptions**: Path not found, Path already exists, Illegal File System Operation

### 4. WriteToFile Operation
```java
// For text files
fs.writeToFile("C\\Documents\\notes.txt", "New content for the file");

// For zip files with GZIP compression
fs.writeToFile("C\\Documents\\archive.zip", "Large text content that will be compressed efficiently using GZIP algorithm");
```
- **Arguments**: Path, Content
- **Exceptions**: Path not found, Not a text file or zip file



