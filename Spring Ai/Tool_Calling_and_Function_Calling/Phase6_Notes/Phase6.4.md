# **🟠 Lesson 6.4 — Tool Descriptions in Spring AI**

## **1. What is a Tool Description?**

In our previous lesson, we created this tool:

```
@Tool(
    name = "getBalance",
    description = "Retrieve the customer's current bank balance"
)
public String getBalance() {

    return "NPR 25000";
}
```

Let's focus on this part:

```
description = "Retrieve the customer's current bank balance"
```

This is called the **Tool Description**.

A Tool Description tells the LLM:

- What the tool does.
- What information it provides.
- When the tool should be used.
- Any important limitations or conditions.

Think of it as instructions that help Gemini understand the purpose of your Java method.

**Important:** A tool description is not the Java method's implementation. It guides the model's tool-selection decision; your Java code still controls what actually happens.

## **2. Why are Tool Descriptions important?**

Imagine our Banking AI Assistant has two tools:

```
@Tool(description = "Get account information")
public String getBalance() {
    return "NPR 25000";
}

@Tool(description = "Get account information")
public String getTransactions() {
    return "Salary credited: NPR 40000";
}
```

Now the user asks:

```
Show me my recent transactions.
```

What's the problem?

Both tools have exactly the same description!

Gemini might have difficulty determining which tool is appropriate.

This is why writing clear, meaningful and specific descriptions matters.

Compare these descriptions:

![Phase6.4 Fig1](../Phase6_Images/Phase6.4_Fig1.svg)

## **3. How does Gemini use Tool Descriptions?**

Let's understand through three different user questions.

Suppose we have these three tools:

```
@Component
public class BankingTools {

    @Tool(
        description = "Retrieve the customer's current available bank balance in NPR."
    )
    public String getBalance() {
        return "NPR 25000";
    }

    @Tool(
        description = "Retrieve the customer's recent completed banking transactions, including transaction amounts and dates."
    )
    public String getTransactions() {
        return "Salary: NPR 40000";
    }

    @Tool(
        description = "Retrieve the customer's registered account type and account status."
    )
    public String getAccountDetails() {
        return "Savings Account - Active";
    }
}
```

Now consider these requests:

| User question                        | Appropriate tool      |
| ------------------------------------ | --------------------- |
| How much money do I have?            | `getBalance()`        |
| Show my recent payments.             | `getTransactions()`   |
| What type of bank account do I have? | `getAccountDetails()` |

Gemini examines the available tool definitions and selects the tool it considers appropriate.

Notice that the tool descriptions help distinguish similar-looking methods.

**Important:** Tool selection is probabilistic. A good description improves the chance of correct selection, but it does not guarantee it.


## **4. Five characteristics of a good Tool Description**

Let's establish some rules that you should follow when developing production-level AI applications.

**Rule 1 — Clearly explain the purpose**

Bad:

```
description = "Get data"
```

Good:

```
description =
    "Retrieve the customer's current account balance in NPR."
```

**Rule 2 — Explain when to use the tool**

Bad:

```
description = "Retrieve transactions"
```

Better:

```
description =
    "Retrieve recent account transactions when the customer asks to view their payment history."
```

**Rule 3 — Be specific about the returned information**

Bad:

```
description = "Get customer information"
```

Better:

```
description =
    "Retrieve the customer's registered account type, account status and account opening date."
```

**Rule 4 — Mention important limitations**

For example:

```
description =
    "Retrieve the customer's five most recent completed transactions. " +
    "This tool does not retrieve pending transactions."
```

This helps Gemini understand what the tool can and cannot provide.

**Rule 5 — Avoid misleading descriptions**

Never describe a tool as performing an operation that its Java implementation does not actually perform.

For example, don't describe a method as transferring money if it only checks an account balance.

## **5. What happens when Tool Descriptions are missing?**

Consider this example:

```
@Tool
public String getBalance() {

    return "NPR 25000";
}
```

What happens here?

Spring AI can use the method name `getBalance` as the description when no description is provided.

However, this is not ideal.

Why?

Because `getBalance` doesn't explain:

- Whether it retrieves a bank balance or a game balance.
- Whose balance it retrieves.
- Whether it returns the available or total balance.
- When the tool should be used.

Therefore, always provide meaningful descriptions.

The Spring AI documentation explicitly recommends providing descriptions because they help models understand when and how to use tools.


## **6. Tool Description vs Tool Parameter Description**

This is an important distinction, and we'll study parameter descriptions in greater depth in Lesson 6.5.

Suppose we create this tool:

```
@Tool(
    description = "Retrieve transactions for a specified bank account."
)
public String getTransactions(
        String accountId,
        int limit) {

    return "Transaction information";
}
```

There are two different levels of description.

![Phase6.4 Fig2](../Phase6_Images/Phase6.4_Fig2.svg)

Spring AI provides `@ToolParam` for describing individual parameters.

For example:

```
@Tool(
    description = "Retrieve recent transactions for a bank account."
)
public String getTransactions(

    @ToolParam(
        description = "Unique identifier of the bank account."
    )
    String accountId,

    @ToolParam(
        description = "Maximum number of recent transactions to retrieve."
    )
    int limit
) {

    return "Transaction information";
}
```

Here:

- `@Tool` describes the entire operation.
- `@ToolParam` describes the individual inputs.

Spring AI uses this information when generating the JSON input schema provided to the LLM.


## **7. An important security warning**

Suppose we write:

```
@Tool(
    description = "Transfer money from one account to another."
)
public String transferMoney(
        String accountId,
        double amount) {

    // Transfer implementation
}
```

Even if we write a perfect description, it does not make the operation secure.

A tool description is guidance for the LLM, not an authorization mechanism.

For our banking application:

- Never trust an account ID supplied by the LLM as proof of ownership.
- Never rely on the description to prevent unauthorized transfers.
- Validate all inputs in Java.
- Enforce account ownership and transaction permissions in the backend.

We'll explore this properly in Lesson 6.9 — Tool Security.

## **8. Practical exercise — Improve these descriptions**

Before moving ahead, try improving these three descriptions.

| Tool                | Poor description |
| ------------------- | ---------------- |
| `getBalance()`      | Get balance      |
| `getTransactions()` | Get transactions |
| `transferMoney()`   | Transfer         |

Think about what information Gemini needs to select each tool correctly.

For example, a better description for `getBalance()` could be:

```
@Tool(
    description =
        "Retrieve the authenticated customer's current available bank balance in NPR."
)
```

Notice how much clearer that is!

## **9. Lesson 6.4 — Revision Notes**

Let's summarize what you've learned.

- What Tool Descriptions are.
- Why descriptions are important.
- How Gemini uses descriptions to select tools.
- Good vs poor Tool Descriptions.
- What happens when descriptions are missing.
- Difference between `@Tool` and `@ToolParam`.
- Why descriptions cannot replace security and validation.

**The most important takeaway:**

A Tool Description helps the LLM understand *what a Java method does and when to use it*. It does not control or authorize the actual execution.
