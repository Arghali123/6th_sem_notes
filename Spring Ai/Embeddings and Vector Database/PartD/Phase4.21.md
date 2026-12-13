

# **4.21 — Embedding Limitations and Best Practices**


## **4.21.1 — Embedding Dimensions and Compatibility**

### **1. What are embedding dimensions?**

An embedding is a numerical vector representing the meaning of text.

For example:

```
"Java programming"
```

A hypothetical embedding might look like:

```
[0.21, 0.45, -0.12, 0.78]
```

This vector has **4 dimensions** because it contains four numerical values.

In real applications, embedding models may produce hundreds or thousands of dimensions.

For example:

| Embedding model                                    | Example dimensions |
| -------------------------------------------------- | ------------------ |
| Small demonstration model                          | 4                  |
| Some embedding models                              | 768                |
| Some embedding models                              | 1536               |
| Gemini embedding configuration you previously used | 3072               |

The actual dimensions depend on the model and its configuration.

### **2. Why must dimensions match?**

Suppose you store document embeddings in PostgreSQL:

```
Document A: [0.2, 0.5, 0.7, 0.1]
Document B: [0.3, 0.6, 0.8, 0.2]
```

Both have four dimensions.

Now a student searches:

```
"I want to learn Java"
```

The embedding model generates:

```
Query: [0.4, 0.3, 0.9, 0.2]
```



Compatible

The query and stored vectors have matching dimensions.



But imagine the query embedding has 3 dimensions:

```
Query: [0.4, 0.3, 0.9]
```



Incompatible

You cannot directly calculate cosine similarity between a 3-dimensional query vector and a 4-dimensional stored vector.



The dimensions must match for vector comparison.

### **3. PostgreSQL pgvector example**

When creating a vector column, we specify its dimensions:

```
CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    content TEXT,
    embedding VECTOR(1536)
);
```

Here:

- `VECTOR(1536)` means every stored vector must have 1536 dimensions.
- A vector with 768 or 3072 dimensions cannot be inserted into this column.

### **4. A real issue from your Spring AI project**

Previously, you encountered a dimension mismatch involving Gemini's 3072-dimensional embeddings and a PostgreSQL vector column configured for 1536 dimensions. We resolved it by aligning the dimensions.;

The important lesson is:

**Your embedding model's output dimensions must match your pgvector column dimensions.**

### **5. What happens if you change your embedding model?**

Suppose your platform initially uses:

```
Embedding Model A → 1536 dimensions
```

Later, you switch to:

```
Embedding Model B → 3072 dimensions
```

You cannot simply send Model B's query embeddings to a database containing Model A's vectors and expect meaningful comparisons.

There are two separate concerns:

1. **Dimension compatibility:** The vector sizes must match.
2. **Embedding-space compatibility:** Even if two models produce vectors with the same dimensions, their vectors may represent text differently.

Therefore, when changing embedding models, you should generally regenerate stored document embeddings using the new model and keep queries and documents in the same embedding space.

## **4.21.1 — Best Practices**

1. Decide on your embedding model before building your vector database.
2. Configure the PostgreSQL vector column to match the model's output dimensions.
3. Use the same compatible model and configuration for document embedding and query embedding.
4. If you migrate models, re-embed your documents rather than mixing incompatible embedding spaces.

## **4.21.2 — Token Limits**

### **What is a token?**

A token is a piece of text that an AI model processes.

For example:

```
Spring AI makes Java applications intelligent.
```

A model may divide this sentence into several tokens. A token is not necessarily one complete word.

<img src="./PartD_Images/Phase4.21_Fig1.PNG" alt="Phase4.21 Fig1"/>

### **Why do token limits matter?**

Embedding models have a maximum input-token limit.

Suppose your PDF contains 50,000 tokens, but your embedding model accepts only 8,000 tokens per input.

You cannot safely send the entire document in one request.

**Solution: Chunking**

Remember 4.19?

```
Large PDF
   ↓
Document Reader
   ↓
TokenTextSplitter
   ↓
Smaller chunks
   ↓
Embedding Model
   ↓
Vector Store
```

Spring AI example:

```
TokenTextSplitter splitter =
    TokenTextSplitter.builder()
        .withChunkSize(500)
        .withChunkOverlap(80)
        .build();

List<Document> chunks = splitter.apply(documents);

vectorStore.add(chunks);
```

**Best practices:**

- Keep chunks within the embedding model's input limit.
- Leave room for tokenizer differences and other input overhead.
- Avoid unnecessarily large chunks.
- Check the embedding provider's current token limits.

## **4.21.3 — Cost and Performance Considerations**

Embedding generation consumes computational resources and may incur API charges.

Consider a platform containing 100,000 documents.

You need to generate embeddings for all these documents.

The cost and time can increase depending on:

- Number of documents.
- Number of chunks per document.
- Token count per chunk.
- Embedding model and its pricing.
- Number of repeated embedding requests.

### **Example**

Suppose:

- 100,000 documents.
- Each document produces 5 chunks.

Total embeddings:

$$
100,000 \times 5 = 500,000
$$

You need to generate 500,000 embeddings during ingestion.

### **How can we optimize?**

1. **Batch processing:** Generate embeddings in batches when the provider supports it.
2. **Avoid duplicate work:** Don't regenerate embeddings for unchanged content.
3. **Chunk wisely:** Excessively small chunks increase the number of embeddings.
4. **Use caching where appropriate:** Reuse embeddings for identical inputs under the same model and configuration.
5. **Monitor usage:** Track tokens, API requests, latency, failures, and costs.

**Important:** Query embedding also consumes resources. Every semantic search may require embedding the user's query unless you have a valid cached query embedding.

## **4.21.4 — Choosing an Embedding Model**

An embedding model converts text into numerical vectors.

But how do we choose the right one?

Consider these factors:

| Factor           | What to consider                                             |
| ---------------- | ------------------------------------------------------------ |
| Quality          | Does it retrieve semantically relevant documents?            |
| Dimensions       | Does its output fit your vector-store configuration?         |
| Token limit      | Can it handle your chunk sizes?                              |
| Cost             | Is it affordable at your expected scale?                     |
| Speed            | How quickly does it generate embeddings?                     |
| Language support | Does it support the languages in your documents and queries? |

### **Practical example**

Your platform stores:

- Java tutorials.
- Spring Boot documentation.
- Backend development roadmaps.
- Career guidance documents.

A suitable model should retrieve relevant documents even when the student's query uses different wording.

For example:

```
Query:
"I want to become a server-side developer."

Expected relevant document:
"Java Backend Developer Roadmap"
```

The embedding model should capture semantic similarity, not merely identical keywords.

### **Best practices**

- Test models using your own real queries and documents.
- Compare retrieval quality, latency, and cost.
- Keep document and query embeddings compatible.
- Don't select a model only because it produces more dimensions.

**More dimensions do not automatically mean better retrieval quality.**

## **4.21.5 — Updating and Deleting Stored Embeddings**

Documents change over time. For example, your platform may have an outdated Spring Boot tutorial that needs updating.

What should happen?

### **Updating a document**

Suppose the original document says:

```
Spring Boot 2 is used for building applications.
```

The updated document says:

```
Spring Boot 4 is used for building applications.
```

You should not simply change the text in the database while keeping its old embedding.

Why? Because the old embedding represents the old content.

**Correct workflow:**

<img src="./PartD_Images/Phase4.21_Fig2.PNG" alt="Phase4.21 Fig2"/>

### **Spring AI example**

```
// Remove the old document using its ID
vectorStore.delete(List.of(documentId));

// Store the updated document
Document updatedDocument = new Document(
    documentId,
    "Spring Boot 4 is used for building applications.",
    Map.of("category", "backend")
);

vectorStore.add(List.of(updatedDocument));
```

The exact available constructors and deletion overloads depend on your Spring AI version and vector-store implementation.

**Best practices:**

- Keep stable document IDs.
- Re-embed documents whenever their content changes.
- Remove obsolete vectors.
- Consider transactional or staged updates to avoid temporarily losing a document.
- Keep document content and embedding versions consistent.

## **4.21.6 — Duplicate Documents**

### **What are duplicate documents?**

Suppose your vector store contains these two documents:

```
Document A:
Spring Boot is a Java framework.

Document B:
Spring Boot is a Java framework.
```

They contain identical text.

If both are stored, your semantic search might return duplicate results.

<img src="./PartD_Images/Phase4.21_Fig3.PNG" alt="Phase4.21 Fig3"/>

### **Why are duplicates a problem?**

1. They consume unnecessary storage.
2. They can waste embedding API calls.
3. They may occupy multiple positions in Top-K results.
4. They can reduce the variety of search results.

### **How do we prevent duplicates?**

One common approach is **content hashing**.

A hash generates a fingerprint from the document's content.

Example:

```
String content = "Spring Boot is a Java framework.";

// Generate a SHA-256 fingerprint
MessageDigest digest = MessageDigest.getInstance("SHA-256");

byte[] hashBytes = digest.digest(
    content.getBytes(StandardCharsets.UTF_8)
);

String hash = HexFormat.of().formatHex(hashBytes);
```

You can store this hash in your document metadata or a separate ingestion table.

Before generating an embedding:

1. Calculate the content hash.
2. Check whether that hash already exists.
3. If it exists and the content has not changed, skip embedding generation.
4. Otherwise, generate and store the new embedding.

**Important distinction:**

- Exact duplicates: Same content; hashing can identify them.
- Semantic duplicates: Different wording but similar meaning; hashing alone cannot identify them.

Also, don't automatically remove identical text belonging to different users or having different permissions. They may represent separate records.

## **4.21.7 — Privacy and Access Control**

Critical for production applications

Your Career Management Platform may store:

- Student profiles.
- Assessment reports.
- Career plans.
- Personal learning histories.
- Uploaded documents.

These documents may contain sensitive personal information.

You must protect them when generating, storing, and retrieving embeddings.

### **1. Never rely on vector similarity for authorization**

Imagine:

- Student A uploads a private career report.
- Student B searches for career guidance.

Your vector database must not return Student A's private report to Student B.

A similarity score does not mean a user is authorized to access a document.

### **2. Use metadata filtering with backend authorization**

Example document metadata:

```
Document document = new Document(
    "Student's Java skill assessment report.",
    Map.of(
        "userId", "student-101",
        "category", "assessment"
    )
);

vectorStore.add(List.of(document));
```

When Student A searches, your backend should:

1. Authenticate the student.
2. Obtain the authenticated user's ID from the security context.
3. Construct a metadata filter using that trusted ID.
4. Perform vector similarity search only on eligible documents.

Conceptually:

```
SearchRequest request = SearchRequest.builder()
    .query("Java skill assessment")
    .topK(5)
    .filterExpression("userId == 'student-101'")
    .build();

List<Document> results =
    vectorStore.similaritySearch(request);
```

Important security rule

Never trust a `userId` sent directly by the frontend for authorization. The backend must derive the identity from the authenticated session or security context.

### **3. Other privacy best practices**

| Practice              | Purpose                                                       |
| --------------------- | ------------------------------------------------------------- |
| Data minimization     | Don't embed unnecessary personal information                  |
| Authentication        | Verify who is accessing the application                       |
| Authorization         | Verify what documents they can access                         |
| Encryption            | Protect data in transit and at rest                           |
| Access logging        | Track sensitive data access                                   |
| Retention policies    | Delete data when it is no longer needed                       |
| Secure provider usage | Understand how your embedding provider handles submitted data |

**One more important point:** Embeddings are not guaranteed to hide the meaning of their original content. Treat them as potentially sensitive data, not as anonymized information.

# **4.21 — Complete Best-Practice Summary**

| Topic             | Key takeaway                                                                     |
| ----------------- | -------------------------------------------------------------------------------- |
| Dimensions        | Query and document vectors must have compatible dimensions and embedding spaces. |
| Token limits      | Split large documents into manageable chunks.                                    |
| Cost              | Avoid unnecessary embedding generation.                                          |
| Model selection   | Evaluate quality, cost, speed, and compatibility.                                |
| Updating/deleting | Keep stored content and embeddings synchronized.                                 |
| Duplicates        | Use content hashes and stable IDs.                                               |
| Privacy           | Enforce authentication, authorization, and metadata filtering.                   |
