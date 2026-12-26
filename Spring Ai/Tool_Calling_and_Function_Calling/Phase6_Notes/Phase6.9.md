# **Lesson 6.9 — Tool Security in Spring AI**

This is one of the most important lessons in Phase 6. Why? Because tools allow an AI application to do more than generate text: they can retrieve private information, update records, send emails, or even initiate financial operations.

A poorly secured tool can expose sensitive data or allow unauthorized actions.

Let's learn how to prevent that using Spring AI and Spring Security.

## **1. Why is Tool Security important?**

Imagine a user asks your Banking AI Assistant:

> "Show me the balance of account ACC101."

The LLM requests:

```java
getBalance("ACC101");
```

But what if `ACC101` belongs to another customer?

If our application blindly executes the method, we could expose another customer's financial information.

That's a security vulnerability!

**Remember this golden rule:**

> The LLM can request an operation, but your Java application must decide whether that operation is allowed.

The LLM is not an authentication or authorization system. Spring AI handles tool execution; your application owns the security decisions.

## **2. Understand the four major security principles**

| Principle        | Meaning                                           |
| ---------------- | ------------------------------------------------- |
| Authentication   | Who is the user?                                  |
| Authorization    | What is the user allowed to do?                   |
| Input validation | Are the supplied parameters valid?                |
| Least privilege  | Does the tool have only the permissions it needs? |

Let's understand each through our Banking AI Assistant.

### **A. Authentication**

Authentication identifies the user.

For example:

- Student A logs in.
- Spring Security authenticates Student A.
- The application obtains Student A's authenticated identity.

We should obtain the user ID from the trusted authentication context, not from a value supplied by the LLM.

### **B. Authorization**

Authorization checks whether the authenticated user is allowed to access a particular resource.

Suppose:

| User      | Account |
| --------- | ------- |
| Student A | ACC101  |
| Student B | ACC202  |

Student A should not be able to retrieve Student B's account information.

Even if the LLM requests `getBalance("ACC202")`, the Java application must reject the request.

### **C. Input validation**

Suppose the LLM requests:

```json
{
  "accountId": ""
}
```

We should reject an empty account ID.

We should also validate:

- Account ID format.
- Transaction amount.
- Maximum transfer limits.
- Account status.
- Required parameters.

### **D. Least privilege**

Suppose a tool only needs to retrieve account information.

It should not have permission to modify account information or transfer money.

This reduces the damage if a tool is misused.

## **3. Major security concept — ToolContext**

Now let's learn something particularly useful in Spring AI 2.0.

**What is ToolContext?**

`ToolContext` allows us to pass additional application-controlled information to a tool without exposing that information to the LLM.

Examples include:

- Authenticated user ID.
- Tenant ID.
- Request-specific information.
- Application security context.

The important distinction:

**Tool parameters** are supplied by the LLM.

**ToolContext** contains additional information supplied by your application.

The context is not sent to the model.


### **Visual explanation**
![Phase6.9 Fig1](../Phase6_Images/Phase6.9_Fig1.svg)

Notice that the LLM never gets to decide the authenticated user's identity.

## **4. Practical Java example — Secure Banking Tool**

Let's implement this carefully.

We'll use mock data and assume Spring Security authentication is already configured.

### **Step 1 — Create a repository method**

Suppose we have an `AccountRepository`.

```java
public interface AccountRepository {

    Account findByAccountIdAndUserId(
            String accountId,
            String userId
    );
}
```

This method retrieves an account only when both the account ID and authenticated user ID match.

In a real Spring Data JPA application, this could be:

```java
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountIdAndUserId(
            String accountId,
            String userId
    );
}
```

The important part is that we're checking ownership as part of the database query.

### **Step 2 — Create the secure tool**

`SecureBankingTools.java`

```java
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class SecureBankingTools {

    private final AccountRepository accountRepository;

    public SecureBankingTools(
            AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Tool(description = "Retrieve the balance of an account")
    public String getBalance(

            @ToolParam(description = "Bank account ID")
            String accountId,

            ToolContext toolContext
    ) {

        // Obtain trusted user ID from application context
        String userId = (String) toolContext
                .getContext()
                .get("authenticatedUserId");

        if (userId == null || userId.isBlank()) {
            throw new SecurityException(
                    "User authentication required"
            );
        }

        // Verify account ownership
        var account = accountRepository
                .findByAccountIdAndUserId(accountId, userId)
                .orElseThrow(() ->
                        new SecurityException(
                                "Account access denied"
                        )
                );

        return "Your balance is " + account.getBalance();
    }
}
```

Let's understand the most important lines.

**1. ToolContext parameter**

```java
ToolContext toolContext
```

This receives application-provided context. Spring AI recognizes it as tool context rather than an ordinary model-supplied tool parameter.

**2. Obtain authenticated user ID**

```java
String userId = (String) toolContext
        .getContext()
        .get("authenticatedUserId");
```

We retrieve the identity provided by our application.

**3. Check ownership**

```java
accountRepository.findByAccountIdAndUserId(
        accountId, userId
);
```

This is the actual authorization check.

Even if the LLM supplies another customer's account ID, the query will not return that customer's account.

### **Step 3 — Pass trusted context from the application**

Now let's see where `authenticatedUserId` comes from.

Suppose we have a controller using Spring Security's `@AuthenticationPrincipal`.

```java
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/banking")
public class BankingController {

    private final BankingAssistantService assistantService;

    public BankingController(
            BankingAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public String chat(
            @RequestBody String question,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {

        String authenticatedUserId = principal.getUserId();

        return assistantService.ask(
                question,
                authenticatedUserId
        );
    }
}
```

Here, `AppUserPrincipal` represents your application's custom authenticated principal.

The user ID comes from the authenticated Spring Security context, not from the request body.

### **Step 4 — Pass ToolContext through ChatClient**

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class BankingAssistantService {

    private final ChatClient chatClient;
    private final SecureBankingTools bankingTools;

    public BankingAssistantService(
            ChatClient.Builder builder,
            SecureBankingTools bankingTools) {

        this.chatClient = builder.build();
        this.bankingTools = bankingTools;
    }

    public String ask(String question, String userId) {

        return chatClient.prompt()
                .user(question)
                .tools(bankingTools)
                .toolContext(Map.of(
                        "authenticatedUserId", userId
                ))
                .call()
                .content();
    }
}
```

The key line:

```java
.toolContext(Map.of(
    "authenticatedUserId", userId
))
```

This passes the authenticated identity to the tool without sending it to the LLM.


## **5. What security mistakes should we avoid?**

These are especially important for your future projects.

**Mistake 1 — Trusting the LLM's user ID**

Bad approach:

```java
@Tool
public String getBalance(String userId) {
    // Directly trust model-supplied ID
    return repository.getBalance(userId);
}
```

Better: obtain user identity from authenticated application context.

**Mistake 2 — Checking only the account ID**

Bad approach:

```java
repository.findByAccountId(accountId);
```

Better:

```java
repository.findByAccountIdAndUserId(
    accountId, authenticatedUserId
);
```

**Mistake 3 — Exposing every operation**

Don't expose sensitive operations unnecessarily. A user who only needs to check a balance doesn't need a money-transfer tool.

**Mistake 4 — Allowing transfers without validation**

Always validate ownership, destination, amount, balance, transfer limits and transaction state.

## **6. How should we secure sensitive operations?**

Consider this tool:

```java
@Tool(description = "Transfer money between accounts")
public String transferMoney(
        String fromAccount,
        String toAccount,
        BigDecimal amount
) {
    // Transfer implementation
}
```

Should the LLM be allowed to execute this immediately?

**Absolutely not!**

A safer application workflow is:

1. **LLM requests a transfer**

   The model proposes the source, destination and amount.
2. **Application validates the request**

   Check authentication, ownership, amount, balance and transfer limits.
3. **Application requests user confirmation**

   Show the exact transaction details to the authenticated user.
4. **User explicitly approves**

   Verify that the approval applies to this exact transaction.
5. **Application executes the transaction**

   Use server-side authorization, database transactions and appropriate idempotency protection.
6. **Return the actual transaction result**

   Never report success unless the underlying operation confirms success.

**Version-specific note:** Spring AI's built-in Tool Call Confirmation feature was introduced in Spring AI 2.1.0. Since your project uses Spring AI 2.0.1, don't copy the 2.1 `requiresConfirmation` examples expecting them to work. For now, implement the approval workflow in your application.



## **7. Applying these principles to your AI Skill and Career Management Platform**

The same security principles apply to your long-term project.

Suppose Student A asks:

> "Show my academic performance and skill gaps."

Your application should:

1. Authenticate Student A using Spring Security.
2. Obtain Student A's ID from the security context.
3. Pass the ID using `ToolContext`.
4. Retrieve only Student A's academic records.
5. Reject access to another student's records.

This is particularly important when using PostgreSQL and pgvector for student-specific information.

## **8. Lesson 6.9 — Important revision notes**

| Concept          | Remember                                   |
| ---------------- | ------------------------------------------ |
| Authentication   | Identify the user.                         |
| Authorization    | Check access permissions.                  |
| ToolContext      | Pass trusted application context to tools. |
| Input validation | Validate model-supplied parameters.        |
| Least privilege  | Give tools only necessary permissions.     |
| Confirmation     | Require approval for sensitive actions.    |

The most important principle of this lesson:

**Never allow the LLM to become the authority for security decisions.**
