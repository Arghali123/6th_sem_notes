# 4.15 — Store Documents in a Vector Database

## 1. How document storage works
Suppose we want to store this document:

"Spring Boot simplifies Java backend application development."

The workflow:
#### 1. Create Document
Text + ID + Metadata

#### 2. vectorStore.add()

#### 3. Gemini Embedding Model
Converts text into a numerical vector

#### 4. PostgreSQL + pgvector
Stores content, metadata and embedding

## 2. Understanding Spring AI Document
Spring AI provides the Document class to represent information that we want to store.

Example:
```
Document document = Document.builder()
        .id("spring-boot-101")
        .text("Spring Boot simplifies Java backend development.")
        .build();

```
We can also attach metadata:
```
Document document = Document.builder()
        .id("spring-boot-101")
        .text("Spring Boot simplifies Java backend development.")
        .metadata(Map.of(
                "category", "Programming",
                "skill", "Spring Boot",
                "level", "Beginner"
        ))
        .build();
```

Remember:
- `id()` → Unique document identifier.
- `text()` → Actual document content.
- `metadata()` → Additional document information.
- `build()` → Creates the document.

## 3. Creating documents programmatically
We can create documents directly inside Java code without reading external files.

For example, let's create a Java learning document:
```
Document javaDocument = Document.builder()
        .id("java-101")
        .text("Java is an object-oriented programming language.")
        .metadata(Map.of(
                "category", "Programming",
                "skill", "Java",
                "level", "Beginner"
        ))
        .build();
```

This creates a Java object. It does not yet save anything to PostgreSQL.

## 4. Using `VectorStore.add()`
Now we store the document:
```
vectorStore.add(List.of(javaDocument));
```

Notice that `add()` accepts a list of documents, even when storing just one document.

Spring AI handles embedding generation and storage through the configured vector store. 

## 5. Storing multiple documents
We can store multiple documents in a single operation.
```
List<Document> documents = List.of(

    Document.builder()
        .id("java-101")
        .text("Java is an object-oriented programming language.")
        .metadata(Map.of(
            "skill", "Java",
            "category", "Programming"
        ))
        .build(),

    Document.builder()
        .id("spring-101")
        .text("Spring Boot simplifies Java backend development.")
        .metadata(Map.of(
            "skill", "Spring Boot",
            "category", "Framework"
        ))
        .build(),

    Document.builder()
        .id("react-101")
        .text("React is a JavaScript library for building user interfaces.")
        .metadata(Map.of(
            "skill", "React",
            "category", "Frontend"
        ))
        .build()
);

// Store all three documents
vectorStore.add(documents);
```

One call stores all three documents.

## 6. Complete practical implementation
Let's combine everything into a Spring Boot service.

**KnowledgeDocumentService.java**
```
package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class KnowledgeDocumentService {

    private final VectorStore vectorStore;

    public KnowledgeDocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void storeDocuments() {

        List<Document> documents = List.of(

            Document.builder()
                .id("java-101")
                .text("Java is an object-oriented programming language.")
                .metadata(Map.of(
                    "skill", "Java",
                    "category", "Programming",
                    "level", "Beginner"
                ))
                .build(),

            Document.builder()
                .id("spring-101")
                .text("Spring Boot simplifies Java backend development.")
                .metadata(Map.of(
                    "skill", "Spring Boot",
                    "category", "Framework",
                    "level", "Intermediate"
                ))
                .build(),

            Document.builder()
                .id("react-101")
                .text("React is used to build frontend applications.")
                .metadata(Map.of(
                    "skill", "React",
                    "category", "Frontend",
                    "level", "Beginner"
                ))
                .build()
        );

        vectorStore.add(documents);

        System.out.println("Documents stored successfully!");
    }
}
```

### Understanding the implementation
|Code	|Responsibility|
|-------|--------------|
|@Service|	Registers the service with Spring|
|VectorStore|Provides vector database operations|
|Constructon|Injects the configured vector store|
|Document.builder()|Creates a document|
|metadata()|Adds document metadata|
|List.of()|Groups multiple documents|
|vectorStore.add()|Stores the documents|

You can call `storeDocuments()` from a controller, a scheduled indexing job, or a CommandLineRunner during testing.

## 7. What happens behind the scenes?
This is the most important concept in 4.15.

When you execute:
```
vectorStore.add(documents);
```

### Spring AI performs the following operations:
#### 1. Receive documents
   Spring AI receives the list of Document objects.

#### 2. Generate embeddings
   The configured Gemini `EmbeddingModel` converts each document's text into a numerical vector.

#### 3. Prepare vector records
   Document content, metadata, IDs and generated embeddings are prepared for storage.

#### 4. Store in PostgreSQL
   The pgvector implementation saves the records in the vector_store table.

Storage complete

#### Important things to remember:
- You don't need to manually generate embeddings before calling `add()`.
- You don't need to write SQL INSERT statements.
- Spring AI handles the embedding and storage workflow.
- If embedding generation or database storage fails, the operation can fail.
- Duplicate IDs may cause errors depending on the vector store's behavior. Don't assume `add()` automatically updates an existing document.

## 8. Verify stored documents in PostgreSQL
After successfully executing your Java method, open PostgreSQL and run:
```
SELECT id, content, metadata
FROM vector_store;
```

You should see three documents:
|ID    |Content|
|------|-------|
|java-101|Java is an object-oriented programming language.|
|spring-101|Spring Boot simplifies Java backend development.|
|react-101|React is used to build frontend applications.|

To verify the embedding dimensions:
```
SELECT id, vector_dims(embedding)
FROM vector_store;
```

You should see the embedding dimension for each document.
