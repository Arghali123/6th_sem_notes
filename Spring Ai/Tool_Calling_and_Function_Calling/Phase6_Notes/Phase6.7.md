# **Lesson 6.7 — Tool Callbacks in Spring AI**

In this lesson, we'll understand how Spring AI represents tools internally and how we can define and register tools using `ToolCallback`.

## **1. What is a ToolCallback?**

In Spring AI, `ToolCallback` is an interface that represents a tool and defines how it should be executed.

Remember our previous lessons:

- `@Tool` marks a Java method as a tool.
- `@ToolParam` describes its input parameters.
- The Java method returns a tool result.
- `ToolCallback`**&#x20;provides the abstraction that connects the tool definition with its execution logic.**

In simple words:

> A ToolCallback is an object that tells Spring AI what a tool does and how to execute it when the LLM requests it.

Spring AI's `ToolCallback` interface has four important methods:

| Method                                | Purpose                                                   |
| ------------------------------------- | --------------------------------------------------------- |
| `getToolDefinition()`                 | Returns the tool's name, description and input schema.    |
| `getToolMetadata()`                   | Returns additional execution metadata.                    |
| `call(String toolInput)`              | Executes the tool using JSON input.                       |
| `call(String toolInput, ToolContext)` | Executes the tool with JSON input and additional context. |

You usually don't need to implement this interface yourself. Spring AI provides implementations such as `MethodToolCallback` and `FunctionToolCallback`.

## **2. Understanding the relationship**

Let's connect what we have learned so far.

![Phase6.7 Fig1](../Phase6_Images/Phase6.7_Fig1.svg)

The key idea: different ways of defining tools can produce the same `ToolCallback` abstraction.

## **3. Creating ToolCallbacks from&#x20;**`@Tool`

Let's reuse our Banking AI Assistant.

Previously, we created a class using `@Tool`:

`BankingTools.java`

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BankingTools {

    @Tool(description = "Retrieve the balance of a bank account")
    public String getBalance(
            @ToolParam(description = "Bank account ID")
            String accountId
    ) {
        // Mock data for learning
        return "Account " + accountId
                + " has NPR 25,000.";
    }
}
```

Now, let's convert this tool into a `ToolCallback`.

### **Using&#x20;**`ToolCallbacks.from()`

Spring AI provides a utility class called `ToolCallbacks`.

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;

ToolCallback[] callbacks = ToolCallbacks.from(bankingTools);
```

**What is happening?**

- `ToolCallbacks` is a utility class.
- `from()` examines the `@Tool` methods in the supplied object.
- It creates corresponding `ToolCallback` objects.
- We store those callbacks in an array.

Now register them with `ChatClient`:

```java
String response = chatClient.prompt()
        .user("What is the balance of account ACC101?")
        .tools(callbacks)
        .call()
        .content();

System.out.println(response);
```

The LLM can now request the `getBalance` tool, and Spring AI handles its execution.

This is important: **you can use&#x20;**`@Tool`**&#x20;directly or explicitly convert its methods into callbacks.** Both approaches use the same underlying tool-calling mechanism.

## **4. Creating a ToolCallback using FunctionToolCallback**

Now let's learn another useful approach.

Suppose you already have a Java service method, but you don't want to annotate it with `@Tool`.

You can expose it using `FunctionToolCallback`.

### **Step 1 — Create a request record**

`AccountRequest.java`

```java
public record AccountRequest(String accountId) {}
```

### **Step 2 — Create a service**

`BankingService.java`

```java
import org.springframework.stereotype.Service;

@Service
public class BankingService {

    public String getBalance(AccountRequest request) {

        return "Account " + request.accountId()
                + " has NPR 25,000.";
    }
}
```

Notice that this is an ordinary Java service method. It has no `@Tool` annotation.

### **Step 3 — Create the callback**

`BankingToolConfig.java`

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BankingToolConfig {

    @Bean
    public ToolCallback getBalanceTool(
            BankingService bankingService) {

        return FunctionToolCallback
                .builder("getBalance", bankingService::getBalance)
                .description("Retrieve the balance of a bank account")
                .inputType(AccountRequest.class)
                .build();
    }
}
```

Let's understand the important lines:

| Code                                | Explanation                                      |
| ----------------------------------- | ------------------------------------------------ |
| `FunctionToolCallback.builder(...)` | Starts creating a callback from a Java function. |
| `"getBalance"`                      | Name exposed to the LLM.                         |
| `bankingService::getBalance`        | Method reference pointing to our service method. |
| `.description(...)`                 | Explains the purpose of the tool.                |
| `.inputType(AccountRequest.class)`  | Tells Spring AI the expected input structure.    |
| `.build()`                          | Creates the callback.                            |

Spring AI generates the input schema using the request type.

This approach is useful when you want to expose existing service methods without modifying those services.

### **Step 4 — Register the callback with ChatClient**

Inject the callback into your assistant service:

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

@Service
public class BankingAssistantService {

    private final ChatClient chatClient;
    private final ToolCallback getBalanceTool;

    public BankingAssistantService(
            ChatClient.Builder builder,
            ToolCallback getBalanceTool) {

        this.chatClient = builder.build();
        this.getBalanceTool = getBalanceTool;
    }

    public String ask(String question) {

        return chatClient.prompt()
                .user(question)
                .tools(getBalanceTool)
                .call()
                .content();
    }
}
```

Now the LLM can request the callback, Spring AI executes the underlying service method, and the result is sent back to the LLM.

This example uses mock banking data. A real banking application must independently enforce account ownership, authorization and transaction rules.

## **5. Difference between the approaches**

This is an important comparison.

| Approach               | When to use                                                               |
| ---------------------- | ------------------------------------------------------------------------- |
| `@Tool`                | You own the Java method and want a simple declarative approach.           |
| `ToolCallbacks.from()` | You already have `@Tool` methods and want to obtain callbacks explicitly. |
| `FunctionToolCallback` | You want to expose an existing Java function or method reference.         |
| `MethodToolCallback`   | You need programmatic control over a method-backed tool.                  |
| Custom `ToolCallback`  | You need complete control over tool definition and execution.             |

All these approaches ultimately provide the `ToolCallback` abstraction.

**Version note:** In Spring AI 2.0, use `ToolCallback` and `FunctionToolCallback`. The older `FunctionCallback` API was removed in 2.0.


## **6. Why are ToolCallbacks useful in real applications?**

Imagine our AI Skill and Career Management Platform.

We might have existing Java services:

- `StudentService.getStudentProfile()`
- `AssessmentService.getAssessmentResult()`
- `CareerService.getCareerRoadmap()`

Instead of putting AI annotations inside every service, we can expose selected service methods through `FunctionToolCallback`.

This gives us a clean separation:

- Service classes handle business logic.
- Tool callbacks expose selected operations to the LLM.
- ChatClient coordinates the conversation.

That's one of the reasons this abstraction is valuable in production applications.
