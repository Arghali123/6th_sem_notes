# **🟠 Lesson 6.2 — Understanding Tools in Spring AI**

## **1. What exactly is a Tool in Spring AI?**

In the previous lesson, we learned that Tool Calling allows an LLM to request the execution of application functions.

But what exactly is a **Tool**?

In Spring AI, a Tool is an application-provided function that an AI model can request to accomplish a particular task.

For example, our Banking AI Assistant might provide these tools:

- `getAccountBalance()` — retrieves account balance.
- `getTransactions()` — retrieves transaction history.
- `getAccountDetails()` — retrieves account information.
- `transferMoney()` — initiates a money transfer.

Think of a Tool as a bridge between the LLM and your application's business logic.

## **2. What does a Tool consist of?**

A Spring AI Tool has four important parts.


**1. Tool Name**

Identifies the function.

Example: `getAccountBalance`


**2. Tool Description**

Explains what the function does so the LLM can decide when to use it.

Example: "Retrieves the authenticated customer's current account balance."


**3. Input Parameters**

Defines what information the function needs.

Example: `accountId`


**4. Execution Logic**

Contains the actual Java business logic.

Example: Retrieve the account balance from PostgreSQL.

<hr/>
Let's visualize this with an example.

Suppose we define a banking tool:

```
getAccountBalance(accountId)
```

Its conceptual definition could look like this:

```
{
  "name": "getAccountBalance",
  "description": "Retrieve the account balance",
  "parameters": {
    "accountId": "String"
  }
}
```

This definition helps Gemini understand:

1. What the tool does.
2. When it might be useful.
3. What information it needs.

Notice something important: Gemini receives the tool's definition, not unrestricted access to your Java source code or database.

Spring AI handles the mapping between the requested tool and its Java execution logic.



## **3. Understanding the ToolCallback interface**

Now let's learn an important Spring AI concept.

`ToolCallback`

In Spring AI, `ToolCallback` is the central abstraction that represents a tool.

It combines two responsibilities:

- Providing the tool definition to the AI model.
- Executing the tool when requested.

Conceptually:

<div style="max-width:863px; margin:0 auto; padding:14px 14px 19px; border:1px solid #e2e2e2; border-radius:14px; background:#fcfcfc; text-align:center; font-family:'Segoe UI',system-ui,sans-serif; color:#111;">
  <div style="padding:15px 10px; border-radius:8px; background:#e4edfc;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">ToolCallback</div>
    <div style="font-size:13.5px; line-height:20px; color:#555;">Spring AI Abstraction</div>
  </div>
  <div style="font-size:18px; line-height:36px; color:#555;">&#8595;</div>

  <div style="display:flex; margin-top:21px;">
    <div style="flex:1;">
      <div style="font-size:18px; font-weight:600; line-height:24px;">Tool Defination</div>
      <div style="font-size:13.5px; line-height:20px; color:#555;">Name, description and input schema</div>
    </div>
    <div style="flex:1;">
      <div style="font-size:18px; font-weight:600; line-height:24px;">Tool Logic</div>
      <div style="font-size:13.5px; line-height:20px; color:#555;">Calls the Java Bussiness Logic</div>
    </div>
  </div>
</div>

The actual interface contains methods such as:

```
public interface ToolCallback {

    ToolDefinition getToolDefinition();

    ToolMetadata getToolMetadata();

    String call(String toolInput);

    String call(
        String toolInput,
        ToolContext toolContext
    );
}
```

Don't worry about memorizing these methods right now. We'll understand their practical usage later.

For now, remember:

**ToolCallback = Tool Definition + Tool Execution**

Spring AI provides implementations such as:

- `MethodToolCallback`
- `FunctionToolCallback`

You can also implement `ToolCallback` yourself when you need custom execution behavior.


## **4. How does Spring AI connect Tools with ChatClient?**

Since we're using Spring AI 2.0.1, there is one important architectural concept you should understand.

When working with `ChatClient`, Spring AI uses `ToolCallingAdvisor` to manage the tool-calling lifecycle.

The `ToolCallingManager` manages the execution of requested tools.

Here's the relationship:

<div style="max-width:799px; margin:0 auto; padding:15px 16px; border:1px solid #e2e2e2; border-radius:14px; background:#fcfcfc; text-align:center; font-family:'Segoe UI',system-ui,sans-serif; color:#111;">
  <div style="padding:20px 10px 10px; border-radius:10px; background:#e8eefc;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">ChatClient</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Receives the user's prompt</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; border-radius:10px; background:#f0ebfb;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">ToolCallingAdvisor</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Coordinates the tool-calling loop</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; border-radius:10px; background:#e3f4ec;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">ToolCallingManager</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Manages tool execution</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">ToolCallback</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Identifies and executes the requested tool</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; border-radius:10px; background:#fcf0e1;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">Your Java Business Logic</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Service, repository and database operations</div>
  </div>
</div>

After execution, the result goes back through the tool-calling loop to the LLM, which generates the final answer.

In Spring AI 2.0, this lifecycle is integrated into the `ChatClient` advisor architecture.



## **5. Two categories of Tools**

This is particularly important for our Banking AI Assistant.

### **A. Information retrieval tools**

These tools retrieve information without intentionally changing application data.

Examples:

```
getAccountBalance();
getTransactions();
getAccountDetails();
```

Typical use cases:

- Checking account balance.
- Viewing transaction history.
- Retrieving student marks.
- Checking an order's status.

### **B. Action tools**

These tools perform operations that can change application state.

Examples:

```
transferMoney();
updateCustomerDetails();
createOrder();
```

Typical use cases:

- Transferring money.
- Updating a student's profile.
- Creating an order.
- Booking an appointment.

Important security distinction

Action tools require stronger safeguards.

For example, our `transferMoney()` tool should never execute a transaction merely because Gemini requested it.

Your application must independently:

1. Authenticate the user.
2. Verify account ownership.
3. Validate the transfer amount.
4. Check available funds.
5. Enforce transaction limits.
6. Require appropriate confirmation or approval.

The LLM must never be the authority deciding whether a financial operation is permitted.

## **6. How will we use this in our Banking AI Assistant?**

Let's connect everything to our upcoming project.

| Tool                  | Category  | Responsibility                |
| --------------------- | --------- | ----------------------------- |
| `getBalance()`        | Retrieval | Retrieve account balance      |
| `getTransactions()`   | Retrieval | Retrieve transaction history  |
| `getAccountDetails()` | Retrieval | Retrieve account details      |
| `transferMoney()`     | Action    | Initiate a sandboxed transfer |

Our application will follow this architecture:

```
React / User
     |
     v
Spring Boot REST API
     |
     v
ChatClient
     |
     v
Gemini
     |
     v
ToolCallingAdvisor
     |
     v
ToolCallingManager
     |
     v
ToolCallback
     |
     v
Banking Service
     |
     v
PostgreSQL
```

We'll initially use mocked banking data, then gradually build the complete application.

## **7. Lesson 6.2 — What should you remember?**

- A Tool is an application-provided function that an LLM can request.
- A Tool has a name, description, input schema and execution logic.
- `ToolCallback` is Spring AI's central tool abstraction.
- `ToolCallingAdvisor` coordinates the tool-calling lifecycle in Spring AI 2.0.
- `ToolCallingManager` manages tool execution.
- Retrieval tools fetch information; action tools perform operations.
- Security and authorization must always be enforced by the application.
