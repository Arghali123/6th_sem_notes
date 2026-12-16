# **5.1 — Introduction to RAG**

## **1. What is RAG?**

RAG stands for **Retrieval-Augmented Generation**.

Let's understand each word:

| Word       | Meaning                                               |
| ---------- | ----------------------------------------------------- |
| Retrieval  | Finding relevant information from external sources.   |
| Augmented  | Enhancing the LLM's input with retrieved information. |
| Generation | Generating an answer using the LLM.                   |

In simple language:

**RAG is a technique that allows an AI application to retrieve relevant information from an external knowledge source and provide that information to an LLM so it can generate a more accurate, context-aware answer.**

Let's understand why we need it.

## **2. Why do we need RAG?**

Imagine you are using Gemini.

You ask:

> What is Spring AI?

Gemini can answer because it has learned about Spring AI during its training.

But now imagine asking:

> According to my university's Spring AI notes, explain the RAG architecture from Chapter 5.

Will Gemini automatically know what's inside your university notes?

No!

Unless those notes were included in its available context or retrieved from an external source, Gemini cannot reliably answer that question.

This is where RAG comes into the picture.

**Without RAG**

**User Question**

"What is our university's RAG architecture?"

**LLM (Gemini)**

Answers using its existing knowledge and supplied context.

Problem: University notes are unavailable

**With RAG**

**User Question**

"What is our university's RAG architecture?"

**Retriever**

Searches university notes in the vector database.

**LLM (Gemini)**

Receives the question and retrieved university notes.

**Final Answer**

Generates an answer based on the retrieved information.

Retrieved knowledge is available to the LLM

That's the fundamental idea behind RAG!

## **3. How does RAG work?**

RAG has two major processes:

1. Document ingestion (preparing your knowledge).
2. Retrieval and generation (answering user questions).

### **A. Document ingestion process**

Suppose you have 100 PDF files containing information about Java, Spring Boot, Spring AI, and databases.

Before users can ask questions, we need to prepare those documents.

<img src="./RAG_Images/RAG1_Fig1.PNG" alt="RAG1 Fig1"/>

The process:

| Step                 | Responsibility                                       |
| -------------------- | ---------------------------------------------------- |
| 1. Documents         | Provide source knowledge (PDF, TXT, websites, etc.). |
| 2. Document Reader   | Extracts content from documents.                     |
| 3. Document Splitter | Divides large documents into smaller chunks.         |
| 4. Embeddings        | Converts chunks into numerical vectors.              |
| 5. Vector Database   | Stores vectors, content, and metadata.               |

**Important:** This process generally happens before a user asks a question. We don't need to reprocess every document for every question.

### **B. Retrieval and generation process**

Now suppose a student asks:

> Explain dependency injection in Spring Boot.

The RAG application performs the following steps:

<img src="./RAG_Images/RAG1_Fig2.PNG" alt="RAG1 Fig2"/>

| Step                   | Responsibility                                   |
| ---------------------- | ------------------------------------------------ |
| 1. User Question       | Receives the user's question.                    |
| 2. Embedding           | Converts the question into a vector.             |
| 3. Vector Search       | Finds semantically similar document chunks.      |
| 4. Retrieved Documents | Returns relevant information.                    |
| 5. Prompt              | Combines the question and retrieved information. |
| 6. LLM                 | Generates an answer using the provided context.  |
| 7. Answer              | Returns the response to the user.                |

Notice something important?

**The LLM doesn't directly search your vector database.**

Your Spring AI application performs retrieval and supplies the retrieved information to the LLM.

This distinction is extremely important when building RAG applications.

## **4. RAG vs Fine-tuning**

You might wonder:

"If we want an LLM to understand our private documents, why don't we simply train it again?"

That's where fine-tuning comes into the discussion.

| RAG                                                      | Fine-tuning                                                      |
| -------------------------------------------------------- | ---------------------------------------------------------------- |
| Retrieves external knowledge.                            | Adjusts model behavior through additional training.              |
| Uses a vector database or other knowledge source.        | Uses a training dataset.                                         |
| Documents can be updated without retraining the model.   | New knowledge may require another training process.              |
| Excellent for question-answering over private documents. | Useful for adapting style, behavior, and task-specific patterns. |

**Example:**

- RAG: Answer questions using your university's Java notes.
- Fine-tuning: Adapt a model to consistently follow a particular response style or specialized task pattern.

RAG and fine-tuning are not competitors. They can even be used together.

## **5. Why is RAG important in modern AI applications?**

RAG is particularly useful when applications need access to information that is:

- Private: Company documents, student records, internal reports.
- Frequently updated: Product catalogs, policies, documentation.
- Domain-specific: Medical research, legal documents, technical manuals.
- Too large to manually include in every prompt.

For example, consider your long-term project:

### **AI Skill and Career Management Platform**

Suppose a student asks:

> What skills should I learn to become a Java backend developer?

Your application can retrieve information from its career knowledge database:

**Example knowledge stored in your database**

**Document 1 — Java Backend Roadmap**

Java, OOP, Collections, JDBC, Spring Boot.

**Document 2 — Backend Development**

REST APIs, PostgreSQL, Hibernate, Spring Security.

**Document 3 — Advanced Backend**

Microservices, Docker, CI/CD, Cloud deployment.

**Gemini generates the response**

Based on the retrieved career roadmap documents, the student should begin with Java fundamentals, OOP, Collections, and JDBC before progressing to Spring Boot and REST APIs.

This is a practical use case of RAG in your future project!

## **6. Important concepts to remember**

Before moving forward, remember these five points:

1. RAG stands for Retrieval-Augmented Generation.
2. RAG connects LLMs with external knowledge sources.
3. Document ingestion prepares documents for retrieval.
4. Retrieval finds relevant information using similarity search and other filters.
5. The LLM generates an answer using the retrieved context.

One more important point: **RAG reduces dependence on the LLM's internal knowledge, but it does not guarantee factual accuracy.** Poor retrieval or incorrect source documents can still produce incorrect answers.
