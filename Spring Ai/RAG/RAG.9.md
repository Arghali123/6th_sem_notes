# **5.9 — QuestionAnswerAdvisor in Spring AI**

## **1. Why do we need QuestionAnswerAdvisor?**

Let's remember what we built in Lesson 5.8.

We created a retrieval service:

```
List<Document> results =
        vectorStore.similaritySearch(searchRequest);
```

This retrieves relevant chunks from PostgreSQL + pgvector.

But there's one problem: **we still have to manually connect those retrieved chunks to the LLM prompt.**

Imagine implementing this manually:

1. Receive a student's question.
2. Search the vector database.
3. Retrieve the relevant chunks.
4. Combine the chunks with the student's question.
5. Construct a prompt.
6. Send the prompt to Gemini.
7. Return Gemini's answer.

That's a lot of repetitive work!

Spring AI provides a component called `QuestionAnswerAdvisor` to simplify this process.

**QuestionAnswerAdvisor automatically retrieves relevant documents from a VectorStore and adds their content to the user's prompt before the LLM generates an answer.**


## **2. What is an Advisor in Spring AI?**

Before understanding `QuestionAnswerAdvisor`, let's understand the word *Advisor*.

In Spring AI, an Advisor is a component that intercepts and modifies an AI request or response as it moves through the `ChatClient` advisor chain.

Think of it as an assistant working between your application and the AI model.

For example:

- `MessageChatMemoryAdvisor` adds conversation history.
- `QuestionAnswerAdvisor` adds retrieved document context.
- Other advisors can modify prompts, inspect responses, or perform other tasks.

Advisors allow us to add reusable behavior without writing all that logic inside every service method.


## **3. How QuestionAnswerAdvisor works internally**

Suppose a student asks:

> "Explain Dependency Injection in Spring Boot."

Your vector database contains relevant chunks about Spring Boot and dependency injection.

Here's what happens:

**1. Student Question**

Explain Dependency Injection in Spring Boot.

**2. QuestionAnswerAdvisor**

Intercepts the ChatClient request

**3. VectorStore similarity search**

Finds relevant chunks in PostgreSQL + pgvector

**4. Prompt augmentation**

Combines the question with retrieved document context

**5. Gemini**

Generates an answer using the augmented prompt

**6. Final Answer**

Returned to the student

The key point is that `QuestionAnswerAdvisor` performs retrieval and prompt augmentation automatically. The ChatClient then sends the augmented prompt to the chat model.


## **4. Add the QuestionAnswerAdvisor dependency**

Since you're using Spring AI 2.0.1, add the vector-store advisor module to your Maven project.

Open `pom.xml` in IntelliJ IDEA and add:

```
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vector-store-advisor</artifactId>
</dependency>
```

Your Spring AI BOM should manage the dependency version.

Reload Maven after adding it. This module provides `QuestionAnswerAdvisor`.

## **5. Create QuestionAnswerAdvisor**

Let's look at the basic code:

```
QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .build();
```

Let's understand it:

- `QuestionAnswerAdvisor.builder(vectorStore)` creates the advisor using your configured vector store.
- `build()` creates the advisor instance.

Notice that we pass `vectorStore`, not `ChatModel` or `EmbeddingModel`.

Why?

Because the advisor needs access to the vector database to retrieve relevant documents. The vector store already knows which embedding model it uses.

## **6. Configure retrieval using SearchRequest**

Remember Lesson 5.8?

We learned these methods:

- `topK()`
- `similarityThreshold()`
- `filterExpression()`

We can configure retrieval directly inside `QuestionAnswerAdvisor`.

```
QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(
                        SearchRequest.builder()
                                .topK(4)
                                .similarityThreshold(0.70)
                                .build()
                )
                .build();
```

This means:

- Retrieve at most four relevant chunks.
- Accept chunks with a similarity score of at least 0.70.

The advisor uses this search configuration whenever it performs retrieval.


## **7. Connect QuestionAnswerAdvisor with ChatClient**

This is the most important part of today's lesson!

Previously, we used `ChatClient` like this:

```
String answer = chatClient.prompt()
        .user("What is Spring Boot?")
        .call()
        .content();
```

This sends the question to the LLM, but doesn't automatically retrieve your own documents.

Now we'll attach `QuestionAnswerAdvisor`.

```
ChatClient chatClient =
        ChatClient.builder(chatModel)
                .defaultAdvisors(advisor)
                .build();
```

The `defaultAdvisors()` method registers an advisor for the ChatClient's requests.

Now, when we execute:

```
String answer = chatClient.prompt()
        .user("What is Spring Boot?")
        .call()
        .content();
```

The advisor automatically:

1. Receives the user's question.
2. Searches the vector database.
3. Retrieves relevant document chunks.
4. Adds those chunks to the prompt.
5. Passes the augmented prompt to the LLM.

This is the magic of `QuestionAnswerAdvisor`!

You can register advisors as defaults on a `ChatClient.Builder`, or attach them to an individual request using `.advisors(...)`.

## **8. Complete practical example — Build a RAG-powered Career Assistant**

Now let's combine everything.

We'll create a service that accepts a question and returns an answer using your ingested documents.

Spring AI 2.0.1 compatible API pattern

### **Step 1 — Create&#x20;**`CareerAssistantService.java`

```

package com.example.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class CareerAssistantService {

    private final ChatClient chatClient;

    public CareerAssistantService(
            ChatClient.Builder chatClientBuilder,
            VectorStore vectorStore) {

        // 1. Create QuestionAnswerAdvisor
        QuestionAnswerAdvisor qaAdvisor =
                QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(
                                SearchRequest.builder()
                                        .topK(4)
                                        .similarityThreshold(0.70)
                                        .build()
                        )
                        .build();

        // 2. Register the advisor with ChatClient
        this.chatClient =
                chatClientBuilder
                        .defaultAdvisors(qaAdvisor)
                        .build();
    }

    // 3. Ask a question using RAG
    public String askQuestion(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}

```

### **Step 2 — Understand the constructor**

```
public CareerAssistantService(
        ChatClient.Builder chatClientBuilder,
        VectorStore vectorStore)
```

Spring injects two dependencies:

- `ChatClient.Builder`: Used to construct the ChatClient.
- `VectorStore`: Used by the advisor to retrieve documents.

```
QuestionAnswerAdvisor qaAdvisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(...)
                .build();
```

Here we create our retrieval advisor and configure its search settings.

```
this.chatClient =
        chatClientBuilder
                .defaultAdvisors(qaAdvisor)
                .build();
```

Here we register the advisor with the ChatClient.

Finally:

```
return chatClient.prompt()
        .user(question)
        .call()
        .content();
```

We simply provide the user's question.

**We no longer manually retrieve documents or manually append them to the prompt.** The advisor handles those steps.

### **Step 3 — Create a REST controller**

Create `CareerAssistantController.java`:

```

package com.example.demo.controller;

import com.example.demo.service.CareerAssistantService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/career")
public class CareerAssistantController {

    private final CareerAssistantService assistantService;

    public CareerAssistantController(
            CareerAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @GetMapping("/ask")
    public String askQuestion(@RequestParam String question) {

        return assistantService.askQuestion(question);
    }
}

```

### **Step 4 — Test your API**

Start your Spring Boot application in IntelliJ IDEA.

Send this request using Postman or your browser:

```
GET http://localhost:8080/api/career/ask?question=Explain dependency injection in Spring Boot
```

Suppose your vector database contains these chunks:

```
Chunk 1:
Spring uses Dependency Injection to manage objects.

Chunk 2:
The IoC container creates and manages Spring beans.

Chunk 3:
@Autowired can be used to inject dependencies.
```

The advisor retrieves relevant chunks, adds them to the prompt, and Gemini generates an answer.

Example response:

```
Dependency Injection is a design pattern used by
Spring to manage object dependencies.

Spring's IoC container creates and manages beans.
Instead of creating dependencies manually, objects
receive the dependencies they require from Spring.
```

Illustrative response; actual output depends on your stored documents and Gemini's response.

## **9. How does QuestionAnswerAdvisor build the final prompt?**

This is worth understanding because it explains what happens internally.

The advisor uses a default prompt template with two important placeholders:

- `{query}` — the original user's question.
- `{question_answer_context}` — the retrieved document content.

Conceptually, it combines them like this:

```
User Question:
Explain Dependency Injection in Spring Boot.

Context information:
-------------------------
Spring uses Dependency Injection to manage objects.
The IoC container creates and manages Spring beans.
@Autowired can inject dependencies.
-------------------------

Instructions:
Answer using the provided context.
If the answer is not available in the context,
inform the user that you cannot answer.
```

This augmented prompt is then passed to Gemini.

The default template instructs the model to use the retrieved context rather than its prior knowledge.


### **Can we customize this prompt?**

Yes! Spring AI allows you to supply a custom `PromptTemplate` through `.promptTemplate()`.

For example:

```
PromptTemplate customTemplate =
        PromptTemplate.builder()
                .template("""
                        You are a Spring Boot teaching assistant.

                        Student question:
                        {query}

                        Reference material:
                        {question_answer_context}

                        Answer using the reference material.
                        Explain concepts with simple examples.
                        If the reference material does not contain
                        the answer, say that you don't know.
                        """)
                .build();

QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .promptTemplate(customTemplate)
                .build();
```

Notice that we still use both required placeholders.

This is useful when you want your AI Skill and Career Management Platform to behave like a teaching assistant rather than a generic chatbot.

## **10. Important limitations and production considerations**

`QuestionAnswerAdvisor` makes basic RAG much easier, but there are some things it does not automatically solve:

| Concern                       | What you need to handle                                                |
| ----------------------------- | ---------------------------------------------------------------------- |
| Poor retrieval                | Improve chunking, embeddings, and search configuration.                |
| Wrong answers                 | Evaluate responses and use clear grounding instructions.               |
| Missing context               | Handle cases where no relevant documents are retrieved.                |
| Private documents             | Apply authenticated server-side metadata filters.                      |
| Source citations              | Retrieve document metadata and expose source information separately.   |
| Prompt injection in documents | Treat retrieved content as untrusted data and apply security controls. |

One important warning: telling Gemini to answer only from retrieved context is a useful instruction, but it is not a mathematical guarantee against hallucinations. You should test and evaluate the system.

Also, `QuestionAnswerAdvisor` is a basic, or *Naive RAG*, implementation. Spring AI offers more modular RAG building blocks for advanced retrieval workflows, which we'll explore later.


## **11. Lesson 5.9 — Key takeaways**

Let's revise the most important concepts:

| Concept                 | Responsibility                                               |
| ----------------------- | ------------------------------------------------------------ |
| `Advisor`               | Intercepts and modifies ChatClient requests/responses        |
| `QuestionAnswerAdvisor` | Retrieves relevant documents and augments the prompt         |
| `VectorStore`           | Provides relevant document chunks                            |
| `SearchRequest`         | Configures top-K, threshold, and filters                     |
| `ChatClient`            | Sends the augmented prompt to Gemini                         |
| `PromptTemplate`        | Controls how the question and retrieved context are combined |

The most important code from today's lesson:

```
QuestionAnswerAdvisor advisor =
        QuestionAnswerAdvisor.builder(vectorStore)
                .build();

ChatClient chatClient =
        chatClientBuilder
                .defaultAdvisors(advisor)
                .build();

String answer = chatClient.prompt()
        .user("Explain Dependency Injection")
        .call()
        .content();
```

**Remember:** `QuestionAnswerAdvisor` connects retrieval with generation. That's why it is so useful in a RAG application.
