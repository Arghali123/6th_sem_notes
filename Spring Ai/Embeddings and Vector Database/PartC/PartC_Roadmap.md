## Part C: Spring AI Integration with Vector Databases

### 4.13 Spring AI Vector Store

- What is a Vector Store?
- Why does Spring AI provide the `VectorStore` abstraction?
- Understanding the `VectorStore` interface.
- Understanding `Document`.
- Understanding document metadata.
- Understanding document IDs.
- Understanding vector storage architecture.

### 4.14 Configure Spring AI with PostgreSQL pgvector

- Add the required Maven dependency.
- Configure PostgreSQL.
- Configure the embedding model.
- Configure the PostgreSQL vector store.
- Understand automatic schema initialization.
- Understand vector dimensions and database compatibility.
- Verify successful application startup.

### 4.15 Store Documents in a Vector Database

- Understanding Spring AI `Document`.
- Creating documents programmatically.
- Adding document metadata.
- Using `VectorStore.add()`.
- Storing multiple documents.
- Understanding how Spring AI generates and stores embeddings.

### 4.16 Search Documents Using Spring AI

- Understanding `SearchRequest`.
- Using `VectorStore.similaritySearch()`.
- Configuring Top-K results.
- Configuring similarity thresholds.
- Performing metadata-filtered searches.
- Understanding returned documents and similarity scores.

### 4.17 Build a Semantic Search REST API

- Create a Spring Boot REST endpoint.
- Accept a user query.
- Generate an embedding for the query.
- Search the PostgreSQL vector store.
- Return the most relevant documents.
- Test the endpoint using Postman.

---

