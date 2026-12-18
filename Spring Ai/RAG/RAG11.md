# **5.11 — RAG with PDFs and Websites**

So far, we've built a RAG pipeline using a simple `.txt` document. But real applications rarely store all their knowledge in plain text files.

Imagine your AI Skill and Career Management Platform needs to answer questions using:

- PDF career guides.
- Java and Spring Boot documentation websites.
- Uploaded student learning materials.
- Technical articles and tutorials.

How can Spring AI read these different sources and make their content searchable?

That's exactly what we'll learn!

## **1. RAG with PDF documents**

### **Why do we need a PDF reader?**

Suppose a student uploads a 50-page PDF named `java-career-guide.pdf`.

A PDF is not directly useful to Gemini as a searchable knowledge base. We first need to extract its text.

Spring AI provides two specialized PDF readers:


**1. PagePdfDocumentReader**

Reads a PDF and creates Spring AI `Document` objects based on pages. You can configure how many pages belong to each document.

Best when page-level references are important.


**2. ParagraphPdfDocumentReader**

Uses the PDF's catalog information (such as its table of contents) to divide content into paragraphs.

Useful when the PDF contains suitable structural information.


There is also `TikaDocumentReader`, which supports many file formats, including PDF, DOCX, PPTX and HTML. We'll focus on the specialized PDF reader first.


### **Step 1 — Add the PDF dependency**

Open your `pom.xml` in IntelliJ IDEA and add:

```

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
</dependency>

```

Your Spring AI BOM manages the version.

### **Step 2 — Place a PDF in your resources folder**

Your project structure:

```
src
 └── main
     └── resources
         └── documents
             └── java-career-guide.pdf
```

For this exercise, use a PDF containing selectable text. Scanned image-only PDFs may require OCR before their text can be extracted.

### **Step 3 — Read the PDF using PagePdfDocumentReader**

Create `PdfIngestionService.java`.

```

package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PdfIngestionService {

    public List<Document> readPdf() {

        // Locate the PDF
        ClassPathResource resource =
                new ClassPathResource(
                        "documents/java-career-guide.pdf");

        // Configure the PDF reader
        PdfDocumentReaderConfig config =
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(1)
                        .build();

        // Create the PDF reader
        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(resource, config);

        // Extract PDF content
        List<Document> documents = reader.read();

        System.out.println(
                "Total documents extracted: "
                        + documents.size());

        return documents;
    }
}

```

Let's understand this carefully.

**A.&#x20;**`ClassPathResource`

```
ClassPathResource resource =
        new ClassPathResource(
                "documents/java-career-guide.pdf");
```

It locates the PDF inside `src/main/resources`.

**B.&#x20;**`withPagesPerDocument(1)`

```
.withPagesPerDocument(1)
```

This means each PDF page becomes a separate Spring AI `Document`.

For example, suppose the PDF has 10 pages:

| PDF page | Spring AI output |
| -------- | ---------------- |
| Page 1   | Document 1       |
| Page 2   | Document 2       |
| Page 3   | Document 3       |
| ...      | ...              |
| Page 10  | Document 10      |

So, 10 pages produce 10 documents in this configuration, assuming all pages are successfully read.

**C.&#x20;**`reader.read()`

```
List<Document> documents = reader.read();
```

This extracts the PDF content and returns a list of Spring AI `Document` objects.

Each document can contain:

- Extracted text.
- Metadata, including page information.
- A document ID.

The reader does not generate embeddings or store anything in PostgreSQL. Those are separate pipeline operations.


## **2. RAG with websites**

Now let's say your platform needs to answer questions using the official Spring Boot documentation.

For example, a student asks:

> What is Spring Boot auto-configuration?

You want the AI to retrieve relevant information from a documentation webpage rather than relying only on Gemini's internal knowledge.

### **How does website ingestion work?**

A website contains HTML, not clean text.

For example:

```
<html>
<body>
    <header>Spring Boot Documentation</header>

    <article>
        <h1>Auto Configuration</h1>

        <p>
            Spring Boot automatically configures
            your application based on dependencies
            available in the classpath.
        </p>
    </article>

    <footer>Copyright information</footer>
</body>
</html>
```

We don't necessarily want navigation bars, advertisements or footers in our knowledge base.

We want the meaningful content.

Spring AI provides `JsoupDocumentReader`, which uses the JSoup library to parse HTML and extract text.



### **Step 1 — Add the dependency**

Add this to `pom.xml`:

```

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-jsoup-document-reader</artifactId>
</dependency>

```

### **Step 2 — Read a website**

Create `WebsiteIngestionService.java`.

```

package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.jsoup.JsoupDocumentReaderConfig;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebsiteIngestionService {

    public List<Document> readWebsite() {

        // Website URL
        String url =
                "https://docs.spring.io/spring-boot/index.html";

        // Configure HTML extraction
        JsoupDocumentReaderConfig config =
                JsoupDocumentReaderConfig.builder()
                        .selector("article")
                        .includeLinkUrls(true)
                        .build();

        // Create website reader
        JsoupDocumentReader reader =
                new JsoupDocumentReader(url, config);

        // Extract website content
        List<Document> documents = reader.read();

        System.out.println(
                "Extracted documents: " + documents.size());

        return documents;
    }
}

```

Let's understand the important parts.

**A.&#x20;**`selector("article")`

```
.selector("article")
```

This is a CSS selector.

It tells JSoup to extract content from HTML elements matching the `article` selector.

Some useful selectors:

| Selector   | Meaning                       |
| ---------- | ----------------------------- |
| `body`     | Entire body content           |
| `article`  | Article elements              |
| `p`        | Paragraph elements            |
| `h1`       | Main-level headings           |
| `.content` | Elements with class `content` |
| `#main`    | Element with ID `main`        |

**B.&#x20;**`includeLinkUrls(true)`

```
.includeLinkUrls(true)
```

This tells the reader to include absolute link URLs in document metadata.

This can help us preserve references to the original webpage.

**C.&#x20;**`reader.read()`

```
List<Document> documents = reader.read();
```

This extracts the selected HTML content and returns Spring AI `Document` objects.

The reader does not automatically crawl every linked page on the website. It reads the supplied HTML resource. If you want multiple pages, you need to discover and process those pages separately.



### **Important: Website reader vs website crawler**

These are two different things!

//Paste 1
<div style="border:1px solid #e0e0e0; border-radius:16px; padding:16px 20px 18px; max-width:720px; margin:auto; font-family:system-ui, sans-serif; color:#111; background:#fff;">

  <!-- Website reader -->
  <div style="font-weight:700; font-size:18px;">Website reader</div>

  <span style="display:inline-block; background:#d5f0dc; color:#1b7f3b; font-size:13px; font-weight:700; padding:3px 12px; border-radius:999px; margin-top:10px;">Reads supplied page</span>

  <div style="font-size:15px; color:#555; margin-top:8px;">Receives one webpage URL and extracts its content.</div>

  <div style="text-align:center; margin-top:18px;">
    <code style="background:#f4f4f4; padding:2px 6px; border-radius:4px; font-size:15px;">https://example.com/page1</code>
    <div style="color:#555; font-size:16px; margin:10px 0;">↓</div>
    <div style="font-weight:700; font-size:17px;">Extract page content</div>
  </div>

  <hr style="border:none; border-top:1px solid #e5e5e5; margin:24px 0 20px;">

  <!-- Website crawler -->
  <div style="font-weight:700; font-size:18px;">Website crawler</div>

  <span style="display:inline-block; background:#dbeafe; color:#1e7be0; font-size:13px; font-weight:700; padding:3px 12px; border-radius:999px; margin-top:10px;">Discovers multiple pages</span>

  <div style="font-size:15px; color:#555; margin-top:8px;">Discovers links and visits permitted pages according to crawling rules.</div>

  <div style="text-align:center; font-size:18px; margin-top:18px;">Homepage</div>

  <!-- Three arrows, one above each page box -->
  <div style="display:flex; gap:6px; margin-top:6px;">
    <div style="flex:1; text-align:center; color:#555; font-size:16px;">↓</div>
    <div style="flex:1; text-align:center; color:#555; font-size:16px;">↓</div>
    <div style="flex:1; text-align:center; color:#555; font-size:16px;">↓</div>
  </div>

  <!-- Three page boxes -->
  <div style="display:flex; gap:6px; margin-top:8px;">
    <div style="flex:1; background:#f4f4f4; border-radius:10px; padding:12px; text-align:center; font-size:14px;">Page 1</div>
    <div style="flex:1; background:#f4f4f4; border-radius:10px; padding:12px; text-align:center; font-size:14px;">Page 2</div>
    <div style="flex:1; background:#f4f4f4; border-radius:10px; padding:12px; text-align:center; font-size:14px;">Page 3</div>
  </div>

</div>


For a production crawler, respect website terms and crawling policies, limit request rates, and restrict allowed domains. Never fetch arbitrary URLs supplied by users without validation; that can introduce SSRF security vulnerabilities.

## **3. Connect PDF and website ingestion to PostgreSQL**

Now comes the interesting part!

Whether your content comes from a PDF or a website, the remaining RAG pipeline is almost identical:

```
PDF Reader ─────────┐
                   │
Website Reader ────┤
                   ↓
             List<Document>
                   ↓
           TokenTextSplitter
                   ↓
             Document chunks
                   ↓
             EmbeddingModel
                   ↓
           PostgreSQL + pgvector
```

We can reuse the same `VectorStore` that you configured in Phase 4.

### **Example: Store extracted PDF content**

Add this method to your `PdfIngestionService`:

```

public void ingestPdf(VectorStore vectorStore) {

    // Read PDF
    List<Document> documents = readPdf();

    // Split into smaller chunks
    TokenTextSplitter splitter =
            TokenTextSplitter.builder().build();

    List<Document> chunks =
            splitter.apply(documents);

    // Store in PostgreSQL + pgvector
    vectorStore.add(chunks);

    System.out.println(
            "PDF ingestion completed: " + chunks.size());
}

```

### **Example: Store website content**

Similarly, in your `WebsiteIngestionService`:

```

public void ingestWebsite(VectorStore vectorStore) {

    // Read website
    List<Document> documents = readWebsite();

    // Split into smaller chunks
    TokenTextSplitter splitter =
            TokenTextSplitter.builder().build();

    List<Document> chunks =
            splitter.apply(documents);

    // Store in PostgreSQL + pgvector
    vectorStore.add(chunks);

    System.out.println(
            "Website ingestion completed: " + chunks.size());
}

```

These methods demonstrate the same downstream pipeline. In a real application, you would extract that shared splitting and storage logic into a reusable ingestion service rather than duplicating it.

### **Why is metadata important here?**

Imagine a student asks:

> Explain Spring Boot auto-configuration.

The AI retrieves a chunk from a website.

You may want the response to identify its source:

```
Source type: WEBSITE
Source URL: https://example.com/spring-boot
```

Or perhaps the information came from a PDF:

```
Source type: PDF
File name: java-career-guide.pdf
Page number: 12
```

This is why source metadata matters. It helps your application identify where retrieved knowledge originated and can support source references in the final answer.

Remember, `PagePdfDocumentReader` can preserve page-related metadata. For website content, you can configure additional metadata using `JsoupDocumentReaderConfig`.


## **4. PDF vs Website reader — comparison**

| Feature               | PDF reader                 | Website reader        |
| --------------------- | -------------------------- | --------------------- |
| Input                 | PDF file                   | HTML page or URL      |
| Main class            | `PagePdfDocumentReader`    | `JsoupDocumentReader` |
| Extraction library    | Apache PDFBox              | JSoup                 |
| Output                | `List<Document>`           | `List<Document>`      |
| Page information      | Can preserve page metadata | Not applicable        |
| Link information      | Not its primary purpose    | Can extract link URLs |
| Crawls multiple pages | No                         | No, not automatically |

## **5. Real-world application in your career platform**

Imagine your platform has these knowledge sources:

<div style="border:1px solid #e0e0e0; border-radius:16px; padding:18px 18px 20px; max-width:720px; margin:auto; font-family:system-ui, sans-serif; color:#111; background:#fff;">
<div style="font-weight:700; font-size:18px; margin:0 0 16px 2px;">AI Career Knowledge Base</div>
<div style="display:flex; align-items:center; gap:14px; margin-bottom:14px;">
<svg width="24" height="28" viewBox="0 0 22 26" style="flex-shrink:0;"><path d="M3 1h10l7 7v16a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1z" fill="#f44336"/><text x="11" y="19" font-size="7" font-weight="700" fill="#fff" text-anchor="middle" font-family="Arial, sans-serif">PDF</text></svg>
<div>
<div style="font-weight:700; font-size:17px;">Java Career Guide.pdf</div>
<div style="font-size:13px; color:#555; margin-top:3px;">Uploaded by administrator</div>
</div>
</div>
<div style="display:flex; align-items:center; gap:14px; margin-bottom:14px;">
<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#1e7be0" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;"><circle cx="12" cy="12" r="10"/><path d="M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20"/><path d="M2 12h20"/></svg>
<div>
<div style="font-weight:700; font-size:17px;">Spring Boot Documentation</div>
<div style="font-size:13px; color:#555; margin-top:3px;">Approved documentation website</div>
</div>
</div>
<div style="display:flex; align-items:center; gap:14px;">
<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#1b7f3b" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;"><rect x="4" y="3" width="16" height="18" rx="3"/><path d="M8 9h8M8 13h6"/></svg>
<div>
<div style="font-weight:700; font-size:17px;">Student Learning Materials</div>
<div style="font-size:13px; color:#555; margin-top:3px;">Uploaded course resources</div>
</div>
</div>
<hr style="border:none; border-top:1px solid #e5e5e5; margin:20px 0;">
<div style="padding:0 12px;">
<div style="font-weight:700; font-size:17px;">Student asks:</div>
<div style="font-size:18px; margin-top:14px;">"What skills should I learn to become a Java backend developer?"</div>
<div style="font-size:13px; color:#555; margin-top:14px;"><span style="font-size:15px; margin-right:8px;">↓</span>Semantic retrieval from approved knowledge</div>
<div style="font-weight:700; font-size:17px; margin-top:14px;">Gemini generates a context-grounded answer.</div>
</div>
</div>
This is one of the major benefits of RAG: you can build a knowledge base from multiple sources without manually copying all the information into your prompts.

## **6. Important limitations to remember**

1. **Scanned PDFs:** A PDF containing only images may not yield useful text. You may need OCR.
2. **Dynamic websites:** Some pages render content using JavaScript. A basic HTML reader may not see content that is only generated in the browser.
3. **Duplicate ingestion:** Re-ingesting the same PDF or website repeatedly can create duplicate chunks unless you manage document IDs and updates.
4. **Website changes:** A website can change, so your application needs a refresh strategy.
5. **Security:** Validate URLs and file uploads, enforce access controls, and treat extracted content as untrusted.
