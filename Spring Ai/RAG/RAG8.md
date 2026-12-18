# **5.8 — Retrieval and Similarity Search**

## **1. What is retrieval in RAG?**

Imagine your AI Skill and Career Management Platform has ingested 100 PDF documents.

Those documents have been split into 10,000 chunks and stored in PostgreSQL + pgvector.

Now a student asks:

**"What is dependency injection in Spring Boot?"**

We don't want to send all 10,000 chunks to Gemini. That would be inefficient, expensive, and potentially exceed the model's context limit.

Instead, our application searches the vector database and retrieves only the most relevant chunks.

This process is called **retrieval**.

In simple terms:

**Retrieval is the process of finding and returning relevant documents or chunks from a knowledge base based on a user's question.**

## **2. What is similarity search?**

Remember our Phase 4 lessons about embeddings?

An embedding converts text into a numerical vector representing its semantic meaning.

For example, these two sentences use different words:

- "How does Spring manage objects?"
- "Explain dependency injection in Spring."

But they may have similar meanings.

A keyword search might not recognize their relationship as effectively as semantic search.

Similarity search compares the embedding of the user's question with the embeddings stored in the vector database to find semantically related content.

## **3. How does similarity search work?**

Let's understand this using a simple example.

Suppose our vector database contains these four chunks:

| Chunk | Stored content                                           |
| ----- | -------------------------------------------------------- |
| A     | Spring Boot uses Dependency Injection to manage objects. |
| B     | Java supports object-oriented programming.               |
| C     | Spring IoC container creates and manages beans.          |
| D     | Python is a popular programming language.                |

A student asks:

> "How does Spring manage objects?"

### **Step 1 — Convert the question into an embedding**

Our configured Gemini `EmbeddingModel` converts the question into a vector.

For illustration:

```
Question:
"How does Spring manage objects?"

Embedding:
[0.21, 0.45, -0.12, 0.78]
```

This is a simplified four-dimensional example, not an actual Gemini embedding.

### **Step 2 — Compare it with stored embeddings**

The vector database compares the question vector with the stored chunk vectors.

Conceptually, it might produce these similarity scores:

| Chunk | Similarity score |
| ----- | ---------------- |
| A     | 0.92             |
| B     | 0.31             |
| C     | 0.89             |
| D     | 0.12             |

Illustrative scores only — not actual search results.

### **Step 3 — Rank the results**

The most similar chunks are ranked first:

<img src="./RAG_Images/RAG8_Fig1.PNG" alt="RAG8 Fig1"/>

### **Step 4 — Retrieve the most relevant chunks**

If we request the top two results, our application retrieves:

- Chunk A
- Chunk C

These chunks contain useful information about Spring's object management.

They can now be passed to the LLM as context. We'll study that integration in later lessons.

**Important:** Similarity search does not generate the final answer. It only finds relevant documents.

## **4. Meet&#x20;**`SearchRequest`**&#x20;in Spring AI**

Now let's learn the most important Spring AI API for today's lesson.

Spring AI provides the `SearchRequest` class to configure similarity searches. It lets us control:

1. The search query.
2. The maximum number of results (`topK`).
3. The minimum similarity threshold.
4. Metadata filtering.


### **A.&#x20;**`query()`

```
.query("How does Spring manage objects?")
```

This is the question or search text we want to find relevant documents for.

### **B.&#x20;**`topK()`

```
.topK(3)
```

This means:

**Return at most the three most similar documents.**

Suppose the database has 10,000 chunks. We don't want all of them. We request only the top three.

Remember: `topK(3)` does not guarantee exactly three results. If fewer than three chunks satisfy the other search conditions, fewer may be returned.

### **C.&#x20;**`similarityThreshold()`

```
.similarityThreshold(0.75)
```

This means:

**Only accept results whose similarity score is at least 0.75.**

Spring AI's similarity threshold is between 0 and 1:

- `0.0` — accept all similarity scores (no threshold filtering).
- `0.5` — accept scores of 0.5 or higher.
- `0.75` — accept scores of 0.75 or higher.
- `1.0` — require a perfect similarity score.

Higher thresholds are stricter and may return fewer results.



### **D.&#x20;**`filterExpression()`

```
.filterExpression(
    "category == 'backend'"
)
```

This restricts eligible results to documents whose metadata category is `backend`.

We learned the basics of this in Lesson 5.6. We'll study it more deeply in Lesson 5.12.

### **Putting everything together**

```
SearchRequest request = SearchRequest.builder()
        .query("How does Spring manage objects?")
        .topK(3)
        .similarityThreshold(0.75)
        .filterExpression("category == 'backend'")
        .build();
```

This request means:

> Search for documents related to how Spring manages objects, consider only backend documents, and return at most three results with similarity scores of at least 0.75.

## **5. Practical implementation — Semantic Search with Spring AI**

Let's implement a retrieval service using your existing PostgreSQL + pgvector setup.

Our goal is simple:

- Accept a student's question.
- Search the vector database.
- Retrieve the top three relevant chunks.
- Display their content and metadata.

### **Step 1 — Create&#x20;**`DocumentRetrievalService.java`

```

package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentRetrievalService {

    private final VectorStore vectorStore;

    public DocumentRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> retrieveDocuments(String question) {

        // 1. Configure the similarity search
        SearchRequest searchRequest =
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.70)
                        .build();

        // 2. Search the vector database
        List<Document> results =
                vectorStore.similaritySearch(searchRequest);

        return results;
    }
}

```

### **Step 2 — Understand the code**

**1. Injecting&#x20;**`VectorStore`

```
private final VectorStore vectorStore;

public DocumentRetrievalService(VectorStore vectorStore) {
    this.vectorStore = vectorStore;
}
```

We inject Spring AI's `VectorStore` abstraction.

It allows us to perform similarity searches without writing database-specific SQL ourselves.

In your project, the configured implementation communicates with PostgreSQL + pgvector.

**2. Creating the search request**

```
SearchRequest searchRequest =
        SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.70)
                .build();
```

We configure our search to retrieve at most three documents with a minimum similarity score of 0.70.

**3. Performing the search**

```
List<Document> results =
        vectorStore.similaritySearch(searchRequest);
```

This is the most important line in today's practical example.

Behind the scenes, the normal text-query search flow is conceptually:

<div style="border:1px solid #e0e0e0; border-radius:16px; padding:14px; max-width:880px; margin:auto; font-family:system-ui, sans-serif; text-align:center; color:#111; background:#fff;">

  <div style=" padding:16px;">
    <div style="font-weight:700; font-size:17px; margin-top:10px;">Student's question</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <div style="padding:6px;">
    <div style="font-weight:700; font-size:17px;">Configured EmbeddingModel</div>
    <div style="font-size:13px; color:#555;">Converts the question into a vector</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <div style="padding:6px;">
    <div style="font-weight:700; font-size:17px;">PostgreSQL + pgvector</div>
    <div style="font-size:13px; color:#555;">Compares the query vector with stored vectors</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>


  <div style="background:#e6f3e8; border-radius:12px; padding:16px;">
    <div style="font-weight:700; font-size:17px;">Relevant Documents</div>
    <div style="font-size:13px; color:#555;">Returns up to three matching chunks</div>
  </div>

</div>

The configured vector store uses its embedding model to embed the text query before searching. You don't need to manually generate the query embedding in this normal usage.



### **Step 3 — Create a REST controller**

Let's expose our retrieval service through an API.

Create `DocumentRetrievalController.java`:

```

package com.example.demo.controller;

import com.example.demo.service.DocumentRetrievalService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentRetrievalController {

    private final DocumentRetrievalService retrievalService;

    public DocumentRetrievalController(
            DocumentRetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @GetMapping("/search")
    public List<String> search(@RequestParam String question) {

        List<Document> documents =
                retrievalService.retrieveDocuments(question);

        return documents.stream()
                .map(Document::getContent)
                .toList();
    }
}

```

### **Step 4 — Test using Postman or your browser**

Start your Spring Boot application and send this GET request:

```
GET http://localhost:8080/api/documents/search?question=How does Spring manage objects?
```

Your response might look like this:

```
[
  "Spring uses Dependency Injection to manage objects...",
  "The IoC container creates and manages Spring beans...",
  "ApplicationContext is responsible for managing beans..."
]
```

Example response only. Actual results depend on the documents you've ingested and their similarity scores.

Notice something important: this API returns the retrieved chunks, not a Gemini-generated answer.

That is intentional. We're building and testing the retrieval stage independently.

## **6. Similarity score versus distance — don't confuse them!**

This is particularly important because we studied pgvector in Phase 4.

Remember these PostgreSQL operators?

| Operator | Meaning                |
| -------- | ---------------------- |
| `<=>`    | Cosine distance        |
| `<->`    | Euclidean distance     |
| `<#>`    | Negative inner product |

These operators measure distance or a distance-related quantity.

But Spring AI's `similarityThreshold` is expressed as a similarity score, where a higher score means a closer match.

For example, conceptually:

| Similarity score | Interpretation     |
| ---------------- | ------------------ |
| 0.95             | Very similar       |
| 0.85             | Highly similar     |
| 0.70             | Moderately similar |
| 0.40             | Less similar       |
| 0.15             | Very different     |

These are illustrative interpretations, not universal semantic-quality guarantees.

**Remember:** Don't directly compare a raw pgvector cosine distance with Spring AI's similarity score. Distance and similarity are different measures. The vector-store implementation handles the conversion and threshold semantics for its search API.


## **7. How do we choose&#x20;**`topK`**&#x20;and similarity threshold?**

This is an important practical decision.

Suppose your platform contains thousands of chunks.

You configure:

```
.topK(3)
.similarityThreshold(0.80)
```

This means:

- Return no more than three chunks.
- Reject chunks with similarity below 0.80.

Now compare some configurations:

| Configuration                | Possible behavior                          |
| ---------------------------- | ------------------------------------------ |
| `topK(3)`, threshold `0.50`  | Up to three results, relatively permissive |
| `topK(3)`, threshold `0.85`  | Up to three results, stricter              |
| `topK(10)`, threshold `0.70` | Up to ten results, more context            |
| `topK(5)`, threshold `0.95`  | Up to five results, very strict            |

There is no universally perfect configuration.

For your platform, I would begin experimenting with:

```
.topK(3)
.similarityThreshold(0.70)
```

Then evaluate the actual retrieval results using representative student questions.

One warning: a high similarity score does not automatically mean the retrieved chunk contains the correct answer. You must evaluate retrieval quality using real questions and expected relevant documents.

## **8. How retrieval fits into the complete RAG architecture**

Let's connect everything we've learned from Phase 5.

<img src="./RAG_Images/RAG8_Fig2.PNG" alt="RAG8 Fig2"/>

We've now studied how to prepare knowledge and retrieve it.

Our next step is to teach Spring AI how to automatically connect retrieved documents with an LLM prompt.

That brings us to `QuestionAnswerAdvisor`!

## **9. Lesson 5.8 — Key takeaways**

| Concept                 | Meaning                                                   |
| ----------------------- | --------------------------------------------------------- |
| Retrieval               | Finding relevant stored documents                         |
| Similarity search       | Comparing embeddings to find semantically related content |
| `SearchRequest`         | Configures a search                                       |
| `topK()`                | Maximum number of results                                 |
| `similarityThreshold()` | Minimum acceptable similarity score                       |
| `filterExpression()`    | Restricts eligible documents using metadata               |
| `similaritySearch()`    | Executes the vector-store search                          |

**One sentence to remember:**

Retrieval finds the relevant knowledge; generation uses that knowledge to produce an answer.
