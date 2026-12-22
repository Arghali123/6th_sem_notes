## **1. What is the&#x20;**`@Tool`**&#x20;annotation?**

Spring AI provides the `@Tool` annotation to convert an ordinary Java method into an AI-callable tool.

For example, imagine you already have this Java method:

```
public String getBalance() {
    return "NPR 25,000";
}
```

Normally, you would call it from another Java class:

```
String balance = getBalance();
```

But what if we want Gemini to decide when this method should be called?

We can annotate it:

```
@Tool(description = "Get the customer's current account balance")
public String getBalance() {

    return "NPR 25,000";
}
```

That's it! Spring AI can now use this method as a tool.

However, **annotating a method alone does not automatically make it available to Gemini.** We must also register its containing object with `ChatClient`.

Let's understand this step by step.

## **2. Important elements of&#x20;**`@Tool`

The annotation supports two important attributes:

| Attribute     | Purpose                      |
| ------------- | ---------------------------- |
| `name`        | Defines the tool's name.     |
| `description` | Explains what the tool does. |

Example:

```
@Tool(
    name = "getBalance",
    description = "Retrieve the customer's current bank balance"
)
public String getBalance() {

    return "NPR 25,000";
}
```

**What if we don't provide a name?**

Spring AI uses the Java method name as the tool name by default.

For example:

```
@Tool(description = "Retrieve bank balance")
public String getAccountBalance() {

    return "NPR 25,000";
}
```

The generated tool name will be `getAccountBalance`.

A good description is important because Gemini uses it to understand when a particular tool is appropriate.


## **3. Let's create our first Spring AI Tool!**

Practical implementation

We'll create a simple Banking AI Assistant that allows Gemini to retrieve a customer's mocked account balance.

### **Step 1 — Create the package structure**

Inside your existing Spring Boot project, create:

```
src/main/java/com/example/banking/
│
├── BankingApplication.java
│
├── controller/
│   └── BankingController.java
│
└── tools/
    └── BankingTools.java
```

We'll keep our first implementation simple.

### **Step 2 — Create&#x20;**`BankingTools.java`

This class contains our AI-callable Java methods.

```

package com.example.banking.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class BankingTools {

    @Tool(
        name = "getBalance",
        description = "Retrieve the customer's current bank account balance"
    )
    public String getBalance() {

        // Mock banking data for learning
        double balance = 25000.00;

        return "NPR " + balance;
    }
}

```

Let's understand every important part.

**1.&#x20;**`@Component`

```
@Component
public class BankingTools {
```

This makes `BankingTools` a Spring-managed bean.

Spring creates and manages its instance, allowing us to inject it into other components.

**2.&#x20;**`@Tool`

```
@Tool(
    name = "getBalance",
    description = "Retrieve the customer's current bank account balance"
)
```

This tells Spring AI that the annotated method can be exposed as a tool.

**3.&#x20;**`getBalance()`

```
public String getBalance() {

    double balance = 25000.00;

    return "NPR " + balance;
}
```

This is the actual Java business logic.

For now, we're returning mocked data. Later, we'll connect this method to PostgreSQL.

### **Step 3 — Register the Tool with ChatClient**

Now we need to make the tool available to Gemini.

Create `BankingController.java`.

```

package com.example.banking.controller;

import com.example.banking.tools.BankingTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/banking")
public class BankingController {

    private final ChatClient chatClient;

    private final BankingTools bankingTools;

    public BankingController(
            ChatClient.Builder chatClientBuilder,
            BankingTools bankingTools) {

        this.chatClient = chatClientBuilder.build();
        this.bankingTools = bankingTools;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {

        return chatClient
                .prompt()
                .user(message)
                .tools(bankingTools)
                .call()
                .content();
    }
}

```

Let's understand the important part.

**1. Inject&#x20;**`ChatClient.Builder`

```
ChatClient.Builder chatClientBuilder
```

Spring AI provides the builder through its auto-configuration.

We use it to construct our `ChatClient`.

**2. Inject&#x20;**`BankingTools`

```
BankingTools bankingTools
```

This is the Spring-managed object containing our `@Tool` methods.

**3. Register the tool**

```
.tools(bankingTools)
```

This is the most important line!

It makes the annotated methods in `BankingTools` available for this particular ChatClient request.

Internally, Spring AI discovers the `@Tool` methods and creates the corresponding `ToolCallback` objects.

**4. Execute the conversation**

```
.call()
.content();
```

The request is sent through the ChatClient. When Gemini requests a registered tool, Spring AI executes it and returns the result to the model.


## **4. How does the complete execution work?**

Let's imagine we start our Spring Boot application and send this HTTP request:

```
GET http://localhost:8080/api/banking/chat?message=What%20is%20my%20account%20balance?
```

Here's what happens:

**1. BankingController**

Receives the user's question.

**2. ChatClient**

Sends the prompt and `BankingTools` definition to Gemini.

**3. Gemini**

Requests the `getBalance` tool.

**4. Spring AI**

Executes `BankingTools.getBalance()`.

**5. Java method**

Returns `NPR 25000.0`.

**6. Gemini**

Generates the final natural-language answer.

<hr/>

**Example response**
```
"Your current bank account balance is NPR 25,000."

The exact wording is generated by Gemini and may vary.
```

## **5. Can we create multiple&#x20;**`@Tool`**&#x20;methods in one class?**

Absolutely!

For example:

```
@Component
public class BankingTools {

    @Tool(description = "Retrieve current account balance")
    public String getBalance() {
        return "NPR 25000";
    }

    @Tool(description = "Retrieve recent bank transactions")
    public String getTransactions() {
        return "Salary: NPR 40000, Shopping: NPR 5000";
    }

    @Tool(description = "Retrieve customer account details")
    public String getAccountDetails() {
        return "Account type: Savings";
    }
}
```

When you register the object:

```
.tools(bankingTools)
```

Spring AI discovers all three annotated methods.

Gemini can then select the appropriate tool based on the user's request.

We'll explore multiple tools in detail in Lesson 6.8.

## **6. Important things to remember**

1. `@Tool` converts a Java method into a tool definition.
2. `@Component` makes the tool class available as a Spring bean (a convenient approach).
3. `.tools(bankingTools)` registers the tools for a particular request.
4. Spring AI automatically creates `ToolCallback` implementations from annotated methods.
5. Gemini requests tool execution; Spring AI executes the Java method.
6. Never expose real banking operations without proper authentication, authorization and validation.

**A small but important distinction:** The `.tools(...)` approach above makes tools available for an individual request. Spring AI also supports `.defaultTools(...)` when tools should be available across requests built from the same `ChatClient.Builder`.

