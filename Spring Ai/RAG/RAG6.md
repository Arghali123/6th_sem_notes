# **5.6 — Metadata in RAG**

Today we're learning something that looks small in code but makes a huge difference in real-world RAG applications: **metadata**.

By the end of this lesson, you'll understand how to attach metadata to documents and chunks, why it's useful, and how it helps retrieve the correct information from a vector database.

## **1. What is metadata?**

Let's start with a simple example.

Imagine your AI Skill and Career Management Platform has three PDF documents:

1. `spring-boot-notes.pdf`
2. `java-programming.pdf`
3. `python-basics.pdf`

Each document contains actual text, but we may also want to store additional information about it:

| Document content                             | Metadata                        |
| -------------------------------------------- | ------------------------------- |
| Spring Boot is a Java framework...           | source: `spring-boot-notes.pdf` |
| Java supports object-oriented programming... | source: `java-programming.pdf`  |
| Python is a programming language...          | source: `python-basics.pdf`     |

**Metadata is additional information that describes a document.**

Think of it this way:

- **Content:** What does the document say?
- **Metadata:** What do we know about the document?

**A Spring AI Document**

Document content

Spring Boot simplifies Java application development and provides auto-configuration.

Document metadata

- source: `spring-boot-notes.pdf`
- category: `backend`
- topic: `spring-boot`
- level: `beginner`

In Spring AI, a `Document` contains content, metadata, and an identifier.

## **2. Why do we need metadata in RAG?**

Suppose your vector database contains 10,000 document chunks.

A student asks:

> "Explain dependency injection using beginner-level Spring Boot notes."

Semantic similarity search may find relevant chunks, but what if the database also contains:

- Advanced Spring Boot documentation
- Java dependency injection notes
- Beginner Spring Boot notes
- Private notes belonging to another student

We need more than semantic similarity. We also need ways to narrow down which documents are eligible for retrieval.

Metadata helps us do that.

### **Four important use cases**

**A. Identify the document source**

When a chunk is retrieved, we can identify which PDF or website it came from.

```
source = spring-boot-notes.pdf
```

**B. Categorize documents**

We can categorize documents by subject.

```
category = backend
topic = spring-boot
```

**C. Filter by difficulty level**

Suppose a beginner asks a question. We can restrict retrieval to beginner-level learning material.

```
level = beginner
```

**D. Control data access**

Suppose Student A and Student B upload private documents.

We can attach an ownership identifier to each document:

```
userId = student-101
```

Then retrieval can be restricted to the authenticated student's documents.

**Important:** Metadata filtering is useful for access control, but it must be enforced using trusted server-side identity and authorization checks. Metadata alone is not a replacement for security.

## **3. Adding metadata to a Spring AI Document**

Remember our previous lessons? We created documents using:

```
Document document = new Document(content);
```

We can also provide metadata using a `Map<String, Object>`.

### **Example**

```
import org.springframework.ai.document.Document;

import java.util.Map;

public class MetadataDemo {

    public static void main(String[] args) {

        String content = """
                Spring Boot is a Java framework.
                It simplifies application development.
                """;

        Document document = new Document(
                content,
                Map.of(
                        "source", "spring-boot-notes.pdf",
                        "category", "backend",
                        "topic", "spring-boot",
                        "level", "beginner"
                )
        );

        System.out.println("Content:");
        System.out.println(document.getContent());

        System.out.println("\nMetadata:");
        System.out.println(document.getMetadata());
    }
}
```

### **Understand the code**

**1. The content**

```
String content = """
    Spring Boot is a Java framework.
    It simplifies application development.
    """;
```

This is the actual text extracted from the document.

**2. The metadata map**

```
Map.of(
    "source", "spring-boot-notes.pdf",
    "category", "backend",
    "topic", "spring-boot",
    "level", "beginner"
)
```

We attach four pieces of additional information.

Notice that the metadata map uses `String` keys and `Object` values. This lets us store values such as strings, numbers, and booleans.

For example:

```
Map.of(
    "source", "spring-boot-notes.pdf",
    "pageNumber", 12,
    "isPublic", true
)
```

**3. Reading metadata**

```
document.getMetadata()
```

This returns the metadata map associated with the document.

You can also retrieve one particular value:

```
String category =
        (String) document.getMetadata().get("category");

System.out.println(category);
```

Output:

```
backend
```

The cast is needed because `get()` returns an `Object`.

## **4. What happens to metadata when we split a document?**

This connects directly to Lesson 5.5!

Suppose we have one original document:

**Original Document**

Spring Boot notes containing 1,000 tokens...

**Metadata**

```
source   = spring-boot-notes.pdf
category = backend
level    = beginner
```

TokenTextSplitter

**Chunk 1**

Part of original content

Metadata preserved

**Chunk 2**

Part of original content

Metadata preserved

**Chunk 3**

Part of original content

Metadata preserved

**Chunk 4**

Part of original content

Metadata preserved

Spring AI's `TokenTextSplitter` carries the original document metadata into the generated chunks.

So each resulting chunk can retain:

```
source   = spring-boot-notes.pdf
category = backend
level    = beginner
```

**Why is this useful?**

Imagine the vector database returns Chunk 3 because it matches a student's question.

We can still identify its original PDF, category, and difficulty level.

This is especially useful when you eventually build features such as:

- Showing the source document for an AI answer.
- Filtering results by subject.
- Filtering results by difficulty level.
- Restricting results to a particular student's documents.

## **5. How metadata helps with vector search**

Now let's connect metadata to the vector database concepts we learned in Phase 4.

Suppose your PostgreSQL + pgvector database stores these chunks:

| Chunk   | Topic       | Level    | Source     |
| ------- | ----------- | -------- | ---------- |
| Chunk 1 | Spring Boot | beginner | spring.pdf |
| Chunk 2 | Spring Boot | advanced | spring.pdf |
| Chunk 3 | Java        | beginner | java.pdf   |
| Chunk 4 | Python      | beginner | python.pdf |

A student asks:

> "Explain Spring Boot in simple terms."

A normal semantic search might retrieve Chunk 1 and Chunk 2.

But suppose we want beginner-level material only.

We can use a metadata filter such as:

```
.filterExpression(
    "topic == 'spring-boot' && level == 'beginner'"
)
```

This tells the vector store to consider documents matching both metadata conditions.

**Metadata filtering example**

**All stored chunks**

4 chunks

Chunk 1 — Spring Boot, beginner

Chunk 2 — Spring Boot, advanced

Chunk 3 — Java, beginner

Chunk 4 — Python, beginner

**Filter:** `topic == 'spring-boot' && level == 'beginner'`

Matching result

**Chunk 1 — Spring Boot, beginner**

In Spring AI, we can pass a filter expression to a `SearchRequest`:

```
SearchRequest request = SearchRequest.builder()
        .query("Explain Spring Boot")
        .topK(3)
        .filterExpression(
            "topic == 'spring-boot' && level == 'beginner'"
        )
        .build();

List<Document> results =
        vectorStore.similaritySearch(request);
```

Here:

- `query()` supplies the semantic search query.
- `topK(3)` asks for up to three matching documents.
- `filterExpression()` restricts eligible documents using metadata.
- `similaritySearch()` performs the search.

We'll study metadata filtering in greater depth in **Lesson 5.12**. For now, understand the relationship: semantic search finds relevant meaning, while metadata filtering narrows down which documents can be returned.

## **6. Important security example for your platform**

Let's consider a real situation.

Your platform has two students:

| Student   | Private document    |
| --------- | ------------------- |
| Student A | career-report-A.pdf |
| Student B | career-report-B.pdf |

When documents are ingested, the backend attaches the authenticated student's ID:

```
String authenticatedUserId =
        securityContextService.getCurrentUserId();

Document document = new Document(
        content,
        Map.of(
                "source", "career-report.pdf",
                "userId", authenticatedUserId
        )
);
```

This is illustrative code: `securityContextService` represents a service you would implement to obtain the authenticated identity.

When Student A searches, the backend builds the filter using the authenticated identity:

```
String authenticatedUserId =
        securityContextService.getCurrentUserId();

SearchRequest request = SearchRequest.builder()
        .query("Show my career recommendations")
        .topK(5)
        .filterExpression(
                "userId == '" + authenticatedUserId + "'"
        )
        .build();
```

**Never trust a&#x20;**`userId`**&#x20;supplied directly by the frontend for authorization.** A malicious user could change it and attempt to access someone else's records.

Also, in production, use a safe filter-expression construction approach rather than directly concatenating untrusted values into an expression.

This is an important design principle for your AI Skill and Career Management Platform.

## **7. Lesson 5.6 — Key takeaways**

Let's revise what we learned:

| Concept               | Remember                                                        |
| --------------------- | --------------------------------------------------------------- |
| Metadata              | Additional information describing a document                    |
| `Map<String, Object>` | Used to attach metadata                                         |
| `getMetadata()`       | Retrieves document metadata                                     |
| Chunk metadata        | Original metadata is preserved in generated chunks              |
| Metadata filtering    | Narrows retrieval using document properties                     |
| `userId` metadata     | Can help isolate user-owned documents when enforced server-side |

The main idea:

**Content tells the AI what a document says. Metadata tells the application what that document represents and whether it should be considered for retrieval.**
