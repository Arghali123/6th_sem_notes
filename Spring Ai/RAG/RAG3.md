# **5.3 — Document Readers in Spring AI**


## **1. What is a Document Reader?**

A `DocumentReader` is a Spring AI abstraction responsible for reading data from different sources and converting that data into a collection of Spring AI `Document` objects.

Think about a normal Java application.

Suppose you want to read a text file. You might use:

```
Files.readString(path);
```

But in an AI application, we want more than just a Java `String`.

We want the extracted content in a standard structure that Spring AI can process further.

That's why Spring AI provides `DocumentReader`.

### **Understanding its interface**

Conceptually, the interface looks like this:

```
public interface DocumentReader
        extends Supplier<List<Document>> {

    default List<Document> read() {
        return get();
    }
}
```

Let's understand it:

| Component        | Meaning                                      |
| ---------------- | -------------------------------------------- |
| `DocumentReader` | Reads external content.                      |
| `Supplier`       | Supplies data when requested.                |
| `List<Document>` | Returns multiple Document objects.           |
| `read()`         | Convenient method for reading documents.     |
| `get()`          | Underlying method that performs the reading. |

**Important:** `read()` delegates to `get()`. Both give you a `List<Document>`. You can use either method.

This is part of Spring AI's document ETL architecture.


## **2. Understanding the Document object**

Before learning different readers, understand what they produce.

A Spring AI `Document` represents a piece of content that can be processed by the RAG pipeline.

It contains three important things:

1. ID — identifies the document.
2. Text — contains the extracted content.
3. Metadata — contains additional information about the content.

For example:

```
Document document = new Document(
    "Dependency Injection is a design pattern.",
    Map.of(
        "source", "spring-boot-notes.pdf",
        "category", "spring-boot"
    )
);
```

Conceptually:

**Spring AI Document**

ID

`document-123`

TEXT CONTENT

Dependency Injection is a design pattern.

METADATA

`source = spring-boot-notes.pdf`

`category = spring-boot`

Notice that the reader does not necessarily generate embeddings or store anything in PostgreSQL.

Its responsibility is to extract and represent the content.

We'll study metadata in detail in Lesson 5.6.

## **3. Different Document Readers in Spring AI**

Spring AI supports different readers depending on the source format.

Let's look at the most important ones.


**1. PagePdfDocumentReader**

Reads PDF documents using Apache PDFBox and creates `Document` objects from PDF pages.

Best when you want page-level information.

**2. TikaDocumentReader**

Uses Apache Tika to extract text from formats including PDF, DOC, DOCX, PPT, PPTX and HTML.

Best when you need a general-purpose reader for multiple file formats.

**3. JsoupDocumentReader**

Extracts content from HTML using JSoup.

Useful for website content ingestion.


**4. TextReader**

Reads plain `.txt` files and converts their contents into a `Document`.

Useful for simple text-based knowledge sources.

There is also `ParagraphPdfDocumentReader`, which uses PDF catalog information, such as a table of contents, to create paragraph-based documents. Not every PDF contains the required catalog information.


**Which readers should you focus on?**

For our major project, prioritize:

- `PagePdfDocumentReader`
- `TikaDocumentReader`
- `JsoupDocumentReader`
- `TextReader`

Let's implement the PDF reader first.

## **4. Practical implementation — PagePdfDocumentReader**

Practical example

Our objective is simple:

We will read a PDF file and print its extracted content in the IntelliJ console.

### **Step 1 — Add Maven dependency**

Open your existing project's `pom.xml`.

Add:

```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
</dependency>
```

This dependency provides `PagePdfDocumentReader` and uses Apache PDFBox for PDF processing.

Since your project already uses the Spring AI 2.0.1 BOM, you don't need to specify the version separately.


### **Step 2 — Create a PDF file**

In IntelliJ IDEA:

1. Open `src/main/resources`.
2. Create a directory named `documents`.
3. Place a PDF inside it.

Your structure should look like this:
        
**src**

**main**

**resources**

**documents**

`spring-ai-notes.pdf`

You can use any PDF containing selectable text.

### **Step 3 — Create PdfReadingRunner.java**

Create a Java class in your application package.

```

package com.example.demo;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PdfReadingRunner implements CommandLineRunner {

    private final Resource pdfResource;

    public PdfReadingRunner(
            @Value("classpath:/documents/spring-ai-notes.pdf")
            Resource pdfResource) {

        this.pdfResource = pdfResource;
    }

    @Override
    public void run(String... args) {

        // Create PDF reader
        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(
                        pdfResource,
                        PdfDocumentReaderConfig.builder()
                                .withPagesPerDocument(1)
                                .build()
                );

        // Read PDF
        List<Document> documents = reader.read();

        System.out.println("Total documents: " + documents.size());

        // Print extracted content
        for (Document document : documents) {

            System.out.println("----------------------");

            System.out.println(document.getText());

            System.out.println("Metadata: "
                    + document.getMetadata());
        }
    }
}

```

### **Step 4 — Understand the code**

Let's understand the important parts.

**A. Resource**

```
private final Resource pdfResource;
```

Spring's `Resource` abstraction represents our PDF file.

It allows Spring to access files from different locations, such as the classpath or filesystem.

**B. @Value**

```
@Value("classpath:/documents/spring-ai-notes.pdf")
```

This tells Spring to locate the PDF inside the application's classpath resources.

**C. PagePdfDocumentReader**

```
PagePdfDocumentReader reader =
    new PagePdfDocumentReader(
        pdfResource,
        PdfDocumentReaderConfig.builder()
            .withPagesPerDocument(1)
            .build()
    );
```

Here we're creating a PDF reader.

The configuration:

```
.withPagesPerDocument(1)
```

means each PDF page becomes one Spring AI `Document`.

For example, if your PDF has five pages, the reader normally returns five documents.

You can also configure multiple pages per document.

**D. Reading the PDF**

```
List<Document> documents = reader.read();
```

This is where the actual extraction happens.

The result is a list of Spring AI documents.

**E. Printing the extracted text**

```
document.getText();
```

Returns the extracted text from that particular document.

And:

```
document.getMetadata();
```

Returns its associated metadata.

The PDF reader also tracks page-number and source-file metadata.

### **Step 5 — Run the application**

Start your Spring Boot application from IntelliJ IDEA.

Expected output (illustrative):

```
Total documents: 3

----------------------
Spring Boot is built on top
of the Spring Framework.

Metadata: {source=..., page_number=...}

----------------------
Dependency Injection is a
design pattern in Spring.

Metadata: {source=..., page_number=...}

----------------------
Spring Beans are managed
by the IoC container.

Metadata: {source=..., page_number=...}
```

Your actual extracted content and metadata will depend on your PDF.

PDF reading implementation complete

## **5. Understanding TikaDocumentReader**

Now suppose your application receives multiple file formats:

- PDF
- DOCX
- PPTX
- HTML

Do you need to implement a separate reader for every format?

Not necessarily!

Apache Tika is designed to detect and extract content from many document formats.

Spring AI integrates it through `TikaDocumentReader`.

### **Maven dependency**

```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-tika-document-reader</artifactId>
</dependency>
```

### **Example implementation**

```

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.Resource;

import java.util.List;

public class TikaReaderExample {

    public static void readDocument(Resource resource) {

        TikaDocumentReader reader =
                new TikaDocumentReader(resource);

        List<Document> documents = reader.read();

        for (Document document : documents) {

            System.out.println(document.getText());

            System.out.println(document.getMetadata());
        }
    }
}

```

Here:

```
new TikaDocumentReader(resource);
```

creates a general-purpose document reader.

And:

```
reader.read();
```

extracts the document content into Spring AI `Document` objects.

Tika's standard reader returns extracted text without specialized PDF page-based organization. Use `PagePdfDocumentReader` when page-level PDF documents are important.


## **6. PagePdfDocumentReader vs TikaDocumentReader**

This is an important comparison.

| Feature                  | PagePdfDocumentReader   | TikaDocumentReader        |
| ------------------------ | ----------------------- | ------------------------- |
| PDF                      | Yes                     | Yes                       |
| DOCX                     | No                      | Yes                       |
| PPTX                     | No                      | Yes                       |
| HTML                     | No                      | Yes                       |
| Page-level PDF documents | Yes                     | Not its purpose           |
| Technology               | Apache PDFBox           | Apache Tika               |
| Best use                 | PDF-specific processing | Multiple document formats |

**My recommendation for our project:** Use `PagePdfDocumentReader` when we need page-aware PDF ingestion. Use `TikaDocumentReader` when we want to support multiple file formats.

One practical limitation: ordinary text extraction cannot magically read text from a scanned image-only PDF. Such documents need OCR processing before their content can be used effectively in RAG.

## **7. Other useful readers**

Two more readers worth knowing:

**A. TextReader**

For reading plain text files:

```
import org.springframework.ai.reader.TextReader;
import org.springframework.core.io.Resource;

TextReader reader = new TextReader(resource);

List<Document> documents = reader.read();
```

It reads the text file into a `Document`. By default, it reads the entire file into one document.

**B. JsoupDocumentReader**

For extracting text from HTML:

```
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.core.io.Resource;

JsoupDocumentReader reader =
        new JsoupDocumentReader(resource);

List<Document> documents = reader.read();
```

It uses JSoup to parse HTML and extract useful text.

This will become particularly useful when we implement RAG with websites in Lesson 5.11.


**Security note:** Never blindly allow users to supply arbitrary URLs or filesystem paths to document readers. Validate sources, restrict file access, and enforce upload-size limits.

# **8. Lesson 5.3 — Final Revision**

Let's summarize what you've learned.

| Concept                      | What you learned                                |
| ---------------------------- | ----------------------------------------------- |
| `DocumentReader`             | Reads external content.                         |
| `Document`                   | Represents extracted content and metadata.      |
| `PagePdfDocumentReader`      | Reads PDF pages.                                |
| `ParagraphPdfDocumentReader` | Reads PDF paragraphs using catalog information. |
| `TikaDocumentReader`         | Reads multiple document formats.                |
| `TextReader`                 | Reads plain text files.                         |
| `JsoupDocumentReader`        | Reads HTML content.                             |
| `read()`                     | Returns a list of documents.                    |

The most important distinction:

**Document Reader ≠ Document Splitter ≠ EmbeddingModel**

- Reader extracts content.
- Splitter divides content into chunks.
- EmbeddingModel converts text into vectors.


