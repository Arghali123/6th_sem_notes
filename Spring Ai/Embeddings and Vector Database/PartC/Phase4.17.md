# 4.17 — Build a Semantic Search REST API


## 1. What are we building?
Imagine a student sends this request:
```
GET /api/knowledge/search?query=Java backend development
```

Our application will:
1. Receive the query.
2. Generate its embedding using Gemini.
3. Search PostgreSQL using pgvector.
4. Retrieve the top three matching documents.
5. Return the results as JSON.

## 2. Project structure
We'll use your existing Spring Boot project.
```
src/main/java/com/example/demo/
│
├── controller/
│   └── KnowledgeController.java
│
├── service/
│   └── KnowledgeSearchService.java
│
├── dto/
│   └── SearchResponse.java
│
└── DemoApplication.java
```

## 3. Create the response DTO
We shouldn't directly expose Spring AI's internal `Document` objects through our REST API.

Instead, we'll create our own DTO.

**SearchResponse.java**
```
package com.example.demo.dto;

import java.util.Map;

public record SearchResponse(
        String id,
        String content,
        Map<String, Object> metadata,
        Double score
) {}
```

Why use a DTO?
- Controls what information the API returns.
- Keeps internal implementation separate from the API.
- Makes the JSON response predictable.

## 4. Create the search service
**KnowledgeSearchService.java**
```
package com.example.demo.service;

import com.example.demo.dto.SearchResponse;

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

    public List<SearchResponse> search(String query) {

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(3)
                .similarityThreshold(0.7)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(request);

        return documents.stream()
                .map(document -> new SearchResponse(
                        document.getId(),
                        document.getText(),
                        document.getMetadata(),
                        document.getScore()
                ))
                .toList();
    }
}
```

## 5. Create the REST Controller
**KnowledgeController.java**
```
package com.example.demo.controller;

import com.example.demo.dto.SearchResponse;
import com.example.demo.service.KnowledgeSearchService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeSearchService searchService;

    public KnowledgeController(
            KnowledgeSearchService searchService) {

        this.searchService = searchService;
    }

    @GetMapping("/search")
    public List<SearchResponse> search(
            @RequestParam String query) {

        if (query == null || query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search query cannot be empty"
            );
        }

        return searchService.search(query);
    }
}
```

### 6. Test using Postman
Start your Spring Boot application.

Open Postman.
Postman request
GET

Request URL
```
http://localhost:8080/api/knowledge/search?query=Java%20backend%20development
```

Expected response (illustrative)
```
[
  {
    "id": "spring-101",
    "content": "Spring Boot simplifies Java backend development.",
    "metadata": {
      "skill": "Spring Boot",
      "category": "Framework",
      "level": "Intermediate"
    },
    "score": 0.91
  },
  {
    "id": "java-101",
    "content": "Java is an object-oriented programming language.",
    "metadata": {
      "skill": "Java",
      "category": "Programming",
      "level": "Beginner"
    },
    "score": 0.84
  }
]
```
