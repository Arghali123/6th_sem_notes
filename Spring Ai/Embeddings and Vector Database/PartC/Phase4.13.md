## 4.13 — Spring AI Vector Store
### 1. What is a Vector Store?
A component responsible for storing, managing and searching documents using embedding vectors.

It generally stores:
1. Document content.
2. Embedding vector.
3. Metadata.

### 2. Why does Spring AI provide `VectorStore`?
To provide a common abstraction for interacting with different vector databases.

For example:
```
vectorStore.add(documents);

vectorStore.similaritySearch("Java backend");

vectorStore.delete(documentIds);
```

Your application can use common operations without writing database-specific SQL everywhere.

### 3. Understanding the VectorStore interface
Important operations:
|Method	|Purpose|
|-------|-------|
|add()	|Store documents|
|similaritySearch()|Search similar documents|
|delete()|Delete documents|
|getName()|Identify vector store implementation|

Spring Boot can automatically configure the implementation, which we inject through constructor injection.
```
@Service
public class KnowledgeService {

    private final VectorStore vectorStore;

    public KnowledgeService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }
}
```

### 4. Understanding `Document`
This is an important Spring AI concept.

A `Document` represents a piece of textual information that we want to store and retrieve.

It contains:
- ID: Unique document identifier.
- Text: Actual document content.
- Metadata: Additional information about the document.
- Embedding: Its numerical representation, managed during the vector storage workflow.
Example:
```
Document document = Document.builder()
        .id("java-101")
        .text("Java is an object-oriented programming language.")
        .build();
```

Here:
- `id()` identifies the document.
- `text()` defines its content.
- `build()` creates the Document object.

### 5. Understanding document metadata
Metadata means additional information associated with a document.

Example:
```
Document document = Document.builder()
        .id("java-101")
        .text("Java is an object-oriented programming language.")
        .metadata(Map.of(
                "category", "Programming",
                "skill", "Java",
                "level", "Beginner"
        ))
        .build();

```
Why is metadata useful?

Suppose your platform stores 10,000 learning documents.

A student searches for Java backend tutorials.

You can filter documents using metadata:
- Category = Programming
- Skill = Java
- Level = Beginner

This helps narrow down search results.

**Remember:** Metadata filtering and semantic similarity search can work together.

### 6. Understanding document IDs
Every document needs an identifier so that we can manage it.

Example:
```
.id("java-101")
```

Why are IDs important?
- Identifying individual documents.
- Deleting specific documents.
- Updating or replacing stored content.
- Managing duplicate documents.
Use stable, unique IDs when you want to manage documents reliably.

### 7. Understanding vector storage architecture
Let's understand the complete workflow.


#### Document storage workflow:
1. Create a `Document`.
2. Pass it to `VectorStore.add()`.
3. Spring AI uses the configured embedding model to generate its embedding.
4. The vector store stores the content, embedding and metadata in PostgreSQL.

#### Search workflow:
1. User submits a query.
2. Embedding model converts the query into a vector.
3. Vector store performs similarity search.
4. Relevant documents are returned.
Important distinction: The embedding model generates vectors; the vector store manages document storage and retrieval.

