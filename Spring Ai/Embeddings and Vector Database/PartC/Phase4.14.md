# 4.14 — Configure Spring AI with PostgreSQL pgvector

## 1. What are we building?
We want our Spring Boot application to communicate with:
- Gemini — to generate embeddings.
- PostgreSQL — to store documents and embeddings.
- pgvector — to perform vector similarity searches.
- Spring AI — to connect these components.


The architecture will look like this:
```
       Spring Boot Application
                 |
                 v
             Spring AI
                 |
          +------+------+
          |             |
          v             v
     Gemini API     PostgreSQL
    Embeddings       + pgvector
          |             |
          +------+------+
                 |
          Vector Storage
```

## 2. Add the required Maven dependency
Since you're already using Spring AI 2.0.1 and Gemini, we'll retain your existing dependencies.

Add the PostgreSQL vector store starter to your pom.xml:
```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
```

You should already have these dependencies:
```
<!-- Spring Web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Gemini -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai</artifactId>
</dependency>

<!-- PostgreSQL -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- PostgreSQL Vector Store -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
```

**Important:** Your project should use the Spring AI 2.0.1 BOM or compatible dependency management so the starter versions remain consistent.

## 3. Configure PostgreSQL
We'll use the PostgreSQL database you already configured.

For example:
```
CREATE DATABASE spring_ai_db;
```

Connect to that database and verify pgvector:
```
CREATE EXTENSION IF NOT EXISTS vector;
```

Check:
```
SELECT extname
FROM pg_extension
WHERE extname = 'vector';
```

Expected output:
```
vector
```

This confirms that pgvector is enabled in the database.

You do not need to reinstall pgvector if it is already working in your existing database.

## 4. Configure the embedding model
Spring AI needs an embedding model to convert text into numerical vectors.

Since we're using Gemini, configure:
```
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
```

The embedding model must also be configured.

For example:
```
spring.ai.google.genai.embedding.text.options.model=YOUR_SUPPORTED_EMBEDDING_MODEL
```

Use a Gemini embedding model supported by your current API and Spring AI 2.0.1 configuration.

Keep your API key in an environment variable rather than hardcoding it.

## 5. Configure the PostgreSQL Vector Store
Add these properties to `application.properties`:
```
# Application
spring.application.name=spring-ai-vector-store

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/spring_ai_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

# Gemini API
spring.ai.google.genai.api-key=${GEMINI_API_KEY}

# Vector Store
spring.ai.vectorstore.pgvector.initialize-schema=true
```

Here is what each configuration does:
|Property|Purpose|
|--------|-------|
|`spring.datasource.url`|PostgreSQL database location|
|`spring.datasource.username`|Database username|
|`spring.datasource.password`|Database password|
|`spring.ai.google.genai.api-key`|Gemini authentication|
|`initialize-schema=true`|Automatically initializes the vector store schema|

**Note:** The exact Gemini embedding model property depends on the Spring AI 2.0.1 starter configuration. We will verify it against your actual configuration when implementing the project.

## 6. Important: Gemini embedding dependency and configuration
One important correction to the previous configuration: the **Gemini chat starter and Gemini embedding starter are separate in Spring AI 2.0.1.**

Add the embedding starter as well:
```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-embedding</artifactId>
</dependency>
```

This ensures Spring AI can auto-configure an `EmbeddingModel` bean for Gemini. 



For Spring AI 2.0.x, the relevant embedding configuration is:
```
# Gemini Embedding API
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}

# Embedding model
spring.ai.google.genai.embedding.text.options.model=text-embedding-004
```

Use the model that is actually supported by your Gemini API account. Don't blindly switch models just because a newer model exists.

## 7. Understand automatic schema initialization
What happens when we configure:
```
spring.ai.vectorstore.pgvector.initialize-schema=true
```

Spring AI automatically creates the required vector store database schema during application initialization.

The default table name is:
```
vector_store
```

The table contains important columns conceptually similar to:
|Column|Purpose|
|------|-------|
|id|Document identifier|
|content|Original document text|
|metadata|Additional document information|
|embedding|Numerical embedding vector|

The exact schema and auxiliary objects depend on the Spring AI version and pgvector configuration.

You can verify the table using:
```
SELECT *
FROM vector_store;
```

**Important**: Schema initialization is disabled by default. You must explicitly enable it if you want Spring AI to initialize the schema. 


## 8. Understand vector dimensions and database compatibility
This is one of the most important concepts in vector database integration.

Remember our previous embedding experiments?

An embedding is an array of floating-point numbers.

For example, imagine a simplified embedding:
```
[0.21, 0.45, 0.78, 0.12]
```

This embedding has four dimensions.

In a real application, an embedding model might produce hundreds or thousands of dimensions.

**The database vector column must be compatible with the embedding model's output dimensions.**

For example:
|Embedding model output|Database vector column|
|----------------------|----------------------|
|768 dimensions|vector(768)|
|1024 dimensions|vector(1024)|
|1536 dimensions|vector(1536)|

These are illustrative examples, not a recommendation to use those dimensions with Gemini.

Suppose your embedding model generates 3072 dimensions, but your database expects 1536.

**Dimension mismatch**

The insertion can fail because the vector sizes are incompatible.

Spring AI can obtain the dimensions from the configured EmbeddingModel when not explicitly specified. You can also configure:
```
spring.ai.vectorstore.pgvector.dimensions=YOUR_MODEL_DIMENSIONS
```

If you change the dimensions after creating the vector store table, you generally need to recreate the table with the correct vector column definition. Existing embeddings must also be regenerated if you change embedding models or embedding spaces. 



**My recommendation:** Let Spring AI detect the embedding model dimensions initially, unless you have a specific reason to configure them manually.

## 9. Verify successful application startup
Now let's verify whether all components are configured correctly.
### Step 1: Start your Spring Boot application
Run your main application class from IntelliJ IDEA.

You should verify:
- Spring Boot starts successfully.
- PostgreSQL connection succeeds.
- Gemini embedding model bean is configured.
- PostgreSQL vector store bean is configured.
- Schema initialization succeeds.

### Step 2: Verify the database table
Open PostgreSQL and execute:
```
SELECT table_name
FROM information_schema.tables
WHERE table_name = 'vector_store';

```
Expected:
```
vector_store
```

You can also inspect its structure:
```
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'vector_store';
```

### Step 3: Verify vector dimensions
After inserting at least one document, execute:
```
SELECT vector_dims(embedding)
FROM vector_store
LIMIT 1;
```

This tells you the actual number of dimensions stored.

### Step 4: Verify the application can generate embeddings
Later, we'll test this through an actual document insertion using:
```
vectorStore.add(documents);
```

This is important because successful application startup alone doesn't prove that Gemini API requests are working.

## 10. Final application.properties
Here is the consolidated configuration for our project:
```
# Application
spring.application.name=spring-ai-vector-store

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/spring_ai_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

# Gemini Embedding
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.text.options.model=text-embedding-004

# PostgreSQL Vector Store
spring.ai.vectorstore.pgvector.initialize-schema=true
```

If you're also using Gemini chat in this application, retain its separate chat configuration.

## 11. Why is this integration useful in real applications?
Consider your AI Skill and Career Management Platform.

You might store:
- Java learning materials.
- Spring Boot documentation.
- Backend development roadmaps.
- Student skill descriptions.
- Career guidance documents.
With Spring AI + Gemini + PostgreSQL pgvector, your application can retrieve relevant knowledge based on meaning rather than just matching keywords.

For example:

Student asks:

"I want to become a server-side developer. What should I learn?"

Your application can retrieve documents about:
- Java programming.
- Spring Boot.
- REST APIs.
- PostgreSQL.
- Backend architecture.

This is the foundation of Retrieval-Augmented Generation (RAG), which we'll explore later.
