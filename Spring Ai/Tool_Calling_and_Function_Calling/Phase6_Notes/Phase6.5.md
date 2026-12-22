# **🟠 Lesson 6.5 — Tool Parameters in Spring AI**

## **1. What are Tool Parameters?**

In our previous lessons, we created a simple tool:

```
@Tool(
    description = "Retrieve the customer's current bank balance."
)
public String getBalance() {

    return "NPR 25000";
}
```

Notice something?

Our method doesn't accept any parameters.

But real-world applications often need additional information to perform an operation.

For example:

- Which customer's balance should we retrieve?
- Which account's transactions should we display?
- How much money should we transfer?
- Which student's performance should we evaluate?

This is where **Tool Parameters** become important.

Tool Parameters are the input values that an LLM can provide when requesting a tool execution.

Let's understand with an example.

## **2. Creating a Tool with Parameters**

Suppose our Banking AI Assistant needs to retrieve transactions for a particular bank account.

We can create the following Java method:

```
@Tool(
    description = "Retrieve transactions for a bank account."
)
public String getTransactions(String accountId) {

    return "Transactions for account: " + accountId;
}
```

Here:

```
String accountId
```

is our tool parameter.

Now imagine the user asks:

```
Show me the transactions for account ACC101.
```

Gemini can request the tool with an input resembling:

```
{
  "accountId": "ACC101"
}
```

Spring AI maps the supplied argument to the Java method parameter.

The method executes:

```
getTransactions("ACC101");
```

And returns:

```
Transactions for account: ACC101
```

**Important:** Gemini proposes the argument values. Your application must validate them before performing any sensitive operation.

## **3. What is&#x20;**`@ToolParam`**?**

Spring AI provides another annotation called:

```
@ToolParam
```

It allows us to provide additional information about individual tool parameters.

It has two particularly important attributes:

| Attribute     | Purpose                                                   |
| ------------- | --------------------------------------------------------- |
| `description` | Explains what information the parameter expects.          |
| `required`    | Specifies whether the parameter is mandatory or optional. |

Let's understand both.

### **A. Parameter description**

Consider this method:

```
@Tool(
    description = "Retrieve transactions for a bank account."
)
public String getTransactions(

    @ToolParam(
        description = "Unique identifier of the bank account."
    )
    String accountId
) {

    return "Transactions for: " + accountId;
}
```

Here, Gemini understands that:

- `accountId` is a bank account identifier.
- It should provide the account identifier when requesting this tool.

Without `@ToolParam`, Spring AI can still generate the input schema automatically, but the parameter description provides additional guidance.

### **B. Required and optional parameters**

By default, Spring AI considers every tool parameter **required**.

For example:

```
@Tool(
    description = "Retrieve transactions for an account."
)
public String getTransactions(String accountId) {

    return "Transactions for: " + accountId;
}
```

Gemini must provide `accountId` when requesting this tool.

But sometimes we want a parameter to be optional.

Suppose users can request transactions with or without specifying how many transactions they want.

We can write:

```
@Tool(
    description = "Retrieve recent transactions for an account."
)
public String getTransactions(

    @ToolParam(
        description = "Unique account identifier."
    )
    String accountId,

    @ToolParam(
        description = "Maximum number of transactions to retrieve.",
        required = false
    )
    Integer limit
) {

    if (limit == null) {
        limit = 5;
    }

    return "Showing " + limit +
           " transactions for account " + accountId;
}
```

Now let's understand the behavior.

**Scenario 1: User specifies the limit**

```
User:
Show my last 10 transactions.
```

Gemini can request:

```
{
  "accountId": "ACC101",
  "limit": 10
}
```

**Scenario 2: User doesn't specify the limit**

```
User:
Show my transactions.
```

Gemini can request:

```
{
  "accountId": "ACC101"
}
```

Since `limit` is optional, it can be omitted. Our Java method then applies the default value of 5.

**Remember this!**

- Required parameter → The model must supply a value.
- Optional parameter → The model may omit the value.
- Optional does not mean automatically assigned a default value. Your Java code must handle missing values.

Spring AI also supports `@Nullable` for optional parameters, unless explicitly overridden with `@ToolParam(required = true)`.



## **4. How does Spring AI generate JSON Schema?**

This is one of the most important concepts in this lesson.

You might be wondering:

**How does Gemini know which parameters a Java method accepts?**

Does Gemini inspect our Java source code?

No!

Spring AI automatically generates a JSON Schema from the method's parameters.

Let's understand with an example.

Our Java method:

```
@Tool(
    description = "Retrieve recent transactions for an account."
)
public String getTransactions(

    @ToolParam(
        description = "Unique bank account identifier."
    )
    String accountId,

    @ToolParam(
        description = "Maximum number of transactions.",
        required = false
    )
    Integer limit
) {

    return "Transaction information";
}
```

Spring AI generates a schema conceptually similar to this:

```
{
  "type": "object",
  "properties": {
    "accountId": {
      "type": "string",
      "description": "Unique bank account identifier."
    },
    "limit": {
      "type": "integer",
      "description": "Maximum number of transactions."
    }
  },
  "required": ["accountId"]
}
```

Let's understand the important parts:

| JSON Schema field | Meaning                                       |
| ----------------- | --------------------------------------------- |
| `type: object`    | The tool accepts an object containing inputs. |
| `properties`      | Defines the available parameters.             |
| `accountId`       | A String parameter.                           |
| `limit`           | An Integer parameter.                         |
| `required`        | Lists mandatory parameters.                   |

Notice that `limit` is not included in the `required` array.

This tells Gemini that it can omit that parameter.

**The complete process:**

<div style="max-width:799px; margin:0 auto; padding:15px 16px; border:1px solid #e2e2e2; border-radius:14px; background:#fcfcfc; text-align:center; font-family:'Segoe UI',system-ui,sans-serif; color:#111;">
  <div style="padding:20px 10px 10px; border-radius:10px; background:#e8eefc;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">Java Methods</div>
    <div style="font-size:14px; line-height:28px; color:#555;">getTransactions(String accountId, Integer limit)</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; border-radius:10px; background:#f0ebfb;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">Spring AI JSON Schema Generator</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Examines parameter types and annotations.</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; border-radius:10px;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">JSON Schema</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Defines parameter names, types, descriptions and required status.</div>
  </div>
  <div style="font-size:18px; line-height:41px; color:#555;">&#8595;</div>
  <div style="padding:20px 10px 10px; background:#e3f4ec;">
    <div style="font-size:18px; font-weight:600; line-height:24px;">Gemini</div>
    <div style="font-size:14px; line-height:28px; color:#555;">Uses the schema to prepare tool-call arguments.</div>
  </div>

</div>

This is why parameter descriptions and required/optional settings matter so much.



## **5. Can a Tool have multiple parameters?**

Absolutely!

A tool can accept multiple parameters of different types.

For example, our Banking AI Assistant could have:

```
@Tool(
    description = "Transfer a specified amount between two bank accounts."
)
public String transferMoney(

    @ToolParam(
        description = "Source bank account identifier."
    )
    String fromAccount,

    @ToolParam(
        description = "Destination bank account identifier."
    )
    String toAccount,

    @ToolParam(
        description = "Amount to transfer in NPR."
    )
    double amount
) {

    return "Transfer request received for NPR " + amount;
}
```

Gemini might generate this tool request:

```
{
  "fromAccount": "ACC101",
  "toAccount": "ACC202",
  "amount": 5000.0
}
```

Spring AI maps these values to the corresponding Java parameters.

The method receives:

```
transferMoney(
    "ACC101",
    "ACC202",
    5000.0
);
```

Notice that Java receives the arguments in the correct order, based on the generated schema and parameter names.

**Security warning:** This is only a demonstration. Never execute a real transfer using LLM-supplied account IDs and amounts without independently checking authenticated ownership, permissions, available funds, limits and transaction confirmation.

## **6. Which Java parameter types can we use?**

Spring AI's method-based tools support many Java types.

| Java type             | Example                         |
| --------------------- | ------------------------------- |
| `String`              | Account ID                      |
| `int` / `Integer`     | Transaction limit               |
| `double` / `Double`   | Amount                          |
| `boolean` / `Boolean` | Account status                  |
| `LocalDate`           | Transaction date                |
| `Enum`                | Account type                    |
| POJO / Java Record    | Structured customer information |
| `List`                | Multiple requested values       |
| `Map`                 | Key-value information           |

There are some limitations:

- Avoid `Optional` as a tool parameter; use `@ToolParam(required = false)` or `@Nullable`.
- Avoid asynchronous types such as `CompletableFuture`.
- Avoid reactive types such as `Mono` and `Flux`.

These limitations are particularly important when designing tool signatures.


## **7. Putting everything together — BankingTools.java**

Let's combine what we have learned into one practical example.

Complete lesson example

```

package com.example.banking.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BankingTools {

    @Tool(
        name = "getTransactions",
        description = "Retrieve recent banking transactions " +
                      "for a specified account."
    )
    public String getTransactions(

        @ToolParam(
            description = "Unique bank account identifier."
        )
        String accountId,

        @ToolParam(
            description = "Maximum number of transactions to retrieve.",
            required = false
        )
        Integer limit

    ) {

        // Apply default value
        if (limit == null) {
            limit = 5;
        }

        // Mock data for learning
        return "Showing " + limit +
               " transactions for account " + accountId;
    }
}

```

Let's test our understanding.

**Request 1:**

```
Show me 10 transactions for ACC101.
```

Expected Java execution:

```
getTransactions("ACC101", 10);
```

Expected result:

```
Showing 10 transactions for account ACC101
```

**Request 2:**

```
Show me transactions for ACC101.
```

Expected Java execution:

```
getTransactions("ACC101", null);
```

Expected result:

```
Showing 5 transactions for account ACC101
```

These are illustrative tool-call inputs and outputs. Gemini determines the arguments, while Spring AI performs the mapping and execution.

## **8. Common mistakes beginners should avoid**

| Mistake                                       | Correct approach                                              |
| --------------------------------------------- | ------------------------------------------------------------- |
| Forgetting parameter descriptions             | Use `@ToolParam`                                              |
| Making every parameter required unnecessarily | Mark optional parameters with `required = false`              |
| Assuming optional means a default value       | Handle `null` in Java                                         |
| Trusting LLM-generated inputs                 | Validate inputs in Java                                       |
| Using `Optional` as a tool parameter          | Use nullable reference types                                  |
| Assuming Gemini understands Java source code  | Remember that it receives the tool definition and JSON Schema |
