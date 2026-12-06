# 4.16 — Search Documents Using Spring AI

## 1. What is SearchRequest?
SearchRequest is a Spring AI class used to configure a similarity search.

It allows us to specify:
- Search query.
- Top-K results.
- Similarity threshold.
- Metadata filter expression.

Example:
```
SearchRequest request = SearchRequest.builder()
        .query("Java backend development")
        .topK(3)
        .similarityThreshold(0.7)
        .build();
```

Here:
|Method	|Purpose|
|-------|-------|
|query()|Search text|
|topK(3)|Return at most 3 results|
|similarityThreshold(0.7)|Apply a minimum similarity threshold|
|build()|Creates the search request|

**Important:** The threshold is a minimum similarity score, not a distance. A higher threshold means stricter matching.

## 2. Understanding `similaritySearch()`
This method performs semantic similarity search.
```
List<Document> results =
        vectorStore.similaritySearch(request);
```

What happens behind the scenes?
1. Receives the search request.
2. Gemini converts the query into an embedding.
3. PostgreSQL pgvector compares the query vector with stored vectors.
4. The most relevant documents are retrieved.
5. Spring AI returns a list of `Document` objects.

## 3. Understanding Top-K results
Top-K determines the maximum number of documents returned.

Suppose your database contains 1,000 documents.

You execute:
```
SearchRequest request = SearchRequest.builder()
        .query("Java backend development")
        .topK(3)
        .build();

```
The vector store returns at most three matching documents.

Example:
|Rank	|Retrieved document|
|-------|------------------|
|1	|Spring Boot simplifies Java backend development.|
|2	|Java is used for backend application development.|
|3	|REST APIs allow backend applications to communicate.|

#### Why use Top-K?
- Avoid retrieving unnecessary documents.
- Reduce processing overhead.
- Give an LLM relevant context.
- Control the amount of information returned.

## 4. Understanding similarity thresholds
A similarity threshold controls how relevant a document must be to qualify for retrieval.

Example:
```
SearchRequest request = SearchRequest.builder()
        .query("Java backend development")
        .topK(5)
        .similarityThreshold(0.7)
        .build();
```
Here, documents below the configured similarity threshold are excluded.

Imagine these similarity scores:
|Document	|Similarity|
|-----------|----------|
|Spring Boot backend|	0.92|
|Java REST API|	0.85|
|Java programming|0.76|
|React frontend	|0.42|

With a threshold of `0.7`, the first three qualify.

**Remember:** Similarity scores depend on the search implementation and scoring configuration. They are not necessarily probabilities.

## 5. Metadata-filtered similarity search
Remember our previous topic, metadata?

Now we can combine metadata filtering with semantic search.

Suppose we have documents with these metadata values:
```
Map.of(
    "category", "Programming",
    "skill", "Java",
    "level", "Beginner"
)
```

We want to search only Java documents.

Use:
```
SearchRequest request = SearchRequest.builder()
        .query("backend development")
        .topK(5)
        .filterExpression("skill == 'Java'")
        .build();
```

This means:
1. Filter documents whose skill is Java.
2. Perform similarity search on the eligible documents.
3. Return the best matching results.

You can combine conditions:
```
.filterExpression(
    "skill == 'Java' && level == 'Beginner'"
)
```

This is useful when building personalized learning systems.

For example, your career platform could retrieve Java learning materials specifically for beginner-level students.
## 6. Understanding returned documents and similarity scores
The search returns:
```
List<Document> results =
        vectorStore.similaritySearch(request);

```
You can iterate through the results:
```
for (Document document : results) {

    System.out.println("ID: " + document.getId());

    System.out.println("Content: " + document.getText());

    System.out.println("Metadata: " + document.getMetadata());
}
```

Spring AI's `Document` also provides:
```
document.getScore()
```

This retrieves the similarity score when available.

For example:
```
for (Document document : results) {

    System.out.println(document.getText());

    System.out.println("Score: " + document.getScore());
}
```

Note that scores can be absent for some vector store implementations or retrieval configurations.

## 7. Complete practical implementation
Let's create a service that searches our PostgreSQL vector store.

**KnowledgeSearchService.java**
```
package com.example.demo.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeSearchService {

    private final VectorStore vectorStore;

    public KnowledgeSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> searchDocuments(String query) {

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(3)
                .similarityThreshold(0.7)
                .build();

        return vectorStore.similaritySearch(request);
    }
}
```

Understanding the implementation
|Code	|Responsibility|
|-------|--------------|
|`SearchRequest.builder()`|Creates search configuration|
|`query(query)`|Sets user query|
|`topK(3)`|Retrieves at most 3 documents|
|`similarityThreshold(0.7)`|Applies minimum similarity|
|`similaritySearch()`|Performs vector search|
|`List<Document>`|Holds retrieved documents|

Example usage:
```
List<Document> results =
        knowledgeSearchService.searchDocuments(
                "I want to learn Java backend development"
        );

for (Document document : results) {
    System.out.println(document.getText());
}
```


## 8. Real-world application
Imagine a student asks your AI Career Assistant:

"I want to become a backend developer. What technologies should I learn?"

Your application could:
1. Convert the question into an embedding.
2. Search the PostgreSQL vector database.
3. Retrieve the top five backend-related documents.
4. Pass those documents to Gemini Chat Model.
5. Generate a personalized learning recommendation.

This is the retrieval foundation of RAG.
