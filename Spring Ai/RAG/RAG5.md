### **1. What is text splitting and chunking?**

Imagine a student uploads a 100-page PDF containing Java and Spring Boot notes.

Should we convert the entire PDF into one embedding and store it as a single vector?

Usually, no. That creates several problems:

- A large document may exceed the embedding model's input limit.
- A single embedding may represent too many different topics.
- When a user asks a question about dependency injection, retrieving the entire PDF is unnecessary.
- The LLM may receive too much irrelevant context.

**The solution is chunking:** divide a large document into smaller, meaningful pieces called *chunks*.

<img src="./RAG_Images/RAG5_Fig1.PNG" alt="RAG5 Fig1"/>

For example, suppose our document contains:

```
Spring Boot is a Java framework.
It simplifies application development.

Dependency Injection is a design pattern.
Spring manages objects using its IoC container.

Spring Boot supports REST APIs.
Developers can create endpoints using @RestController.
```

We might split it into three chunks:

| Chunk   | Content                                                                                   |
| ------- | ----------------------------------------------------------------------------------------- |
| Chunk 1 | Spring Boot is a Java framework. It simplifies application development.                   |
| Chunk 2 | Dependency Injection is a design pattern. Spring manages objects using its IoC container. |
| Chunk 3 | Spring Boot supports REST APIs. Developers can create endpoints using `@RestController`.  |

Each chunk can now be embedded and stored separately in the vector database.

### **2. Why is chunking important in RAG?**

Think about what happens when a student asks:

> "What is Dependency Injection in Spring?"

If we stored the entire 100-page PDF as one vector, the retrieved result could contain information about Java, databases, REST APIs, and many unrelated topics.

But if we stored smaller chunks, the vector search can retrieve the specific chunk explaining Dependency Injection.

The benefits are:

1. **Better retrieval:** Find the relevant part of a document.
2. **Less irrelevant context:** Send useful information to Gemini instead of entire documents.
3. **Token-limit management:** Keep text within model input limits.
4. **Better context organization:** Store individual chunks with their own metadata.

### **3. Chunk size — how large should each chunk be?**

Chunk size determines the target number of tokens in each chunk.

For example, suppose we have 1,000 tokens of text:

<img src="./RAG_Images/RAG5_Fig2.PNG" alt="RAG5 Fig2"/>

| Smaller chunks                 | Larger chunks                     |
| ------------------------------ | --------------------------------- |
| More precise retrieval         | More surrounding context          |
| Less unrelated information     | May contain unrelated information |
| May separate related sentences | May combine multiple topics       |
| More vectors to store          | Fewer vectors to store            |

**Important:** There is no universally perfect chunk size. It depends on your documents, questions, embedding model, and retrieval results.

For Spring AI's `TokenTextSplitter`, the documented default target chunk size is **800 tokens**.


### **4. What is a token?**

A token is a piece of text processed by a language model. It can be a whole word, part of a word, punctuation, or another text unit.

For example:

```
Spring AI is powerful!
```

A tokenizer might divide this into several tokens. The exact result depends on the tokenizer.

So remember:

- Characters are not tokens.
- Words are not always tokens.
- Chunk size in `TokenTextSplitter` is measured in tokens, not characters.

### **5. What is chunk overlap?**

Now let's understand a very important problem.

Suppose a document contains:

```
Spring Boot provides dependency injection.
It manages objects using the IoC container.
The IoC container creates and manages beans.
```

Imagine we split it exactly at this boundary:

**Chunk 1**

```
Spring Boot provides dependency injection.
It manages objects using the IoC container.
```

**Chunk 2**

```
The IoC container creates and manages beans.
```

If a question asks how the IoC container manages objects, the relevant explanation may be spread across the boundary.

Chunk overlap helps preserve context by repeating some text from the previous chunk.

**Illustration: 100-token chunks with 20-token overlap**

**Chunk 1:** Tokens 1–100

**Chunk 2:** Tokens 81–180

**Chunk 3:** Tokens 161–260

Tokens 81–100 are shared between chunks 1 and 2; tokens 161–180 are shared between chunks 2 and 3.

**Why use overlap?**

- Preserves context near chunk boundaries.
- Reduces the chance of splitting related information apart.
- Can improve retrieval when a question depends on information spanning a boundary.

But overlap also has a cost: repeated text means more embedding operations and more vector storage.

**Version-specific note for your project:** In Spring AI 2.0.1, the `TokenTextSplitter.Builder` API does not expose a `withChunkOverlap()` method. That option appears in newer 2.1 documentation, so don't copy it into your 2.0.1 code. We'll distinguish the concept from the API actually available in your version.


### **6. Meet&#x20;**`TokenTextSplitter`**&#x20;in Spring AI**

Spring AI provides `TokenTextSplitter`, a built-in implementation of the abstract `TextSplitter` class.

Its responsibility is to:

1. Receive a list of `Document` objects.
2. Split each document's content into smaller chunks based on token count.
3. Create new `Document` objects for those chunks.
4. Preserve the original document's metadata in the resulting chunks.

It implements `DocumentTransformer`, which means we can use its `apply()` or `transform()` method, just like we learned in Lesson 5.4.

#### **Important configuration parameters**

Let's understand the builder methods available in Spring AI 2.0.1.

| Parameter                      | Purpose                                                                    |
| ------------------------------ | -------------------------------------------------------------------------- |
| `withChunkSize(800)`           | Target number of tokens per chunk.                                         |
| `withMinChunkSizeChars(350)`   | Character threshold used when looking for a suitable punctuation boundary. |
| `withMinChunkLengthToEmbed(5)` | Discard chunks that are too short to be useful.                            |
| `withMaxNumChunks(10000)`      | Maximum chunks generated from a document.                                  |
| `withKeepSeparator(true)`      | Keep separators such as newlines in the resulting chunks.                  |
| `withPunctuationMarks(...)`    | Specify punctuation characters used as splitting boundaries.               |
| `withEncodingType(...)`        | Choose the tokenizer encoding.                                             |

These are the actual builder options documented for version 2.0.1.

A useful distinction:

- `chunkSize` is measured in **tokens**.
- `minChunkSizeChars` and `minChunkLengthToEmbed` are measured in **characters**.

### **7. Practical Java example — split a document**

Let's implement a small experiment in your Spring Boot project using Java 21, Spring AI 2.0.1, Maven, and IntelliJ IDEA.

We will create one document, split it into chunks, and print the results.

**Step 1 — Create&#x20;**`DocumentChunkingDemo.java`

```

package com.example.demo;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Map;

@SpringBootApplication
public class DocumentChunkingDemo {

    public static void main(String[] args) {
        SpringApplication.run(DocumentChunkingDemo.class, args);
    }

    @Bean
    CommandLineRunner run() {

        return args -> {

            // 1. Original document
            String content = """
                    Spring Boot is a Java framework.
                    It simplifies application development.

                    Dependency Injection is a design pattern.
                    Spring manages objects using its IoC container.

                    Spring Boot supports REST APIs.
                    Developers can create endpoints using RestController.

                    Spring Data JPA simplifies database operations.
                    It provides repository interfaces for database access.
                    """;

            Document document = new Document(
                    content,
                    Map.of("source", "spring-boot-notes.pdf",
                           "category", "backend")
            );

            // 2. Create the text splitter
            TokenTextSplitter splitter =
                    TokenTextSplitter.builder()
                            .withChunkSize(100)
                            .withMinChunkSizeChars(50)
                            .withMinChunkLengthToEmbed(10)
                            .withMaxNumChunks(100)
                            .withKeepSeparator(true)
                            .build();

            // 3. Split the document
            List<Document> chunks =
                    splitter.apply(List.of(document));

            // 4. Display the chunks
            System.out.println("Total chunks: " + chunks.size());

            for (int i = 0; i < chunks.size(); i++) {

                Document chunk = chunks.get(i);

                System.out.println("\nCHUNK " + (i + 1));
                System.out.println("--------------------");

                System.out.println(chunk.getContent());

                System.out.println("Metadata: "
                        + chunk.getMetadata());
            }
        };
    }
}

```

**Step 2 — Understand the important code**

**A. Creating the original document**

```
Document document = new Document(
    content,
    Map.of("source", "spring-boot-notes.pdf",
           "category", "backend")
);
```

We create one document containing all our text.

We also attach metadata:

- `source`: where the document came from.
- `category`: the document's category.

**B. Creating the splitter**

```
TokenTextSplitter splitter =
    TokenTextSplitter.builder()
        .withChunkSize(100)
        .withMinChunkSizeChars(50)
        .withMinChunkLengthToEmbed(10)
        .withMaxNumChunks(100)
        .withKeepSeparator(true)
        .build();
```

Here:

- `withChunkSize(100)` sets the target chunk size to 100 tokens.
- `withMinChunkSizeChars(50)` configures the punctuation-boundary threshold.
- `withMinChunkLengthToEmbed(10)` avoids retaining extremely short chunks.
- `withMaxNumChunks(100)` limits the number of chunks.
- `withKeepSeparator(true)` retains separators.

These are demonstration settings, not universal production recommendations.

**C. Performing the splitting**

```
List<Document> chunks =
        splitter.apply(List.of(document));
```

This is the most important line.

Before splitting:

```
1 Document
```

After splitting:

```
1 Document
   |
   v
TokenTextSplitter
   |
   +---- Chunk 1
   +---- Chunk 2
   +---- Chunk 3
   +---- ...
```

The exact number of chunks depends on the content and splitting configuration.

**D. Reading the resulting metadata**

```
System.out.println(chunk.getMetadata());
```

Spring AI preserves the original document metadata in the generated chunks. This is important because later we can identify the source PDF and filter documents by category.


### **8. How chunking fits into our complete RAG pipeline**

Let's connect this to what we've already learned.

<img src="./RAG_Images/RAG5_Fig3.PNG" alt="RAG5 Fig3"/>

For your AI Skill and Career Management Platform, imagine uploading a large Spring Boot learning guide. Chunking allows the platform to retrieve only the sections relevant to a student's question instead of retrieving the entire guide.

That is why chunking is a core part of practically every document-based RAG ingestion pipeline.

### **9. Practical chunking guidelines**

When designing a production RAG application, keep these principles in mind:

| Situation                               | What to consider                         |
| --------------------------------------- | ---------------------------------------- |
| Large technical documents               | Keep related explanations together.      |
| Small documents                         | Avoid unnecessarily splitting them.      |
| Documents with headings                 | Preserve heading context where possible. |
| Questions requiring multiple paragraphs | Consider larger chunks or overlap.       |
| Repeated or irrelevant content          | Avoid embedding unnecessary text.        |

One important point: **chunking quality directly affects retrieval quality.** Even an excellent embedding model cannot reliably retrieve useful information if the original document was split poorly.
