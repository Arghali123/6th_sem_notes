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
<div style="max-width:799px; margin:0 auto; padding:16px 16px 14px; border:1px solid #e2e2e2; border-radius:14px; background:#fcfcfc; font-family:'Segoe UI',system-ui,sans-serif; color:#111;">
  <div style="line-height:24px;"><span style="display:inline-block; padding:0 8px; border-radius:12px; background:#fdd9d9; color:#d92d2d; font-size:13.5px; font-weight:600;">Poor description</span></div>
  <div style="margin-top:30px; padding:20px 22px 16px; border:1px solid #ddd; border-radius:28px; background:#e8e8e8;">
    <div style="display:flex; justify-content:space-between; align-items:center; height:24px;">
      <div style="display:flex; align-items:center; gap:12px; font-size:15px; font-weight:600;">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="8 7 3 12 8 17"/><polyline points="16 7 21 12 16 17"/><line x1="14" y1="5" x2="10" y2="19"/></svg>
        <span>Java</span>
      </div>
      <div style="display:flex; align-items:center; gap:24px;">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="3" y1="12" x2="19" y2="12"/><polyline points="14 7 19 12 14 17"/><line x1="3" y1="6" x2="3" y2="18" transform="translate(0 0)" stroke-opacity="0"/></svg>
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="13" height="13" rx="4"/><path d="M16 8V6a3 3 0 0 0-3-3H6a3 3 0 0 0-3 3v7a3 3 0 0 0 3 3h2"/></svg>
      </div>
    </div>
    <div style="margin-top:16px; text-align:left; font-family:Consolas,'Courier New',monospace; font-size:13.5px; line-height:25px; color:#2f7d32;"><span style="color:#6b3fb8;">description</span> <span style="color:#111;">=</span> "Get account information"</div>
  </div>
  <div style="margin-top:32px; font-size:15.5px; line-height:24px; color:#555;">Too generic. It doesn't explain exactly what information the tool retrieves.</div>
  <div style="margin-top:24px; border-top:1px solid #ececec;"></div>
  <div style="margin-top:26px; line-height:24px;"><span style="display:inline-block; padding:0 8px; border-radius:12px; background:#d3f1e1; color:#17803d; font-size:13.5px; font-weight:600;">Better description</span></div>
  <div style="margin-top:30px; padding:20px 22px 16px; border:1px solid #ddd; border-radius:28px; background:#e8e8e8;">
    <div style="display:flex; justify-content:space-between; align-items:center; height:24px;">
      <div style="display:flex; align-items:center; gap:12px; font-size:15px; font-weight:600;">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="8 7 3 12 8 17"/><polyline points="16 7 21 12 16 17"/><line x1="14" y1="5" x2="10" y2="19"/></svg>
        <span>Java</span>
      </div>
      <div style="display:flex; align-items:center; gap:24px;">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="3" y1="12" x2="19" y2="12"/><polyline points="14 7 19 12 14 17"/></svg>
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="13" height="13" rx="4"/><path d="M16 8V6a3 3 0 0 0-3-3H6a3 3 0 0 0-3 3v7a3 3 0 0 0 3 3h2"/></svg>
      </div>
    </div>
    <div style="margin-top:16px; text-align:left; font-family:Consolas,'Courier New',monospace; font-size:13.5px; line-height:25px; color:#2f7d32;">
      <div><span style="color:#6b3fb8;">description</span> <span style="color:#b1308f;">=</span></div>
      <div style="padding-left:16px;">"Retrieve the customer's current available bank balance in NPR."</div>
    </div>
  </div>
  <div style="margin-top:32px; font-size:15.5px; line-height:24px; color:#555;">Clearly explains what information the tool returns and its context.</div>
</div>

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

<div style="max-width:799px; margin:0 auto; padding:19px 15px 20px; border:1px solid #e2e2e2; border-radius:14px; background:#fcfcfc; font-family:'Segoe UI',system-ui,sans-serif; color:#111;">
  <div style="font-size:17px; font-weight:600; line-height:24px;">Tool Description</div>
  <div style="margin-top:19px; line-height:24px;"><span style="display:inline-block; padding:0 9px; border-radius:12px; background:#dceeff; color:#1a8cff; font-size:12.5px; font-weight:600;">Describes the entire method</span></div>
  <div style="margin-top:19px; font-size:17px; line-height:26px;">"Retrieve transactions for a specified bank account."</div>
  <div style="margin-top:29px; border-top:1px solid #e8e8e8;"></div>
  <div style="margin-top:31px; font-size:17px; font-weight:600; line-height:24px;">Parameter Description</div>
  <div style="margin-top:18px; line-height:24px;"><span style="display:inline-block; padding:0 9px; border-radius:12px; background:#e9dcfa; color:#7b42b8; font-size:12.5px; font-weight:600;">Describes individual inputs</span></div>
  <ul style="margin:20px 0 0; padding-left:41px; font-size:17px; line-height:24px;">
    <li><code style="padding:1px 5px; border-radius:4px; background:#f1f1f1; font-family:Consolas,monospace; font-size:15px;">accountId</code> : The unique identifier of the bank account.</li>
    <li style="margin-top:12px;"><code style="padding:1px 5px; border-radius:4px; background:#f1f1f1; font-family:Consolas,monospace; font-size:15px;">limit</code> : Maximum number of recent transactions to retrieve.</li>
  </ul>
</div>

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
