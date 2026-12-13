# **4.19 — Chunking Fundamentals**

**Learning roadmap**

In progress

1. 4.19.1 — What is document chunking?
2. 4.19.2 — Why can't we always embed an entire document?
3. 4.19.3 — Fixed-size chunking
4. 4.19.4 — Overlapping chunks
5. 4.19.5 — Chunk size and overlap
6. 4.19.6 — How chunking affects retrieval quality
7. 4.19.7 — Spring AI document readers and token-based splitting

## **4.19.1 — What is Document Chunking?**

First, let's understand the word *chunk*.

A chunk simply means a small piece or portion of something.

In AI applications, **document chunking is the process of splitting a large document into smaller, manageable pieces of text.**

Let's understand with an example.

Suppose we have this document:

```
**Java Programming Guide**

Java is a high-level, object-oriented programming language.

Java supports inheritance, polymorphism, encapsulation, and abstraction.

Spring Boot simplifies the development of Java backend applications.

REST APIs allow applications to communicate over HTTP.

PostgreSQL is a relational database management system.
```

Instead of embedding the entire document as one piece, we divide it into smaller chunks.

<img src="./PartD_Images/Phase4.19_Fig1.PNG" alt="Phase4.19 Fig1"/>

Now we have four smaller chunks instead of one large document.

Each chunk can be converted into its own embedding and stored in our vector database.

### **How does this work with Spring AI?**

Remember our `Document` class?

We previously created a document like this:

```
Document document = new Document(
    "Spring Boot is a Java framework...",
    Map.of("category", "backend")
);
```

After chunking, we can have multiple `Document` objects:

```
List<Document> chunks = List.of(
    new Document("Java is a high-level programming language."),
    new Document("Java supports inheritance and polymorphism."),
    new Document("Spring Boot simplifies backend development.")
);

vectorStore.add(chunks);
```

Spring AI's vector store can generate embeddings for these documents and store them.

**Important:** Chunking happens before embedding and storage. A vector store does not automatically mean that your original large document has been intelligently chunked.

## **4.19.2 — Why Can't We Always Embed an Entire Document?**

There are several important reasons.

### **Reason 1: Embedding model token limits**

Embedding models have a maximum input token limit.

For example, imagine an embedding model accepts at most 8,000 tokens.

If we try to send a document containing 30,000 tokens, we may exceed the model's input limit.

The request could fail or require preprocessing.

Chunking solves this problem by dividing the document into smaller pieces.

<img src="./PartD_Images/Phase4.19_Fig2.PNG" alt="Phase4.19 Fig2"/>

These numbers are illustrative, not a specification for your Gemini embedding model.

### **Reason 2: Better semantic retrieval**

Imagine a student asks:

"How does Java support inheritance?"

If we embedded an entire 100-page Java textbook as one document, its embedding would represent the overall content of that large document.

It might contain information about:

- Inheritance
- Polymorphism
- Exception handling
- Collections
- Multithreading
- JDBC

Retrieving that one large document doesn't necessarily give us the most focused information about inheritance.

Instead, we can create a separate chunk about inheritance.

This allows the vector database to retrieve more focused information.

### **Reason 3: Reduced irrelevant information**

Suppose the student asks:

"How does Spring Boot connect to PostgreSQL?"

We ideally want the relevant chunk, rather than an entire textbook containing hundreds of unrelated topics.

Smaller, meaningful chunks help reduce irrelevant context passed to the LLM.

### **Reason 4: Better context management**

LLMs have context-window limits.

If we retrieve huge documents and send them to an LLM, we consume more tokens and potentially increase processing costs and latency.

Chunking allows us to retrieve only the information needed.

## **4.19.3 — Fixed-Size Chunking**

Now let's understand our first chunking technique.

**Fixed-size chunking** means dividing a document into chunks of a predefined size.

For example, suppose we configure:

- Chunk size = 100 characters.
- Overlap = 0 characters.

The document is divided into consecutive 100-character pieces.

<img src="./PartD_Images/Phase4.19_Fig3.PNG" alt="Phase4.19 Fig3">

### **Advantages**

1. Easy to implement.
2. Predictable chunk sizes.
3. Helps manage embedding model input limits.
4. Works well for large collections of text.

### **Disadvantages**

Imagine this sentence:

```
Spring Boot provides auto-configuration,
which simplifies application development.
```

Suppose our chunk boundary splits it like this:

**Chunk 1**

```
Spring Boot provides auto-configuration,
which simplifies
```

**Chunk 2**

```
application development.
```

The second chunk has lost some context.

This is one of the problems with fixed-size chunking: it can split sentences or paragraphs at inappropriate positions.

We can improve this using overlapping chunks.

## **4.19.4 — Overlapping Chunks**

**Overlapping chunking** means allowing a portion of one chunk to appear again in the next chunk.

Why do we need this?

Because important information can exist at the boundary between two chunks.

Let's understand with an example.

Suppose we have:

- Chunk size = 100 characters.
- Chunk overlap = 20 characters.

<img src="./PartD_Images/Phase4.19_Fig4.PNG" alt="Phase4.19 Fig4">

Notice that the second chunk repeats some text from the first chunk.

This helps preserve context around chunk boundaries.

### **Advantages of overlapping**

- Reduces the risk of losing important context.
- Helps retrieve information that crosses chunk boundaries.
- Can improve semantic search quality.

### **Disadvantages**

- Increases the number of tokens processed.
- Requires additional embedding storage.
- May produce duplicate or highly similar search results.

**Important:** More overlap does not automatically mean better retrieval. We need to choose it carefully.

## **4.19.5 — Chunk Size and Overlap**

Two important parameters control chunking:

| Parameter     | Meaning                                            |
| ------------- | -------------------------------------------------- |
| Chunk size    | Maximum size of an individual chunk                |
| Chunk overlap | Amount of text repeated between consecutive chunks |

Let's understand using a numerical example.

Suppose:

```
Chunk size = 500 tokens
Overlap = 100 tokens
```

Then the next chunk begins 400 tokens after the previous chunk's starting position.

<img src="./PartD_Images/Phase4.19_Fig5.PNG" alt="Phase4.19 Fig5"/>

### **What happens when chunk size is too large?**

- Chunks contain too much information.
- Retrieval can become less focused.
- More irrelevant context may reach the LLM.

### **What happens when chunk size is too small?**

- Context can become fragmented.
- Important relationships between sentences may be lost.
- The database may contain many more embeddings.

### **What happens when overlap is too large?**

- Duplicate content increases.
- Storage and embedding costs increase.
- Search results may contain repeated information.

### **Recommended starting point**

For an ordinary text-based RAG application, you could experiment with:

| Parameter  | Starting value |
| ---------- | -------------- |
| Chunk size | 500 tokens     |
| Overlap    | 50–100 tokens  |

These are experimental starting points, not universal best settings. The right values depend on your documents, embedding model, and retrieval tasks.

## **4.19.6 — How Chunking Affects Retrieval Quality**

This is where everything comes together.

Imagine our vector database contains 5,000 chunks from Java programming books.

A student asks:

"What is the difference between method overloading and method overriding?"

Let's compare three different chunking strategies.

**Scenario A: Very large chunks**

One chunk contains information about inheritance, polymorphism, overloading, overriding, constructors, and interfaces.

Potential problem

The retrieved result contains lots of unrelated information.

**Scenario B: Very small chunks**

Chunk 1: Method overloading means...

Chunk 2: Defining multiple methods...

Chunk 3: With different parameters...

Potential problem

The explanation may be fragmented across several chunks.

**Scenario C: Meaningful chunks**

**Chunk 1: Method overloading**

Method overloading allows a class to define multiple methods with the same name but different parameter lists.

**Chunk 2: Method overriding**

Method overriding allows a subclass to provide its own implementation of a method inherited from its superclass.

Better starting approach

Each chunk contains a meaningful explanation that can be retrieved independently.

### **Important lessons**

Chunking quality affects:

1. **Retrieval accuracy:** Whether the correct information is retrieved.
2. **Context preservation:** Whether the retrieved information makes sense independently.
3. **Token consumption:** How much information we send to the LLM.
4. **Response quality:** Whether the LLM receives sufficient relevant information to answer.

One important principle:

**Garbage in, garbage out.**

Even if we use an excellent embedding model and vector database, poorly prepared chunks can produce poor RAG results.

## **4.19.7 — Spring AI Document Readers and Token-Based Splitting**

Now let's connect everything with actual Spring AI code.

Spring AI provides an ETL (Extract, Transform, Load) pipeline for preparing documents for vector databases.

### **A. Understanding the ETL pipeline**

ETL consists of three stages.



**Extract**

Read documents from sources such as PDF, text files, and other supported formats.

Main abstraction: `DocumentReader`



**Transform**

Split large documents into smaller chunks and prepare them for embedding.

Main abstraction: `DocumentTransformer`



**Load**

Generate embeddings and store documents in the vector database.

Main abstraction: `DocumentWriter` (implemented by `VectorStore`)

For our application:

| Stage     | Spring AI component                   |
| --------- | ------------------------------------- |
| Extract   | `TextReader`, `PagePdfDocumentReader` |
| Transform | `TokenTextSplitter`                   |
| Load      | `VectorStore`                         |

Spring AI's official documentation describes this ETL pipeline and its components.


### **B. What is DocumentReader?**

`DocumentReader` is an abstraction responsible for reading documents from different sources and converting them into Spring AI `Document` objects.

For example:

- `TextReader` reads plain text files.
- `PagePdfDocumentReader` reads PDF documents page by page.
- `TikaDocumentReader` extracts content from supported document formats using Apache Tika.

The output is a collection of `Document` objects that we can process further.

### **C. What is TokenTextSplitter?**

This is the most important Spring AI class for today's practical lesson.

`TokenTextSplitter` divides large documents into smaller chunks based on token count.

Example:

```
TokenTextSplitter splitter =
        TokenTextSplitter.builder()
                .withChunkSize(500)
                .withChunkOverlap(80)
                .build();
```

Let's understand these methods:

| Method                 | Purpose                                  |
| ---------------------- | ---------------------------------------- |
| `builder()`            | Creates the splitter builder             |
| `withChunkSize(500)`   | Sets the target chunk size to 500 tokens |
| `withChunkOverlap(80)` | Repeats up to 80 tokens between chunks   |
| `build()`              | Creates the configured splitter          |

In Spring AI 2.0, the builder is the recommended construction approach.

**One important technical detail:** `TokenTextSplitter` uses its configured tokenizer encoding (CL100K_BASE by default in the documented implementation). Its token counts are not guaranteed to match Gemini's tokenizer exactly. Always leave room for the embedding model's actual input limits.

### **D. Practical Java example**

Let's create a simple example that splits a document.

```
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.util.List;
import java.util.Map;

public class ChunkingExample {

    public static void main(String[] args) {

        // Step 1: Create original document
        Document document = new Document(
                """
                Java is a high-level programming language.
                Java supports inheritance and polymorphism.
                Spring Boot simplifies backend development.
                PostgreSQL is a relational database.
                """
        );

        // Step 2: Create TokenTextSplitter
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(20)
                        .withChunkOverlap(5)
                        .build();

        // Step 3: Split document
        List<Document> chunks =
                splitter.apply(List.of(document));

        // Step 4: Display generated chunks
        for (int i = 0; i < chunks.size(); i++) {

            System.out.println("Chunk " + (i + 1));

            System.out.println(
                    chunks.get(i).getText()
            );

            System.out.println("------------------");
        }
    }
}
```

This is a simple demonstration of the splitting process. The exact number and boundaries of chunks depend on tokenization and sentence boundaries.

Let's understand the execution step by step.

**Step 1: Create the original Document**

```
Document document = new Document("...");
```

We create one large document containing our text.

**Step 2: Configure TokenTextSplitter**

```
TokenTextSplitter splitter =
        TokenTextSplitter.builder()
                .withChunkSize(20)
                .withChunkOverlap(5)
                .build();
```

We configure:

- Maximum target chunk size: 20 tokens.
- Overlap: 5 tokens.

These small values are only for demonstration.

**Step 3: Split the document**

```
List<Document> chunks =
        splitter.apply(List.of(document));
```

This is the actual chunking operation.

Notice that `apply()` accepts a list of documents and returns a list of smaller documents.

**Step 4: Display the chunks**

```
for (int i = 0; i < chunks.size(); i++) {
    System.out.println(chunks.get(i).getText());
}
```

We iterate over the generated chunks and display their content.

### **E. How do we store these chunks in our vector database?**

Remember our existing PostgreSQL + pgvector setup?

We can directly pass the resulting chunks to our existing `VectorStore`.

```
List<Document> chunks =
        splitter.apply(List.of(document));

// Store all chunks
vectorStore.add(chunks);
```

What happens internally?

1. `TokenTextSplitter` generates smaller documents.
2. `vectorStore.add()` receives those documents.
3. Spring AI generates an embedding for each chunk using the configured embedding model.
4. The resulting document content, embeddings, and metadata are stored in PostgreSQL.

This is the foundation of the document ingestion stage of RAG.


### **F. Combining DocumentReader + TokenTextSplitter + VectorStore**

Let's see how these components work together in an actual ingestion service.

Suppose we have a text file named `java-guide.txt` inside `src/main/resources`.

```
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final Resource resource;

    public DocumentIngestionService(
            VectorStore vectorStore,
            @Value("classpath:java-guide.txt")
            Resource resource) {

        this.vectorStore = vectorStore;
        this.resource = resource;
    }

    public void ingestDocument() {

        // 1. Extract
        TextReader reader = new TextReader(resource);

        List<Document> documents = reader.read();

        // 2. Transform
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(500)
                        .withChunkOverlap(80)
                        .build();

        List<Document> chunks =
                splitter.apply(documents);

        // 3. Load
        vectorStore.add(chunks);

        System.out.println(
                "Successfully stored " +
                chunks.size() + " chunks!"
        );
    }
}
```

Let's understand the complete execution:

1. **TextReader**

   Reads `java-guide.txt` and creates a document.
2. **TokenTextSplitter**

   Divides the document into smaller chunks of approximately 500 tokens with 80-token overlap.
3. **VectorStore**

   Sends the chunks for embedding generation and stores them in PostgreSQL.

The `TextReader` example reads the entire text file into a document first. For very large files, consider the reader's memory usage and input limits.


**Important practical note:** The `TokenTextSplitter` example uses a small or moderate text document. When we eventually implement PDF ingestion for our Career Management Platform, we'll choose the appropriate PDF reader and add source metadata such as filename, page number, and document owner.

# **4.19 — Complete Revision**

Let's summarize everything.

| Topic                | What you learned                               |
| -------------------- | ---------------------------------------------- |
| Document chunking    | Dividing large documents into smaller pieces   |
| Fixed-size chunking  | Dividing using a predefined size               |
| Overlapping chunking | Repeating text between consecutive chunks      |
| Chunk size           | Maximum target size of a chunk                 |
| Chunk overlap        | Repeated content between chunks                |
| Retrieval quality    | Depends heavily on meaningful chunk boundaries |
| `DocumentReader`     | Extracts documents                             |
| `TokenTextSplitter`  | Splits documents by token count                |
| `VectorStore`        | Stores the resulting documents and embeddings  |
| ETL                  | Extract → Transform → Load                     |

## **Important distinction to remember**

**Document ingestion pipeline**

Original document → Chunks → Embeddings → Vector database

**Semantic search pipeline**

User query → Query embedding → Similarity search → Relevant chunks

These are two different processes that work together to implement RAG.
