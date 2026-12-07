# **4.18 — Metadata Filtering**

## **4.18.1 What is Metadata?**

Before understanding metadata filtering, let's revise something.

In Spring AI, we store documents inside a vector database using the `Document` class.

Remember this example?

```
Document document = new Document(
    "Spring Boot is a Java framework for building backend applications.",
    Map.of(
        "category", "backend",
        "skill", "Spring Boot",
        "level", "beginner"
    )
);

vectorStore.add(List.of(document));
```

Here, we have two important things:

**1. Document content**

```
Spring Boot is a Java framework for building backend applications.
```

This is the actual textual information that gets converted into an embedding.

**2. Metadata**

```
{
    "category": "backend",
    "skill": "Spring Boot",
    "level": "beginner"
}
```

Metadata is additional information attached to a document that describes or classifies it.

In simple words:

**Metadata = Additional information about a document.**

Notice that metadata is not the same as an embedding. Metadata describes the document, while an embedding represents its semantic meaning numerically.

## **4.18.2 Why is Metadata Important?**

Imagine our AI Skill and Career Management Platform.

Suppose our vector database contains 10,000 documents.

**Example document collection**

| **Document**               | **Metadata**               |
| -------------------------- | -------------------------- |
| Java backend development   | backend<br>Java            |
| React frontend development | frontend<br>React          |
| Python machine learning    | AI/ML<br>Python            |
| Spring Security            | backend<br>Spring Security |

Now imagine a student asks:

"Find backend development learning resources."

Without metadata filtering, the vector database might retrieve semantically similar documents from different categories.

But what if we only want documents belonging to the `backend` category?

That's where metadata becomes useful.

Metadata allows us to:

- Organize documents.
- Filter documents by category.
- Retrieve documents belonging to a particular user.
- Filter documents by skill or difficulty level.
- Filter documents using dates.
- Combine filtering with semantic similarity search.

**Real-world use:** In a multi-user AI application, metadata can help retrieve only the documents belonging to the authenticated user.

## **4.18.3 What is Metadata Filtering?**

Metadata filtering means restricting document retrieval using metadata conditions.

For example:

```
category = backend
```

This means:

Only retrieve documents whose category is `backend`.

Let's understand this visually.

**Without metadata filtering**

# **10,000**

Documents in vector database

Semantic similarity search

Search results may include backend, frontend and AI/ML documents.

**With metadata filtering**

# **10,000**

Documents in vector database

category == backend

Semantic similarity search

Only matching backend documents are eligible for retrieval.

An important distinction:

- Metadata filtering determines **which documents are eligible**.
- Vector similarity search determines **which eligible documents are most relevant**.

We can combine both operations.

## **4.18.4 Filtering Documents by Category, User, Skill, or Date**

Let's look at some practical metadata examples.

| Metadata field | Example value |
| -------------- | ------------- |
| category       | backend       |
| userId         | user-101      |
| skill          | Spring Boot   |
| level          | beginner      |
| createdAt      | 2026-12-01    |

Suppose we store a document like this:

```
Document document = new Document(
    "Spring Boot REST API development tutorial.",
    Map.of(
        "category", "backend",
        "userId", "user-101",
        "skill", "Spring Boot",
        "level", "beginner",
        "createdAt", "2026-12-01"
    )
);

vectorStore.add(List.of(document));
```

Now we can filter using different conditions.

**Example 1: Filter by category**

```
category == 'backend'
```

**Example 2: Filter by user**

```
userId == 'user-101'
```

**Example 3: Filter by skill**

```
skill == 'Spring Boot'
```

**Example 4: Combine multiple conditions**

```
category == 'backend' && level == 'beginner'
```

Here:

- `&&` means AND.
- Both conditions must be satisfied.

You can also use:

```
category == 'backend' || category == 'AI/ML'
```

Here, `||` means OR. Either condition can be satisfied.

## **4.18.5 Combining Metadata Filtering with Vector Similarity Search**

This is the most important part of today's lesson.

Let's implement it using Spring AI.

We already know how to perform semantic similarity searches using `SearchRequest`.

For example:

```
SearchRequest request = SearchRequest.builder()
        .query("Java backend development")
        .topK(3)
        .similarityThreshold(0.7)
        .build();

List<Document> results =
        vectorStore.similaritySearch(request);
```

This searches for the three most relevant documents.

But now suppose we want only beginner-level backend documents.

We can add a metadata filter!

### **Updated code**

```
SearchRequest request = SearchRequest.builder()
        .query("Java backend development")
        .topK(3)
        .similarityThreshold(0.7)
        .filterExpression(
            "category == 'backend' && level == 'beginner'"
        )
        .build();

List<Document> results =
        vectorStore.similaritySearch(request);
```

Let's understand the new method.

```
.filterExpression(
    "category == 'backend' && level == 'beginner'"
)
```

This tells Spring AI to apply metadata filtering during the similarity search.

The database will retrieve documents that:

1. Belong to the `backend` category.
2. Have a `beginner` level.
3. Are semantically similar to `Java backend development`.

**How the combined search works**

**User query**

"Java backend development"

**Metadata filtering**

category = backend

level = beginner

**Vector similarity search**

Compare the query embedding with eligible document embeddings.

Final results

The top 3 relevant beginner-level backend documents.

### **How does this work with PostgreSQL and pgvector?**

Since our project uses PostgreSQL and pgvector, let's understand the underlying idea.

Conceptually, the database performs something similar to:

```
SELECT *
FROM vector_store
WHERE metadata ->> 'category' = 'backend'
  AND metadata ->> 'level' = 'beginner'
ORDER BY embedding <=> :query_embedding
LIMIT 3;
```

Here:

- `metadata ->> 'category'` extracts the category from JSONB metadata.
- `WHERE` applies metadata conditions.
- `<=>` calculates cosine distance.
- `ORDER BY` sorts by nearest distance.
- `LIMIT 3` returns at most three results.

This is a conceptual SQL representation of the combined operation, not necessarily the exact SQL generated by Spring AI.

## **4.18.6 Important Production Consideration: User Access Control**

Consider our Career Management Platform.

Suppose two students use the application:

- Student A has ID `user-101`.
- Student B has ID `user-102`.

Student A should not be able to retrieve Student B's private learning documents.

We could filter using:

```
.filterExpression("userId == 'user-101'")
```

However, there is an important security rule:

**Never trust a user-provided userId for authorization.**

Instead, obtain the authenticated user's identity from Spring Security or your backend authentication system and construct the metadata filter on the server.

Metadata filtering helps enforce data isolation, but it does not replace proper authorization.
