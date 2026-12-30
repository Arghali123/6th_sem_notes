# **5.12 — Metadata Filtering in RAG**

This is a particularly important topic for your AI Skill and Career Management Platform because different students may have different private documents.

Let's learn how to control which documents the RAG system is allowed to retrieve.

## **1. What is metadata filtering?**

First, remember what metadata is.

A Spring AI `Document` contains two important things:

1. **Content:** The actual text extracted from a PDF, website, or other source.
2. **Metadata:** Additional information describing that content.

For example, imagine your vector database contains these documents:

| Document | Content               | Metadata        |
| -------- | --------------------- | --------------- |
| Doc 1    | Java backend concepts | `studentId=101` |
| Doc 2    | Spring Boot REST APIs | `studentId=101` |
| Doc 3    | Python programming    | `studentId=102` |
| Doc 4    | Database fundamentals | `studentId=102` |

Suppose Student 101 asks:

> Explain REST APIs.

Without metadata filtering, the vector store might retrieve relevant documents belonging to either student.

With metadata filtering, we can restrict retrieval to documents where `studentId = 101`.

**Metadata filtering means restricting vector search results using document metadata conditions.**

Think of it like SQL:

```
SELECT *
FROM documents
WHERE student_id = 101;
```

The difference is that RAG combines this metadata condition with semantic similarity search.


## **2. Why is metadata filtering important?**

Let's consider three real-world use cases.

**Use case A — Student privacy**

Student A must not retrieve Student B's private learning documents or assessment reports.

**Use case B — Document categories**

Suppose your knowledge base contains:

- Java documents
- Python documents
- React documents
- Spring Boot documents

A user asks about Spring Boot. We can restrict retrieval to documents with `category = 'spring-boot'`.

**Use case C — Document types**

Your platform may contain PDFs, websites and uploaded notes.

You can retrieve only PDF documents:

```
sourceType == 'PDF'
```

This gives us more control over the knowledge that enters the LLM prompt.

## **3. Adding metadata during document ingestion**

Let's create a practical example.

Suppose Student 101 uploads a Java learning document.

We want to store the following metadata:

```
studentId = 101
category  = java
sourceType = PDF
```

### **Step 1 — Create a Document with metadata**

```
import org.springframework.ai.document.Document;

import java.util.Map;

Document document = new Document(
        """
        Java is a programming language.
        Spring Boot is used to develop
        Java backend applications.
        """,
        Map.of(
                "studentId", "101",
                "category", "java",
                "sourceType", "PDF"
        )
);
```

Here:

- The first argument is the document content.
- The second argument is a map containing metadata key-value pairs.

### **Step 2 — Store the document**

```
vectorStore.add(List.of(document));
```

Spring AI generates the embedding using the configured embedding model and stores the document with its metadata.


> ### Conceptual representation in VectorStore
>
> **Document content**
>
> Java is a programming language. Spring Boot is used to develop Java backend applications.
>
> ---
>
> **Metadata**
>
> | Key | Value |
> |:----|------:|
> | studentId | **101** |
> | category | **java** |
> | sourceType | **PDF** |
>
> ---
>
> | | |
> |:----|------:|
> | Embedding | 🟢 **Stored** |

**Important:** Metadata must be added during ingestion. If you don't store `studentId` on a document, you cannot reliably filter that document by `studentId` later.


## **4. Performing metadata filtering with SearchRequest**

Now suppose Student 101 asks:

> Explain Spring Boot.

We want to retrieve only documents belonging to Student 101.

Spring AI supports SQL-like filter expressions.

### **Example 1 — Filter by student ID**

```
SearchRequest searchRequest =
        SearchRequest.builder()
                .query("Explain Spring Boot")
                .topK(3)
                .similarityThreshold(0.70)
                .filterExpression(
                        "studentId == '101'"
                )
                .build();

List<Document> results =
        vectorStore.similaritySearch(searchRequest);
```

Let's understand the important method:

```
.filterExpression("studentId == '101'")
```

This tells the vector store:

> Only consider documents whose `studentId` metadata equals `101`.

The search now combines two conditions:

- Semantic relevance to `"Explain Spring Boot"`.
- Metadata condition `studentId == '101'`.

### **Example 2 — Combine multiple conditions**

Suppose you want documents belonging to Student 101 and the Java category.

```
.filterExpression(
        "studentId == '101' && category == 'java'"
)
```

`&&` means AND.

Both conditions must be satisfied.

### **Example 3 — Use OR**

Suppose you want Java or Spring Boot documents:

```
.filterExpression(
        "category == 'java' || category == 'spring-boot'"
)
```

`||` means OR.

### **More useful operators**

| Operator | Meaning | Example |
|---------|---------|---------|
| `==` | Equal | `category == 'java'` |
| `!=` | Not equal | `category != 'python'` |
| `>` | Greater than | `level > 2` |
| `>=` | Greater than or equal | `level >= 2` |
| `in` | Matches one of the values | `category in ['java', 'python']` |
| `&&` | AND | `category == 'java' && level >= 2` |


These expressions are Spring AI's portable metadata-filter syntax, not ordinary SQL queries. Individual vector stores may have implementation-specific limitations.


## **5. Metadata filtering with QuestionAnswerAdvisor**

Now let's connect this to what we learned in Lesson 5.9.

Previously, we created a `QuestionAnswerAdvisor` like this:

```
QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(
                        SearchRequest.builder()
                                .topK(3)
                                .similarityThreshold(0.70)
                                .build()
                )
                .build();
```

But this searches across all documents unless we add a filter.

### **Option A — Static metadata filter**

We can configure a fixed filter:

```
QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(
                        SearchRequest.builder()
                                .topK(3)
                                .similarityThreshold(0.70)
                                .filterExpression(
                                        "category == 'java'"
                                )
                                .build()
                )
                .build();
```

Now every request using this advisor searches only Java documents.

**When is this useful?**

When you have a dedicated assistant that should always search a particular category of documents.

However, this is not sufficient for a multi-student application because each student needs a different filter.

### **Option B — Dynamic metadata filtering**

This is especially useful for your career platform.

Student A and Student B use the same `ChatClient`, but each request must retrieve documents belonging to the authenticated student.

Spring AI provides:

```
QuestionAnswerAdvisor.FILTER_EXPRESSION
```

We can supply a different filter expression for each request.

### **Complete service example**

```
package com.example.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class CareerAssistantService {

    private final ChatClient chatClient;

    public CareerAssistantService(
            ChatClient.Builder builder,
            VectorStore vectorStore) {

        QuestionAnswerAdvisor advisor =
                QuestionAnswerAdvisor.builder(vectorStore)
                        .build();

        this.chatClient = builder
                .defaultAdvisors(advisor)
                .build();
    }

    public String askQuestion(
            String question,
            String authenticatedStudentId) {

        String filter =
                "studentId == '" +
                authenticatedStudentId + "'";

        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(
                        QuestionAnswerAdvisor.FILTER_EXPRESSION,
                        filter
                ))
                .call()
                .content();
    }
}
```

The important code is:

```
.advisors(a -> a.param(
        QuestionAnswerAdvisor.FILTER_EXPRESSION,
        filter
))
```

It passes a filter to the advisor for the current request rather than fixing one filter for every student.

Spring AI supports this request-specific filtering mechanism.


![RAG12 Fig1](./RAG_Images/RAG12_Fig1.svg)

### **Very important security correction**

The `authenticatedStudentId` in this example must come from Spring Security's authenticated principal, not from a request parameter supplied by the frontend.

For example, in a secured controller:

```
@GetMapping("/ask")
public String ask(
        @RequestParam String question,
        @AuthenticationPrincipal UserDetails user) {

    String studentId = user.getUsername();

    return careerAssistantService.askQuestion(
            question,
            studentId
    );
}
```

This assumes your authenticated principal's username represents the student ID. In a real application, map it to your trusted internal student ID.

Also, validate identifiers and construct filters safely. A frontend must never be allowed to choose another student's ID or supply an arbitrary metadata filter. Metadata filtering is a retrieval control; it should be combined with proper authentication, authorization and database access controls.

## **6. Using FilterExpressionBuilder**

So far, we've written filter expressions as strings.

Spring AI also provides `FilterExpressionBuilder` for building filters using Java methods.

Example:

```
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

FilterExpressionBuilder b =
        new FilterExpressionBuilder();

var filter = b.and(
        b.eq("studentId", "101"),
        b.eq("category", "java")
).build();
```

This produces the equivalent of:

```
studentId == '101' && category == 'java'
```

You can then use it in a `SearchRequest`:

```
SearchRequest searchRequest =
        SearchRequest.builder()
                .query("Spring Boot")
                .topK(3)
                .filterExpression(filter)
                .build();
```

This approach is helpful when filters become more complicated and you want to avoid manually assembling expression strings.


## **7. How this applies to your AI Career Platform**

Let's imagine your PostgreSQL vector store contains these documents:

| Document          | Student ID | Category    |
| ----------------- | ---------- | ----------- |
| Java notes        | 101        | java        |
| Spring Boot notes | 101        | spring-boot |
| Python notes      | 102        | python      |
| React notes       | 102        | frontend    |

Student 101 asks:

> Explain Spring Boot REST APIs.

Your backend obtains Student 101's ID from Spring Security and constructs the metadata filter.

```
studentId == '101'
```

The vector store searches only Student 101's documents and returns the relevant chunks.

Student 102 cannot retrieve Student 101's private documents through this search.

**This is one of the most important RAG concepts for multi-user applications: semantic similarity tells us which documents are relevant; metadata filtering controls which documents are eligible to be retrieved.**

## **8. Lesson 5.12 — Summary**

| Concept | What you learned |
|--------|------------------|
| Metadata | Additional information attached to a Document |
| Metadata filtering | Restricts retrieval using metadata |
| `filterExpression()` | Applies metadata conditions |
| `&&` and `||` | Combines multiple conditions |
| `QuestionAnswerAdvisor.FILTER_EXPRESSION` | Supports request-specific filtering |
| `FilterExpressionBuilder` | Builds filters using Java methods |
| Spring Security | Supplies the trusted authenticated student identity |

A useful distinction to remember:

- **Similarity threshold:** How relevant must a document be?
- **Top-K:** How many documents should be returned?
- **Metadata filter:** Which documents are allowed to be considered?
