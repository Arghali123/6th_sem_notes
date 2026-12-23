# **Lesson 6.6 — Tool Results in Spring AI**

## **1. What are Tool Results?**

When an LLM requests a tool, Spring AI executes the corresponding Java method. The value returned by that method is called the **tool result**.

Think of it this way:

- **Tool parameters:** Information sent *to* the Java method.
- **Tool results:** Information returned *from* the Java method.

For example, our Banking AI Assistant receives:

> "What is the balance of account ACC101?"

The LLM may request the `getBalance()` tool with `ACC101` as its parameter.

The Java method executes and returns:

```java
"Account ACC101 has a balance of NPR 25,000."
```

That returned value is the tool result.

## **2. How does Spring AI handle tool results?**

Let's understand the complete flow:

<div style="font-family:'Segoe UI',system-ui,sans-serif;background:#fcfcfc;border:1px solid #e3e3e3;border-radius:12px;padding:12px;">
<div style="background:#e9effb;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">1. User asks a question</div>
<div>"What is my account balance?"</div>
</div>
<div style="text-align:center;height:42px;line-height:42px;font-size:16px;color:#555;">↓</div>
<div style="background:#e9effb;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">2. LLM requests a tool</div>
<div><span style="font-family:Consolas,monospace;font-size:14px;background:#f3f4f4;border-radius:4px;padding:1px 5px;color:#111;">getBalance("ACC101")</span></div>
</div>
<div style="text-align:center;height:42px;line-height:42px;font-size:16px;color:#555;">↓</div>
<div style="background:#e5f5ef;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">3. Spring AI executes Java method</div>
<div><span style="font-family:Consolas,monospace;font-size:14px;background:#f3f4f4;border-radius:4px;padding:1px 5px;color:#111;">getBalance("ACC101")</span></div>
</div>
<div style="text-align:center;height:42px;line-height:42px;font-size:16px;color:#555;">↓</div>
<div style="background:#e5f5ef;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">4. Java method returns tool result</div>
<div><span style="font-family:Consolas,monospace;font-size:14px;background:#f3f4f4;border-radius:4px;padding:1px 5px;color:#111;">"NPR 25,000"</span></div>
</div>
<div style="text-align:center;height:42px;line-height:42px;font-size:16px;color:#555;">↓</div>
<div style="background:#e9effb;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">5. LLM receives the result</div>
<div>It uses the result to formulate an answer.</div>
</div>
<div style="text-align:center;height:42px;line-height:42px;font-size:16px;color:#555;">↓</div>
<div style="background:#e5f5ef;border-radius:8px;padding:12px;text-align:center;font-size:16px;line-height:26px;color:#111;">
<div style="font-weight:600;">6. Final response to user</div>
<div>"Your current balance is NPR 25,000."</div>
</div>
</div>

**Important:** The LLM does not directly execute your Java method. Spring AI coordinates tool execution and sends the result back to the model.

## **3. What types of values can a tool return?**

Spring AI supports several return types, provided the returned value can be serialized.

| Return type        | Example                  |
| ------------------ | ------------------------ |
| `String`           | `"NPR 25,000"`           |
| `Integer`          | `25000`                  |
| `Boolean`          | `true`                   |
| Java record / POJO | `AccountBalance`         |
| `List`             | List of transactions     |
| `void`             | No explicit return value |

Spring AI uses a `ToolCallResultConverter` to convert the Java result into a string that can be sent to the model. By default, `DefaultToolCallResultConverter` uses Jackson for serialization.


### **Example: Returning a Java record**

Instead of returning a simple string, let's return structured account information.

**Step 1 — Create the response record**

`AccountBalance.java`

```java
import java.math.BigDecimal;

public record AccountBalance(
        String accountId,
        BigDecimal balance,
        String currency
) {}
```

**Step 2 — Create the tool**

`BankingTools.java`

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BankingTools {

    @Tool(description = "Retrieve the balance of a bank account")
    public AccountBalance getBalance(
            @ToolParam(description = "Bank account ID")
            String accountId
    ) {

        // Mock data for learning purposes
        return new AccountBalance(
                accountId,
                new BigDecimal("25000.00"),
                "NPR"
        );
    }
}
```

**What happens here?**

1. The LLM requests `getBalance("ACC101")`.
2. Spring AI executes the Java method.
3. The method returns an `AccountBalance` object.
4. Spring AI converts the object into JSON.
5. The JSON result is sent back to the LLM.

The serialized result will look conceptually like this:

```json
{
  "accountId": "ACC101",
  "balance": 25000.00,
  "currency": "NPR"
}
```

The LLM can now use these structured details to generate a natural-language answer.

For example:

> Your account ACC101 currently has a balance of NPR 25,000.

**Why return a record instead of a String?**

Because structured results are easier for applications and models to interpret when multiple pieces of information are involved.

## **4. Important concept —&#x20;**`returnDirect`

Here is something interesting!

By default, Spring AI sends the tool result back to the LLM so that it can generate a final response.

But what if we don't want the LLM to process the result again?

Spring AI provides:

```java
@Tool(returnDirect = true)
```

This tells Spring AI to return the tool result directly to the caller instead of sending it back to the model.


### **Compare both approaches**

<div style="font-family:'Segoe UI',system-ui,sans-serif;background:#fcfcfc;border:1px solid #e3e3e3;border-radius:14px;padding:18px 15px 14px;">
<div style="font-size:20px;font-weight:600;line-height:28px;color:#111;">Default behavior</div>
<div style="display:inline-block;background:#dcebfd;color:#0b7cf0;font-size:14px;font-weight:600;line-height:25px;padding:0 9px;border-radius:13px;margin:10px 0;">returnDirect = false</div>
<div style="background:#eef3fb;border-radius:10px;height:52px;line-height:52px;text-align:center;font-size:20px;color:#111;">Java Tool Result</div>
<div style="text-align:center;height:40px;line-height:40px;font-size:18px;color:#555;">↓</div>
<div style="background:#eef3fb;border-radius:10px;height:52px;line-height:52px;text-align:center;font-size:20px;color:#111;">LLM processes the result</div>
<div style="text-align:center;height:40px;line-height:40px;font-size:18px;color:#555;">↓</div>
<div style="background:#e6f5ef;border-radius:10px;height:52px;line-height:52px;text-align:center;font-size:20px;color:#111;">Final natural-language response</div>
<div style="border-top:1px solid #ececec;margin:20px 0 23px;"></div>
<div style="font-size:20px;font-weight:600;line-height:28px;color:#111;">Direct behavior</div>
<div style="display:inline-block;background:#d8f3e1;color:#15893e;font-size:14px;font-weight:600;line-height:25px;padding:0 9px;border-radius:13px;margin:10px 0;">returnDirect = true</div>
<div style="background:#e6f5ef;border-radius:10px;height:52px;line-height:52px;text-align:center;font-size:20px;color:#111;">Java Tool Result</div>
<div style="text-align:center;height:40px;line-height:40px;font-size:18px;color:#555;">↓</div>
<div style="background:#e6f5ef;border-radius:10px;height:52px;line-height:52px;text-align:center;font-size:20px;color:#111;">Returned directly to caller</div>
<div style="font-size:15px;color:#666;margin-top:10px;">The additional LLM processing step is skipped.</div>
</div>

### **Code example**

```java
@Tool(
    description = "Retrieve account balance",
    returnDirect = true
)
public AccountBalance getBalance(String accountId) {

    return new AccountBalance(
            accountId,
            new BigDecimal("25000.00"),
            "NPR"
    );
}
```

**When should we use it?**

- Default behavior: When the LLM should explain, summarize, or interpret the result.
- `returnDirect = true`: When the tool result itself is the final output and another LLM call isn't needed.

One important detail: with `returnDirect = true`, the LLM does not get another opportunity to turn the result into a friendly sentence. Your application receives the tool result directly.


## **5. Important points to remember**

1. A tool result is the value returned by the Java tool method.
2. Spring AI converts the result into a format the model can process.
3. The default result converter uses Jackson serialization.
4. Java records and POJOs are useful for structured tool results.
5. By default, the result goes back to the LLM.
6. `returnDirect = true` skips the additional model call.
7. Avoid unsupported return types such as `Optional`, `CompletableFuture`, `Mono`, and `Flux` for method-based tools.


## **6. Why does this matter in real applications?**

Think about our **Banking AI Assistant**:

- `getBalance()` → returns an account balance.
- `getTransactions()` → returns a list of transaction records.
- `getAccountDetails()` → returns a structured account object.
- `transferMoney()` → could return a transfer confirmation object.

These results let the LLM explain what happened to the user. However, the application must independently verify authorization and transaction outcomes; never treat an LLM-generated statement as proof that a transaction succeeded.
