
# **Lesson 5.4 — Document Transformers in Spring AI**

## **1. First, why do we need Document Transformers?**

Let's recall our previous lesson.

We learned that `DocumentReader` extracts content from different sources, such as PDFs, Word documents, and websites.

But imagine our application reads a PDF containing 100 pages.

The reader extracts the content and creates `Document` objects.

Are those documents automatically ready for every downstream RAG operation?

Not necessarily!

We might need to:

- Split large documents into smaller chunks.
- Remove unwanted content.
- Clean or normalize extracted text.
- Enrich documents with additional information.
- Prepare documents for embedding and storage.

This is where **Document Transformers** become useful.

## **2. What is a Document Transformer?**

A Document Transformer is a component that takes existing Spring AI `Document` objects, processes or modifies them, and produces transformed `Document` objects.

In simple language:

**DocumentReader extracts the content, whereas DocumentTransformer prepares that content for the next stages of the RAG pipeline.**

Let's visualize it.

<div style="border:1px solid #e0e0e0; border-radius:16px; padding:14px; max-width:880px; margin:auto; font-family:system-ui, sans-serif; text-align:center; color:#111; background:#fff;">

  <!-- PDF Document -->
  <div style="background:#eaeffb; border-radius:12px; padding:16px;">
    <div><span style="background:#f44336; color:#fff; font-size:9px; font-weight:700; padding:3px 5px; border-radius:4px;">PDF</span></div>
    <div style="font-weight:700; font-size:17px; margin-top:10px;">PDF Document</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <!-- DocumentReader -->
  <div style="padding:6px;">
    <div style="font-weight:700; font-size:17px;">DocumentReader</div>
    <div style="font-size:13px; color:#555;">Extracts content</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <!-- List of Documents -->
  <div style="padding:6px;">
    <div style="font-weight:700; font-size:17px;">List of Documents</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <!-- DocumentTransformer -->
  <div style="background:#faf0e6; border-radius:12px; padding:16px;">
    <div style="font-size:22px;">🎚️</div>
    <div style="font-weight:700; font-size:17px; margin-top:6px;">DocumentTransformer</div>
    <div style="font-size:13px; color:#555;">Processes and prepares documents</div>
  </div>

  <div style="color:#555; margin:10px 0;">↓</div>

  <!-- Transformed Documents -->
  <div style="background:#e6f3e8; border-radius:12px; padding:16px;">
    <div style="font-weight:700; font-size:17px;">Transformed Documents</div>
    <div style="font-size:13px; color:#555;">Ready for embeddings and vector storage</div>
  </div>

</div>

## **3. Understanding the DocumentTransformer interface**

Now let's look at the actual Spring AI interface.

Spring AI defines `DocumentTransformer` conceptually as:

```
public interface DocumentTransformer
        extends Function<List<Document>, List<Document>> {

    default List<Document> transform(
            List<Document> documents) {

        return apply(documents);
    }
}
```

This is important!

Remember Java's `Function<T, R>` functional interface?

It accepts an input and produces an output.

Here:

- Input: `List<Document>`
- Output: `List<Document>`

Let's understand the two methods.

| Method        | Responsibility                                         |
| ------------- | ------------------------------------------------------ |
| `apply()`     | Performs the transformation.                           |
| `transform()` | A more descriptive method that delegates to `apply()`. |

Example:

```
List<Document> transformed =
        transformer.transform(documents);
```

Or:

```
List<Document> transformed =
        transformer.apply(documents);
```

Both approaches perform the transformation.

**Important:** A transformer doesn't have to change the number of documents. Some transformers modify each document's content or metadata, while others, such as text splitters, can turn one document into multiple documents.


## **4. Different Document Transformers in Spring AI**

Spring AI provides several implementations. Let's understand their purposes.

### **A. ContentFormatTransformer**

Its responsibility is to apply a content formatter to documents.

Imagine your extracted documents contain inconsistent formatting.

For example:

```
Document 1:
   Spring AI is powerful.


Document 2:
Spring Boot is useful.
```

A content formatter can help standardize how document content is formatted.

It is useful when you want consistent document formatting before further processing.

### **B. KeywordMetadataEnricher**

This is an interesting one!

Suppose you have a document:

```
Spring Boot simplifies Java
application development through
auto-configuration.
```

You want to automatically identify important keywords.

The transformer uses a ChatModel to extract keywords and adds them to document metadata.

Example metadata:

```
excerpt_keywords:
"Spring Boot, Java, Auto-configuration"
```

Why is this useful?

Because additional keywords can help with document organization and provide useful context for retrieval.

### **C. SummaryMetadataEnricher**

Suppose your document contains 20 paragraphs about Spring Security.

You want to generate a summary and attach it to the document as metadata.

This transformer can generate:

```
section_summary:
"Explains Spring Security,
authentication and authorization."
```

It can also generate summaries relating to previous and next documents.

This is particularly useful when documents belong to sequential chapters or sections.

### **D. TextSplitter**

A `TextSplitter` is an abstract class that implements `DocumentTransformer`.

Its job is to divide large documents into smaller documents.

One implementation is `TokenTextSplitter`.


## **5. How do transformers fit into the ETL pipeline?**

Now let's introduce an important architectural concept.

ETL stands for:

- **E — Extract:** Read data from a source.
- **T — Transform:** Prepare the extracted data.
- **L — Load:** Store the prepared data.

Spring AI provides three corresponding abstractions.

| ETL stage | Spring AI abstraction | Responsibility               |
| --------- | --------------------- | ---------------------------- |
| Extract   | `DocumentReader`      | Produces documents.          |
| Transform | `DocumentTransformer` | Processes documents.         |
| Load      | `DocumentWriter`      | Writes documents to storage. |

The `VectorStore` can act as a `DocumentWriter`.

## **Spring AI ETL Architecture**

**DocumentReader**

Extract

**DocumentTransformer**

Transform

**DocumentWriter / VectorStore**

Load

The really interesting part is that Spring AI allows us to connect these components using Java's functional interfaces.

For example:

```
vectorStore.write(
    transformer.transform(
        reader.read()
    )
);
```

Let's read this from the inside out:

1. `reader.read()` extracts documents.
2. `transformer.transform()` processes those documents.
3. `vectorStore.write()` stores the processed documents.

This is the foundation of document ingestion in Spring AI.


## **6. Practical Java implementation — KeywordMetadataEnricher**

Let's implement one actual Spring AI Document Transformer.

Our objective:

Take a document about Spring Boot, automatically extract five important keywords using Gemini, and add those keywords to its metadata.

### **Step 1 — Dependencies**

You already have the Gemini chat starter in your existing project.

We don't need another dependency for `KeywordMetadataEnricher` if the Spring AI core and chat model dependencies are already present.

### **Step 2 — Create KeywordEnrichmentService.java**

In IntelliJ IDEA, create:

`KeywordEnrichmentService.java`

```

package com.example.demo;

import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeywordEnrichmentService {

    private final ChatModel chatModel;

    public KeywordEnrichmentService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public List<Document> enrichDocuments(
            List<Document> documents) {

        // Create the transformer
        KeywordMetadataEnricher enricher =
                KeywordMetadataEnricher.builder(chatModel)
                        .keywordCount(5)
                        .build();

        // Transform the documents
        return enricher.transform(documents);
    }
}

```

### **Step 3 — Understand the code**

Let's break it down.

**A. ChatModel injection**

```
private final ChatModel chatModel;
```

Why do we need `ChatModel`?

Because extracting keywords requires an LLM to understand the document's content.

Spring AI uses the configured Gemini chat model for this task.

**B. Creating the transformer**

```
KeywordMetadataEnricher enricher =
        KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(5)
                .build();
```

Here:

- `builder(chatModel)` supplies the LLM.
- `keywordCount(5)` requests five keywords.
- `build()` creates the transformer.

**C. Transforming documents**

```
return enricher.transform(documents);
```

This processes the supplied documents and returns enriched documents.

The generated keywords are added to metadata under:

```
excerpt_keywords
```


### **Step 4 — Test the service**

Create a simple test runner:

```

package com.example.demo;

import org.springframework.ai.document.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class EnrichmentRunner implements CommandLineRunner {

    private final KeywordEnrichmentService service;

    public EnrichmentRunner(KeywordEnrichmentService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {

        Document document = new Document(
                "Spring Boot simplifies Java application development. "
                + "It provides auto-configuration, dependency injection "
                + "and embedded servers.",
                Map.of("source", "spring-boot-notes")
        );

        List<Document> enriched =
                service.enrichDocuments(List.of(document));

        for (Document doc : enriched) {

            System.out.println("Content: " + doc.getText());

            System.out.println(
                    "Keywords: "
                    + doc.getMetadata().get("excerpt_keywords")
            );
        }
    }
}

```

Expected output (illustrative):

```
Content: Spring Boot simplifies Java application development...

Keywords: Spring Boot, Java, Auto-configuration,
Dependency Injection, Embedded Servers
```

The actual keywords will depend on Gemini's response.

**Important real-world consideration**

`KeywordMetadataEnricher` makes an LLM call to generate keywords. Therefore, it introduces additional latency and model usage costs during ingestion.

You don't necessarily need to run it on every document. Use it when generated keyword metadata provides enough value to justify the additional processing.

## **7. How will we use Document Transformers in our major project?**

Let's connect everything to your AI Skill and Career Management Platform.

Suppose a university uploads a document containing information about backend development.

Our ingestion process could look like this:

**University Career Knowledge Ingestion**

**Backend-Roadmap.pdf**

**PagePdfDocumentReader**

Extracts PDF content

**Document Transformers**

Normalize content, generate useful keywords and prepare documents

**TokenTextSplitter**

Creates smaller chunks (Lesson 5.5)

**Gemini EmbeddingModel + PostgreSQL pgvector**

Generate and store document embeddings

This is how individual Spring AI components come together to prepare knowledge for a real RAG application.

Notice that the transformer stage is not necessarily one single component. You can chain several transformers depending on your requirements.

# **8. Lesson 5.4 — Final Revision**

Let's make sure you remember the important concepts.

| Concept                    | Responsibility                               |
| -------------------------- | -------------------------------------------- |
| `DocumentTransformer`      | Transforms a list of documents.              |
| `transform()`              | Convenient method to execute transformation. |
| `apply()`                  | Performs the actual transformation.          |
| `ContentFormatTransformer` | Standardizes content formatting.             |
| `KeywordMetadataEnricher`  | Generates keywords and adds metadata.        |
| `SummaryMetadataEnricher`  | Generates summaries and adds metadata.       |
| `TextSplitter`             | Abstract class for splitting documents.      |
| `TokenTextSplitter`        | Splits text based on token count.            |

### **Five important things to remember**

1. A transformer receives `List<Document>` and returns `List<Document>`.
2. Transformers can modify content, enrich metadata, or change the number of documents.
3. Some transformers use an LLM, while others don't.
4. Transformers are part of the Transform stage in ETL.
5. `VectorStore` can act as the DocumentWriter in the Load stage.
