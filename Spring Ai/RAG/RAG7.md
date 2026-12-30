# **5.7 — Document Ingestion Pipeline**

## **1. What is a Document Ingestion Pipeline?**

Imagine a student uploads a PDF named:

`spring-boot-complete-guide.pdf`

Your application must:

1. Read the PDF and extract its text.
2. Transform the extracted documents if needed.
3. Split large documents into smaller chunks.
4. Generate embeddings for those chunks.
5. Store the chunks, vectors, and metadata in PostgreSQL + pgvector.

This entire process is called a **document ingestion pipeline**.

In simple words:

**Document ingestion means preparing documents and storing them in a format that an AI application can search and retrieve later.**

## **2. Understand the three stages of ingestion: ETL**

Spring AI organizes document ingestion around a familiar software architecture called **ETL**.

ETL stands for:

- **E — Extract:** Read data from its source.
- **T — Transform:** Prepare the extracted data.
- **L — Load:** Store the prepared data in the destination.

Spring AI provides three interfaces for these stages.



E

**Extract — DocumentReader**

Reads PDFs, text files, JSON, websites, and other sources, producing `List<Document>`.

Example: `PagePdfDocumentReader`

T

**Transform — DocumentTransformer**

Cleans, enriches, or splits the extracted documents.

Example: `TokenTextSplitter`

L

**Load — DocumentWriter**

Writes the prepared documents into the destination.

Example: `VectorStore` backed by PostgreSQL + pgvector

Let's understand each stage.

### **A. Extract —&#x20;**`DocumentReader`

Its responsibility is to read data from a source and produce Spring AI `Document` objects.

For example:

```
PagePdfDocumentReader reader =
        new PagePdfDocumentReader(
                "classpath:/documents/spring-boot-guide.pdf"
        );

List<Document> documents = reader.read();
```

Suppose the PDF contains 20 pages and we configure one page per document.

The reader can produce:

```
List<Document>
    |
    +---- Document 1 (Page 1)
    +---- Document 2 (Page 2)
    +---- Document 3 (Page 3)
    |
    +---- ...
    +---- Document 20 (Page 20)
```

Notice that the reader does not generate embeddings or save anything to the vector database. Its job is extraction.

### **B. Transform —&#x20;**`DocumentTransformer`

Now we have extracted documents. But a page may contain too much text for our desired retrieval size.

We use `TokenTextSplitter`:

```
TokenTextSplitter splitter =
        TokenTextSplitter.builder()
                .withChunkSize(500)
                .build();

List<Document> chunks =
        splitter.transform(documents);
```

For example:

```
20 extracted documents
          |
          v
    TokenTextSplitter
          |
          v
    65 smaller chunks
```

The number 65 is only an example. The actual number depends on the PDF's content and splitter configuration.

### **C. Load —&#x20;**`DocumentWriter`**&#x20;/&#x20;**`VectorStore`

Finally, we store the chunks:

```
vectorStore.write(chunks);
```

Here's something important:

**You do not need to manually call Gemini's embedding API for every chunk when using the normal&#x20;**`VectorStore.add()`**&#x20;/&#x20;**`write()`**&#x20;flow.**

The vector store uses its configured embedding model to generate vectors for the documents and then stores the documents and vectors.


Conceptually:

```
65 chunks
    |
    v
EmbeddingModel (Gemini)
    |
    v
65 embedding vectors
    |
    v
PostgreSQL + pgvector
```

Now those chunks are ready for semantic retrieval.

## **3. The complete Spring AI ingestion pipeline**

Let's connect the three stages.

Spring AI's official ETL documentation gives this exact conceptual chain:

```
vectorStore.write(
    tokenTextSplitter.split(
        pdfReader.read()
    )
);
```

The equivalent Java functional-style approach uses `get()`, `apply()`, and `accept()`.



Here's the complete flow:

<img src="./RAG_Images/RAG7_Fig1.PNG" alt="RAG7 Fig1"/>

| Stage     | Spring AI component     | Responsibility                       |
| --------- | ----------------------- | ------------------------------------ |
| Extract   | `PagePdfDocumentReader` | Extract text from PDF                |
| Transform | `TokenTextSplitter`     | Divide text into chunks              |
| Load      | `VectorStore`           | Generate embeddings and store chunks |

This is the central idea of Lesson 5.7.

## **4. Practical implementation — PDF to PostgreSQL + pgvector**

Now let's build a practical ingestion service using your existing Spring AI project.

Java 21 · Spring Boot 4.1.1 · Spring AI 2.0.1

Our objective:

Upload is not part of this small demonstration yet. We'll first read a PDF from the project's resources, split it, and store its chunks in your existing vector store.

### **Step 1 — Add the PDF reader dependency**

In IntelliJ IDEA, open `pom.xml`.

Add this dependency inside `<dependencies>`:

```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
</dependency>
```

Your existing Spring AI BOM should manage the version, so don't add a separate version if your project already imports the 2.0.1 BOM.

You should already have the pgvector and Gemini embedding dependencies from your earlier Phase 4 setup. The PDF reader dependency is documented by Spring AI.

After adding it, reload Maven in IntelliJ IDEA.

### **Step 2 — Add a PDF file**

Inside your project, create this folder structure:

```
src
 └── main
     └── resources
         └── documents
             └── spring-boot-guide.pdf
```

Place a sample PDF named `spring-boot-guide.pdf` inside the `documents` folder.

### **Step 3 — Create&#x20;**`DocumentIngestionService.java`

This service will coordinate all three ETL stages.

```

package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingestPdf() {

        // STEP 1: EXTRACT
        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(
                        "classpath:/documents/spring-boot-guide.pdf"
                );

        List<Document> documents = reader.read();

        System.out.println(
                "Extracted documents: " + documents.size()
        );

        // STEP 2: TRANSFORM
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(500)
                        .build();

        List<Document> chunks =
                splitter.transform(documents);

        System.out.println(
                "Generated chunks: " + chunks.size()
        );

        // STEP 3: LOAD
        vectorStore.write(chunks);

        System.out.println(
                "Documents successfully stored in VectorStore!"
        );
    }
}

```

### **Step 4 — Run the ingestion service**

For this learning experiment, create a `CommandLineRunner` in your main Spring Boot application:

```
@Bean
CommandLineRunner run(DocumentIngestionService service) {
    return args -> service.ingestPdf();
}
```

Make sure you import:

```
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
```

Start your application from IntelliJ IDEA.

You should see output similar to:

```
Extracted documents: 20
Generated chunks: 65
Documents successfully stored in VectorStore!
```

These numbers are illustrative; your output will depend on the PDF.

You can then inspect your PostgreSQL `vector_store` table and verify that the chunks have been inserted.

**What happened behind the scenes?**

1. PDF reader extracted the PDF's text.
2. Text splitter divided the extracted documents into smaller chunks.
3. `vectorStore.write(chunks)` passed those chunks to the vector store.
4. The configured Gemini embedding model generated vectors.
5. PostgreSQL + pgvector stored the vectors, chunk content, and metadata.

One distinction worth remembering: `VectorStore.write()` is the expressive document-writer method. Its normal implementation delegates to the vector store's document-add operation.

## **5. Why do we need a Document Ingestion Pipeline in real applications?**

Let's use your AI Skill and Career Management Platform.

Suppose an administrator uploads these documents:

- Java Backend Developer Roadmap.pdf
- Spring Boot REST API Guide.pdf
- PostgreSQL Beginner Guide.pdf
- Microservices Architecture.pdf

Without ingestion, these are just files sitting on a server.

After ingestion:

| Original document          | What gets stored     |
| -------------------------- | -------------------- |
| Java Backend Roadmap       | Embedded text chunks |
| Spring Boot REST API Guide | Embedded text chunks |
| PostgreSQL Beginner Guide  | Embedded text chunks |
| Microservices Architecture | Embedded text chunks |

Now a student can ask:

> "What should I learn to become a Java backend developer?"

Your application can retrieve relevant chunks from all four documents and pass them to Gemini as context.

That's how ingestion makes your documents useful to a RAG application.

## **6. Important things to consider in production**

Our demonstration is intentionally simple. A real document ingestion system needs a few additional safeguards.

| Concern            | What you should do                                                                  |
| ------------------ | ----------------------------------------------------------------------------------- |
| Duplicate uploads  | Track document IDs and avoid unintentionally storing the same document repeatedly.  |
| Large PDFs         | Enforce file-size limits and process documents safely.                              |
| Scanned PDFs       | Use OCR when the PDF contains images instead of extractable text.                   |
| Failed ingestion   | Record the ingestion status and handle retries.                                     |
| User privacy       | Attach authenticated ownership metadata and enforce authorization during retrieval. |
| Updating documents | Remove or replace old chunks when a document changes.                               |

Also, don't automatically ingest arbitrary URLs supplied by users. Validate and restrict sources to prevent security problems such as server-side request forgery (SSRF). Spring AI's reader documentation specifically warns about using user-supplied URLs directly.

### **7. Important revision — ingestion versus retrieval**

These are two different processes.

**Ingestion pipeline — happens when documents are added**
```
PDF → Reader → Splitter → Embedding → Vector DB
```

**Retrieval pipeline — happens when a user asks a question**
```
Question → Query Embedding → Vector Search → Relevant Chunks
```

**Generation — produces the final answer**
```
Question + Relevant Chunks → Gemini → Answer
```

This distinction is extremely important:

- Ingestion prepares and stores knowledge.
- Retrieval finds relevant knowledge.
- Generation uses that knowledge to answer questions.

## **8. Lesson 5.7 — Key takeaways**

Let's check what we've learned:

| Component             | Responsibility                                  |
| --------------------- | ----------------------------------------------- |
| `DocumentReader`      | Extract documents                               |
| `DocumentTransformer` | Transform documents                             |
| `TokenTextSplitter`   | Divide documents into chunks                    |
| `DocumentWriter`      | Write documents to a destination                |
| `VectorStore`         | Generate embeddings and store documents/vectors |

The most important line from today's lesson:

```
vectorStore.write(
    tokenTextSplitter.transform(
        documentReader.read()
    )
);
```

This is the basic idea behind Spring AI's document ingestion pipeline.
