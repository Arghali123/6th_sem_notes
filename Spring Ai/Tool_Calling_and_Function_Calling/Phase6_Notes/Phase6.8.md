# **Lesson 6.8 — Multiple Tools in Spring AI**

So far, we've mostly exposed one tool at a time. But real AI applications rarely work with just one tool.

Imagine our Banking AI Assistant. A user asks:

> "Check my account balance and show me my last three transactions."

Can one tool answer both parts? It could, if we designed it that way. But a more flexible approach is to provide separate tools and let the LLM decide which ones to call.

Let's learn how!

## **1. Why do we need multiple tools?**

Imagine your Banking AI Assistant supports these operations:

| Tool                  | Responsibility               |
| --------------------- | ---------------------------- |
| `getBalance()`        | Retrieve account balance     |
| `getTransactions()`   | Retrieve recent transactions |
| `getAccountDetails()` | Retrieve account information |
| `transferMoney()`     | Perform a money transfer     |

Instead of creating one huge method that handles every banking operation, we create separate tools.

This gives us:

- **Separation of responsibilities:** Each tool performs one specific task.
- **Reusability:** Different questions can use the same tool.
- **Flexibility:** The LLM can choose the appropriate tool based on the user's request.
- **Maintainability:** We can update one operation without changing every other operation.

## **2. Creating multiple tools in one Java class**

Let's create our first example.

`BankingTools.java`

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BankingTools {

    @Tool(description = "Retrieve the current balance of a bank account")
    public String getBalance(
            @ToolParam(description = "Bank account ID")
            String accountId) {

        return "Account " + accountId + " has NPR 25,000.";
    }

    @Tool(description = "Retrieve recent transactions of a bank account")
    public String getTransactions(
            @ToolParam(description = "Bank account ID")
            String accountId) {

        return "Recent transactions: NPR 500, NPR 1,000, NPR 200.";
    }

    @Tool(description = "Retrieve basic details of a bank account")
    public String getAccountDetails(
            @ToolParam(description = "Bank account ID")
            String accountId) {

        return "Account ID: " + accountId
                + ", Account Type: Savings"
                + ", Currency: NPR";
    }
}
```

Notice something important:

We have three methods, and all three are annotated with `@Tool`.

Each method becomes a separate tool that the LLM can use.

### **How do we register all three tools?**

Very simple!

`BankingAssistantService.java`

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class BankingAssistantService {

    private final ChatClient chatClient;
    private final BankingTools bankingTools;

    public BankingAssistantService(
            ChatClient.Builder builder,
            BankingTools bankingTools) {

        this.chatClient = builder.build();
        this.bankingTools = bankingTools;
    }

    public String ask(String question) {

        return chatClient.prompt()
                .user(question)
                .tools(bankingTools)
                .call()
                .content();
    }
}
```

**Look carefully at this line:**

```java
.tools(bankingTools)
```

We register the entire `BankingTools` object, not individual methods.

Spring AI discovers the `@Tool`-annotated methods and makes all three available for that request.

You don't need to register each method separately!


## **3. How does the LLM select the correct tool?**

Let's understand this with three different user questions.

![Phase6.8 Fig1](../Phase6_Images/Phase6.8_Fig1.svg)

The LLM examines the tool names, descriptions and input schemas to decide which tool is appropriate.

**Important:** Tool selection is made by the LLM, so it isn't guaranteed to choose correctly every time. Your application should validate tool inputs and results.


## **4. Can the LLM call multiple tools for one question?**

Absolutely! This is where things get interesting.

Suppose the user asks:

> "Check my balance and show my recent transactions."

The LLM may request both:

1. `getBalance("ACC101")`
2. `getTransactions("ACC101")`

Spring AI's tool-calling lifecycle can execute the requested tools, return their results to the LLM, and let the LLM generate one combined response.

Conceptually:

![Phase6.8 Fig2](../Phase6_Images/Phase6.8_Fig2.svg)

The tool-calling loop managed by `ToolCallingAdvisor` handles repeated model requests and tool executions until the model produces a final response.

The LLM may request multiple tools in one response or request them over successive iterations. It is not guaranteed to call them in a particular order or in parallel.


## **5. Registering multiple ToolCallback objects**

Remember Lesson 6.7?

We learned about `ToolCallback` and `FunctionToolCallback`.

We can register multiple callbacks in exactly the same way.

For example:

```java
ToolCallback[] callbacks = {
    getBalanceTool,
    getTransactionsTool,
    getAccountDetailsTool
};
```

Then:

```java
String response = chatClient.prompt()
        .user("Check my balance and account details.")
        .tools(callbacks)
        .call()
        .content();
```

Spring AI also supports passing multiple tool objects and callbacks together.


## **6. Per-request tools vs default tools**

This is another important concept in Spring AI 2.0.

There are two ways to register tools with `ChatClient`.

**A. Per-request tools —&#x20;**`.tools()`

```java
String response = chatClient.prompt()
        .user("Check my account balance.")
        .tools(bankingTools)
        .call()
        .content();
```

The tools are available only for that particular request, in addition to any defaults configured on the client.

**B. Default tools —&#x20;**`.defaultTools()`

```java
ChatClient chatClient = ChatClient.builder(chatModel)
        .defaultTools(bankingTools)
        .build();
```

The tools are available for requests made through clients built from that configured builder.

| Feature      | `.tools()`                  | `.defaultTools()`                         |
| ------------ | --------------------------- | ----------------------------------------- |
| Registration | Individual request          | Client builder                            |
| Availability | That request                | Every request using the configured client |
| Best use     | Request-specific operations | Commonly available operations             |

**Security lesson:** Don't automatically make sensitive tools, such as money transfers or account modifications, available on every request. Register them only when appropriate and enforce authorization in your Java application.

One Spring AI 2.0 detail: per-call `.tools()` adds to the client's default tools; it doesn't remove them.


## **7. Why is this useful in our AI projects?**

Think about your AI Skill and Career Management Platform.

We could expose multiple tools:

| Tool                  | Purpose                         |
| --------------------- | ------------------------------- |
| `getStudentProfile()` | Retrieve student information    |
| `getStudentScores()`  | Retrieve academic performance   |
| `getSkillGaps()`      | Retrieve missing skills         |
| `getCareerRoadmap()`  | Retrieve career recommendations |

A student might ask:

> "Analyze my academic performance, identify my skill gaps, and suggest a backend developer roadmap."

The LLM could use multiple tools to gather the required information and combine their results.

This is one of the building blocks of agentic AI applications!

## **8. Important revision points**

Before the checkpoint, remember these:

1. A single `@Tool`-annotated class can contain multiple tools.
2. Passing the object to `.tools()` exposes all its annotated methods.
3. The LLM chooses tools based on their names, descriptions and schemas.
4. The LLM can request multiple tools to answer one question.
5. `ToolCallingAdvisor` manages the tool-calling loop in `ChatClient`.
6. `.tools()` registers request-specific tools, while `.defaultTools()` registers commonly available tools.
7. Tool selection is not a substitute for application-side authorization and validation.
