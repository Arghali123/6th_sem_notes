# **5.10 — Complete RAG Pipeline**


## **1. What is a Complete RAG Pipeline?**

Remember: RAG has **two major workflows**.

- **Workflow A — Document Ingestion:** Prepare documents and store them in a vector database. This usually happens when documents are uploaded or updated.
- **Workflow B — Question Answering:** Retrieve relevant document chunks and use them to generate an answer. This happens whenever a user asks a question.

Let's understand both.

## **2. Complete RAG architecture**

<div style="max-width:700px; margin:auto; font-family:system-ui, sans-serif; color:#111; background:#fff; padding:6px;border-radius:10px">

  <!-- Title -->
  <div style="font-weight:700; font-size:18px; margin:0 0 14px 2px;">A. Document ingestion — prepare knowledge</div>

  <!-- Original document -->
  <div style="background:#e8f0fb; border-radius:12px; padding:18px 16px; text-align:center;">
    <div style="font-size:20px;">📄</div>
    <div style="font-weight:700; font-size:18px; margin-top:8px;">Original document</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">PDF, TXT, DOCX, website, etc.</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- DocumentReader -->
  <div style="background:#e8f0fb; border-radius:12px; padding:18px 16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">DocumentReader</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Extracts text into Spring AI Documents</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- DocumentTransformer -->
  <div style="background:#e8f0fb; border-radius:12px; padding:18px 16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">DocumentTransformer</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Splits text into smaller chunks and can enrich metadata</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- EmbeddingModel -->
  <div style="background:#e8f0fb; border-radius:12px; padding:18px 16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">EmbeddingModel</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Converts each chunk into a numerical vector</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- VectorStore -->
  <div style="background:#e3f4e8; border-radius:12px; padding:18px 16px; text-align:center;">
    <div style="font-size:20px;">🛢️</div>
    <div style="font-weight:700; font-size:18px; margin-top:8px;">VectorStore — PostgreSQL + pgvector</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Stores vectors, text and metadata</div>
  </div>

</div>

<hr/>

<div style="max-width:700px; margin:auto; font-family:system-ui, sans-serif; color:#111; background:#fff; padding:6px;border-radius:10px">

  <!-- Title -->
  <div style="font-weight:700; font-size:18px; margin:0 0 14px 2px;">B. Question answering — use knowledge</div>

  <!-- Student asks a question -->
  <div style="background:#f3ecfb; border-radius:12px; padding:16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">Student asks a question</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">"What is dependency injection?"</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- QuestionAnswerAdvisor -->
  <div style="background:#f3ecfb; border-radius:12px; padding:16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">QuestionAnswerAdvisor</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Coordinates retrieval and prompt augmentation</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- VectorStore similarity search -->
  <div style="background:#f3ecfb; border-radius:12px; padding:16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">VectorStore similarity search</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Finds the most relevant stored chunks</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- ChatClient + Gemini -->
  <div style="background:#f3ecfb; border-radius:12px; padding:16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">ChatClient + Gemini</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">Receives the question and retrieved context</div>
  </div>

  <div style="text-align:center; color:#555; font-size:16px; margin:16px 0;">↓</div>

  <!-- Final answer -->
  <div style="background:#e3f4e8; border-radius:12px; padding:16px; text-align:center;">
    <div style="font-weight:700; font-size:18px;">Final answer</div>
    <div style="font-size:13px; color:#555; margin-top:6px;">An answer grounded in the retrieved documents</div>
  </div>

</div>



This follows Spring AI's ETL design: `DocumentReader` extracts, `DocumentTransformer` transforms, and `VectorStore` acts as the document writer.

## **3. Workflow A — Document ingestion**

Let's use a simple example from your career platform.

Suppose you have a document named `career-guide.txt`:

```
Java Backend Developer Career Guide

A Java backend developer builds server-side
applications using Java and Spring Boot.

Spring Boot simplifies the development of
REST APIs through auto-configuration.

Dependency Injection is a design pattern
where Spring provides required dependencies
to an object instead of the object creating them.
```

Our objective is to read this document, split it into chunks, generate embeddings, and store everything in PostgreSQL.

### **Step 1 — Prepare the document**

In IntelliJ IDEA, create this file:

`src/main/resources/career-guide.txt`

Paste the text above into it.

### **Step 2 — Create the ingestion pipeline**

Create a class named `DocumentIngestionConfig.java`.

```

package com.example.demo.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.boot.ApplicationRunner;

import java.util.List;

@Configuration
public class DocumentIngestionConfig {

    @Bean
    public ApplicationRunner loadDocuments(
            VectorStore vectorStore,
            @Value("classpath:career-guide.txt") Resource resource) {

        return args -> {

            // 1. Read the original document
            List<Document> documents =
                    new TextReader(resource).read();

            // 2. Split the document into smaller chunks
            TokenTextSplitter splitter =
                    TokenTextSplitter.builder().build();

            List<Document> chunks =
                    splitter.apply(documents);

            // 3. Store chunks in the vector database
            vectorStore.add(chunks);

            System.out.println(
                    "Documents successfully stored: "
                            + chunks.size());
        };
    }
}

```

Let's understand the important parts.

| Code                      | Purpose                                                      |
| ------------------------- | ------------------------------------------------------------ |
| `@Configuration`          | Declares a Spring configuration class.                       |
| `@Bean`                   | Registers the returned `ApplicationRunner` as a Spring bean. |
| `ApplicationRunner`       | Runs the ingestion logic when the application starts.        |
| `TextReader`              | Reads text from the resource file.                           |
| `TokenTextSplitter`       | Divides document content into smaller chunks.                |
| `vectorStore.add(chunks)` | Stores the chunks and their embeddings in the vector store.  |

**Important:** `vectorStore.add(chunks)` does more than save plain text. The vector store uses the configured `EmbeddingModel` to generate embeddings for the chunks and stores them along with their document content and metadata.

### **Step 3 — What happens internally?**

Imagine the document has been split into these chunks:

**Original document**

1 document

Java backend developers build server-side applications using Java and Spring Boot.

Spring Boot simplifies REST API development through auto-configuration.

Dependency Injection allows Spring to provide required dependencies to objects.

Illustrative result: 3 chunks

Actual chunk count and boundaries depend on the splitter configuration and document length.

Each chunk gets its own embedding and is stored in the vector database.

For example:

| Stored content | Stored information          |
| -------------- | --------------------------- |
| Chunk 1        | Text + embedding + metadata |
| Chunk 2        | Text + embedding + metadata |
| Chunk 3        | Text + embedding + metadata |

The actual embeddings contain many numerical dimensions, not just a few values.

**Why do we split documents?** Because searching smaller, focused pieces usually gives the model more relevant context than sending an entire long document.

## **4. Workflow B — Question answering**

Now that the document is stored, let's allow a student to ask questions.

For example:

> What is dependency injection in Spring Boot?

We will reuse what you learned in Lesson 5.9: `QuestionAnswerAdvisor`.

### **Step 1 — Create the service**

Create `CareerRagService.java`.

```

package com.example.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class CareerRagService {

    private final ChatClient chatClient;

    public CareerRagService(
            ChatClient.Builder chatClientBuilder,
            VectorStore vectorStore) {

        // Configure document retrieval
        QuestionAnswerAdvisor advisor =
                QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(
                                SearchRequest.builder()
                                        .topK(3)
                                        .similarityThreshold(0.70)
                                        .build()
                        )
                        .build();

        // Connect RAG with ChatClient
        this.chatClient =
                chatClientBuilder
                        .defaultAdvisors(advisor)
                        .build();
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}

```

You already know most of this code from 5.9. The important connection is that the `VectorStore` used here is the same knowledge store where our ingestion pipeline saved the chunks.

### **Step 2 — Create the REST controller**

```

package com.example.demo.controller;

import com.example.demo.service.CareerRagService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rag")
public class CareerRagController {

    private final CareerRagService ragService;

    public CareerRagController(CareerRagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question) {

        return ragService.askQuestion(question);
    }
}

```

### **Step 3 — Test the application**

Start your Spring Boot application in IntelliJ IDEA.

Send this request using Postman or your browser:

```
GET http://localhost:8080/api/rag/ask?question=What is dependency injection in Spring Boot?
```

An illustrative answer might be:

> Dependency Injection is a design pattern in which Spring provides the required dependencies to an object rather than the object creating those dependencies itself.

The exact answer will depend on the retrieved chunks and Gemini's response.

## **5. How the two workflows connect**

Let's trace the complete process with your career platform.

**First: Application starts**

1. `DocumentIngestionConfig` reads `career-guide.txt`.
2. `TextReader` extracts its text.
3. `TokenTextSplitter` creates chunks.
4. `vectorStore.add(chunks)` generates embeddings and stores the chunks in PostgreSQL.

**Next: Student asks a question**

1. The controller receives the student's question.
2. `CareerRagService` sends it to `ChatClient`.
3. `QuestionAnswerAdvisor` searches PostgreSQL for relevant chunks.
4. The advisor adds retrieved context to the prompt.
5. Gemini generates the answer using that context.
6. The controller returns the answer.

Notice something important: **we don't re-read and re-embed the entire document every time a student asks a question.** We prepare the knowledge once, then retrieve from it whenever needed.

## **6. Dependencies and configuration**

For your existing project, you already have Gemini and PostgreSQL/pgvector configured from Phase 4.

Make sure your `pom.xml` includes the vector-store advisor dependency:

```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vector-store-advisor</artifactId>
</dependency>
```

Don't add a second vector store or embedding starter if your existing project already provides them.

Your existing configuration should continue pointing Spring AI to your PostgreSQL/pgvector database and Gemini embedding model.

## **7. Important real-world considerations**

Our example is a learning implementation. A production RAG application needs a few additional safeguards:

| Concern               | What a real application should do                                             |
| --------------------- | ----------------------------------------------------------------------------- |
| Duplicate ingestion   | Avoid inserting the same document chunks every time the application restarts. |
| Document updates      | Track document IDs and replace or remove old chunks when documents change.    |
| User privacy          | Filter retrieval using the authenticated user's ID on the server.             |
| Retrieval quality     | Tune chunk size, overlap, Top-K and similarity threshold.                     |
| Unsupported questions | Handle cases where no relevant documents are retrieved.                       |
| Prompt injection      | Treat uploaded and retrieved content as untrusted input.                      |
| Source references     | Preserve document IDs and page information in metadata.                       |

For example, in your platform, Student A must never retrieve Student B's private assessment documents. The user ID must come from the authenticated security context, not from an untrusted frontend parameter.

## **8. Lesson 5.10 — Summary**

You should now understand these important connections:

- `DocumentReader` → reads documents.
- `DocumentTransformer` → transforms and splits documents.
- `EmbeddingModel` → converts text into vectors.
- `VectorStore` → stores and retrieves document chunks.
- `QuestionAnswerAdvisor` → connects retrieval with prompt augmentation.
- `ChatClient` → communicates with Gemini and returns the answer.
- `RestController` → exposes the RAG functionality through an API.

**The big idea:** RAG is not a single class or method. It is a complete workflow connecting document ingestion, vector storage, retrieval and generation.
