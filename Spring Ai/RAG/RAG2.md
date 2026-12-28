# **5.2 — Understanding the Complete RAG Architecture**

**Learning objective:** By the end of this lesson, you'll understand how document ingestion and retrieval work together to form a complete RAG application, and how Spring AI components participate in that architecture.

## **1. First, understand the big picture**

A RAG application has two major pipelines:

1. **Ingestion Pipeline:** Prepares documents and stores them in a vector database.
2. **Retrieval Pipeline:** Retrieves relevant information and uses it to generate answers.

Let's connect both pipelines.

## Complete RAG Architecture

```mermaid
flowchart TD
    subgraph A["Pipeline A: Document Ingestion"]
        direction TB
        A1["PDF / TXT / Website"]
        A2["Document Reader"]
        A3["Document Transformer / Splitter"]
        A4["Document Chunks"]
        A5["EmbeddingModel"]
        V[("<b>VectorStore (PostgreSQL + pgvector)</b><br/><i>Stores document content, embeddings and metadata</i>")]

        A1 --> A2 --> A3 --> A4 --> A5 --> V
    end

    subgraph B["Pipeline B: Retrieval and Generation"]
        direction TB
        B1["User Question"]
        B2["EmbeddingModel"]
        B3["VectorStore Similarity Search"]
        B4["Relevant Document Chunks"]
        B5["Prompt Construction"]
        B6["ChatModel (Gemini)"]
        F["<b>Final Answer</b><br/><i>Context-aware response to the user</i>"]

        B1 --> B2 --> B3 --> B4 --> B5 --> B6 --> F
    end

    V <-->|"Knowledge retrieval happens here"| B3

    style A fill:#e8eefb,stroke:#b9c7ee,color:#111
    style B fill:#faf0e6,stroke:#ecd3bb,color:#111
    style V fill:#d2e7e9,stroke:#9cc5c9,color:#111
    style F fill:#e2e9d9,stroke:#b5c4a3,color:#111

    style A1 fill:#f4f4f4,stroke:#ddd,color:#111
    style A2 fill:#f4f4f4,stroke:#ddd,color:#111
    style A3 fill:#f4f4f4,stroke:#ddd,color:#111
    style A4 fill:#f4f4f4,stroke:#ddd,color:#111
    style A5 fill:#f4f4f4,stroke:#ddd,color:#111
    style B1 fill:#f4f4f4,stroke:#ddd,color:#111
    style B2 fill:#f4f4f4,stroke:#ddd,color:#111
    style B3 fill:#f4f4f4,stroke:#ddd,color:#111
    style B4 fill:#f4f4f4,stroke:#ddd,color:#111
    style B5 fill:#f4f4f4,stroke:#ddd,color:#111
    style B6 fill:#f4f4f4,stroke:#ddd,color:#111
```

Notice that the VectorStore is shared by both pipelines.

- Ingestion adds documents to it.
- Retrieval searches for documents inside it.

This is the central connection between the two pipelines.

## **2. Pipeline A — Document Ingestion**

Let's understand every step using a practical example.

Suppose we have a PDF file:

`spring-boot-guide.pdf`

Its content explains:

- Dependency Injection
- Spring Beans
- IoC Container
- REST APIs
- Spring Security

We want our AI application to answer questions using this PDF.

### **Step 1: Document Reader**

The Document Reader extracts text from the source file.

For example:

**spring-boot-guide.pdf**

EXTRACTED TEXT
```
Spring Boot is built on top of the Spring Framework. It simplifies application development through auto-configuration.

Dependency Injection is a design pattern in which an object receives its dependencies from an external source.
```
In Spring AI, an important abstraction is:

`DocumentReader`

It reads source data and produces Spring AI `Document` objects.

A `Document` contains:

- Document ID
- Text content
- Metadata

We'll study readers in detail in Lesson 5.3.

### **Step 2: Document Transformer**

Sometimes extracted documents are too large or need preprocessing.

Document Transformers modify documents before storing them.

For example:

- Splitting large documents.
- Filtering unwanted documents.
- Cleaning or transforming content.
- Adding or enriching metadata.

Spring AI provides the `DocumentTransformer` abstraction.

One important implementation we'll study is `TokenTextSplitter`.

### **Step 3: Document Splitting**

Imagine the PDF contains 10,000 words.

Sending all 10,000 words as one embedding input is generally undesirable.

Instead, we divide it into smaller chunks.

## Document Splitting Example

```mermaid
flowchart TD
    DOC["<b>Original document</b><br/>Spring Boot is built on the Spring Framework. It simplifies application development. Dependency Injection allows objects to receive dependencies from external sources. Spring Beans are objects managed by the IoC container..."]

    subgraph CHUNKS["Chunks"]
        direction TB
        C1["<b>Chunk 1</b><br/>Spring Boot is built on the Spring Framework. It simplifies application development."]
        C2["<b>Chunk 2</b><br/>Dependency Injection allows objects to receive dependencies."]
        C3["<b>Chunk 3</b><br/>Spring Beans are objects managed by the IoC container."]
        C4["<b>Chunk 4</b><br/>Additional document content..."]

        C1 ~~~ C3
        C2 ~~~ C4
    end

    DOC -->|"Document splitting"| CHUNKS

    style DOC fill:#ffffff,stroke:#d0d0d0,color:#111
    style CHUNKS fill:#ffffff,stroke:#d0d0d0,color:#111
    style C1 fill:#ecf0fb,stroke:#c9d3f0,color:#111
    style C2 fill:#ecf0fb,stroke:#c9d3f0,color:#111
    style C3 fill:#ecf0fb,stroke:#c9d3f0,color:#111
    style C4 fill:#ecf0fb,stroke:#c9d3f0,color:#111
```

Each chunk can be embedded separately.

Remember your Phase 4 learning about chunking, overlap, and embedding dimensions? We're now using those concepts in an actual RAG architecture.

### **Step 4: Embedding Generation**

Spring AI uses an `EmbeddingModel` to convert text into numerical vectors.

For example:

```
Chunk:
"Dependency Injection is a design pattern."

           ↓

EmbeddingModel

           ↓

[0.21, 0.45, -0.12, 0.78, ...]
```

The vector represents the semantic meaning of the chunk.

In your project, Gemini will perform this embedding generation.

**Important distinction:**

- `EmbeddingModel` generates embeddings.
- `VectorStore` stores and searches embeddings.

They have different responsibilities.

### **Step 5: Store in Vector Database**

Finally, Spring AI stores the documents and their embeddings using the `VectorStore` abstraction.

For example:

```
vectorStore.add(documents);
```

Conceptually, the database stores:

| ID | Content                 | Embedding | Metadata  |
| -- | ----------------------- | --------- | --------- |
| 1  | Spring Boot basics...   | Vector 1  | chapter=1 |
| 2  | Dependency Injection... | Vector 2  | chapter=2 |
| 3  | Spring Beans...         | Vector 3  | chapter=3 |

In your project, PostgreSQL with pgvector will store these records.

Pipeline A complete

At this point, our documents are ready for retrieval.

## **3. Pipeline B — Retrieval and Generation**

Now comes the interesting part!

Suppose a user asks:

> What is Dependency Injection in Spring Boot?

Let's follow the complete execution.

### **Step 1: Receive the user question**

Our Spring Boot REST API receives:

```
What is Dependency Injection
in Spring Boot?
```

### **Step 2: Generate the question embedding**

The same compatible embedding model converts the question into a vector.

```
User Question
      ↓
EmbeddingModel
      ↓
Query Vector
```

**Why?**

Because our stored documents are represented as vectors. We need a query vector to perform semantic similarity search.

Remember the dimension compatibility rule from Phase 4: query and stored vectors must have compatible dimensions.

### **Step 3: Similarity Search**

The application searches the VectorStore.

For example:

```
List<Document> results =
    vectorStore.similaritySearch(
        SearchRequest.builder()
            .query("What is Dependency Injection in Spring Boot?")
            .topK(3)
            .build()
    );
```

Let's understand this code:

| Code                 | Responsibility                                   |
| -------------------- | ------------------------------------------------ |
| `vectorStore`        | Provides access to stored vectors and documents. |
| `similaritySearch()` | Finds semantically similar documents.            |
| `query()`            | Supplies the user's question.                    |
| `topK(3)`            | Requests up to three relevant documents.         |

Suppose the database returns:

```
Document 1:
Dependency Injection is a design pattern
where objects receive their dependencies.

Document 2:
Spring uses an IoC container to manage beans.

Document 3:
Spring Beans are objects managed by Spring.
```

These documents are relevant to the user's question.

### **Step 4: Construct the prompt**

Now we combine:

1. The user's original question.
2. The retrieved documents.
3. Instructions for the LLM.

For example:

```
You are a Spring Boot tutor.

Use the following context to answer
the user's question.

CONTEXT:
Dependency Injection is a design pattern
where objects receive their dependencies.

Spring uses an IoC container to manage beans.

QUESTION:
What is Dependency Injection in Spring Boot?

Provide a beginner-friendly explanation.
```

This is called **context augmentation**.

We're augmenting the user's question with external knowledge.

### **Step 5: Send the prompt to Gemini**

Our `ChatModel` receives the constructed prompt and generates an answer.

Example:

> Dependency Injection is a design pattern in which Spring provides the required dependencies to an object instead of the object creating those dependencies itself. Spring's IoC container manages this process.

### **Step 6: Return the answer**

Our Spring Boot application returns the generated answer to the frontend.

<div style="border:1px solid #e0e0e0; border-radius:16px; padding:16px 22px; max-width:720px; font-family:system-ui, sans-serif; line-height:1.6; color:#111; background:#fff;">

  <div style="font-weight:700; font-size:17px;">💬 Student</div>
  <p style="margin:8px 0 16px;">What is Dependency Injection in Spring Boot?</p>

  <hr style="border:none; border-top:1px solid #e5e5e5; margin:0 0 16px;">

  <div style="font-weight:700; font-size:17px;">🤖 AI Career Assistant</div>
  <p style="margin:8px 0 12px;">
    Dependency Injection is a design pattern where Spring provides required
    dependencies to objects instead of requiring objects to create those
    dependencies themselves.
  </p>

  <span style="display:inline-block; background:#d5f0dc; color:#1b7f3b; font-size:13px; font-weight:700; padding:3px 12px; border-radius:999px;">
    Answer generated using retrieved knowledge
  </span>

</div>

Pipeline B complete

## **4. How Spring AI components fit into the architecture**

This is particularly important because you'll soon start implementing the architecture in Java.

| Spring AI component     | Responsibility                                                 |
| ----------------------- | -------------------------------------------------------------- |
| `DocumentReader`        | Reads source documents.                                        |
| `Document`              | Represents extracted content and metadata.                     |
| `DocumentTransformer`   | Transforms documents.                                          |
| `TokenTextSplitter`     | Splits documents into smaller chunks.                          |
| `EmbeddingModel`        | Generates numerical vectors.                                   |
| `VectorStore`           | Stores and searches document vectors.                          |
| `SearchRequest`         | Configures similarity search.                                  |
| `ChatClient`            | Provides a convenient API for interacting with the chat model. |
| `QuestionAnswerAdvisor` | Helps implement retrieval-augmented question answering.        |
