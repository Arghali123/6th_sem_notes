# **Lesson 6.10 — Error Handling in Tool Calling**

Today we'll learn how to handle failures when an AI assistant invokes Java tools. This is especially important for our Banking AI Assistant: imagine the AI requests a money transfer, but the account doesn't exist or the database is temporarily unavailable. We must handle that safely.

## **1. Why do we need error handling?**

A tool is ordinary Java code, so it can fail just like any other application component.

For example, our Banking AI Assistant might encounter:

| Failure                  | Example                                     |
| ------------------------ | ------------------------------------------- |
| Invalid input            | Transfer amount is negative                 |
| Business rule violation  | Insufficient account balance                |
| Missing data             | Account ID does not exist                   |
| Authorization failure    | User tries to access another user's account |
| Infrastructure failure   | PostgreSQL is unavailable                   |
| External service failure | Banking API times out                       |

Without proper error handling, an exception could interrupt the tool-calling flow and cause the user's request to fail.

**The important idea:** We need to decide whether an error should be explained to the AI model so it can respond gracefully, or propagated to our application so it can handle the failure itself.

Spring AI provides `ToolExecutionException` and `ToolExecutionExceptionProcessor` for this.


## **2. How error handling works in Spring AI**

Here's the simplified flow:

![ToolException](../Phase6_Images/exception-flow.svg)

Let's understand the important classes.

### **A.&#x20;**`ToolExecutionException`

Spring AI wraps a tool execution failure in this exception before handing it to the exception processor.

You generally don't need to manually create it when using ordinary `@Tool` methods. Spring AI handles the tool execution lifecycle.

### **B.&#x20;**`ToolExecutionExceptionProcessor`

This is the interface responsible for deciding what happens after a tool fails.

Its main method is:

```java
String process(ToolExecutionException exception);
```

It has two possible outcomes:

1. Return an error message that Spring AI sends back to the LLM.
2. Throw an exception so the calling application handles it.


## **3. Spring AI's default error-handling behavior**

Spring AI automatically configures a `DefaultToolExecutionExceptionProcessor`.

For Spring AI 2.0.x, its default behavior is:

| Exception type     | Default behavior                 |
| ------------------ | -------------------------------- |
| `RuntimeException` | Error message is sent to the LLM |
| Checked exception  | Propagated to the caller         |
| Java `Error`       | Propagated to the caller         |

This means a `RuntimeException` doesn't necessarily terminate the whole conversation. The LLM can receive the error message and generate a suitable response.


### **Example**

Suppose our banking tool looks like this:

```java
@Component
public class BankingTools {

    @Tool(description = "Retrieve the balance of a bank account.")
    public String getBalance(String accountId) {

        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException(
                "Account ID cannot be empty"
            );
        }

        if (!accountId.equals("ACC101")) {
            throw new IllegalArgumentException(
                "Account not found"
            );
        }

        return "Account balance: NPR 25,000";
    }
}
```

Imagine the LLM requests:

```json
{
  "accountId": "ACC999"
}
```

The Java method throws:

```java
throw new IllegalArgumentException("Account not found");
```

Because `IllegalArgumentException` is a `RuntimeException`, the default processor sends its error message back to the LLM.

The LLM can then respond:

> I couldn't find account ACC999. Please check the account ID and try again.

**Notice:** The LLM didn't fix the database or execute the method again automatically. It simply received the error information and generated a response. It may request another tool call if appropriate.

## **4. Configure error handling yourself**

Sometimes we don't want the error message to go back to the LLM. For example, a database outage or an unexpected internal exception should usually be handled by our backend.

Spring AI provides this property:

```yaml
spring:
  ai:
    tools:
      throw-exception-on-error: true
```

With `true`, tool execution errors are thrown for the caller to handle instead of being converted into messages for the LLM.

With `false`, the default, eligible runtime exceptions are converted into messages for the LLM.


You can also configure the processor through Java:

```java
@Configuration
public class ToolErrorConfig {

    @Bean
    ToolExecutionExceptionProcessor toolExecutionExceptionProcessor() {
        return new DefaultToolExecutionExceptionProcessor(true);
    }
}
```

Important imports:

```java
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.ai.tool.execution.DefaultToolExecutionExceptionProcessor;
```

The constructor argument `true` tells the default processor to throw errors rather than send them to the LLM.

Use this approach when you want your application to own the error response—for example, through a Spring MVC exception handler.

## **5. Best practices: don't expose internal errors to the LLM**

This is especially important in our Banking AI Assistant.

Imagine PostgreSQL throws this exception:

```plaintext
org.postgresql.util.PSQLException:
FATAL: password authentication failed for user...
```

We should not expose database credentials, SQL details, stack traces, or internal infrastructure information to the model or user.

Instead, distinguish between expected business failures and unexpected system failures.

**Expected business failure:** Return a safe, meaningful message.

```java
if (amount <= 0) {
    throw new IllegalArgumentException(
        "Transfer amount must be greater than zero."
    );
}
```

**Unexpected system failure:** Log the technical details on the server and return a generic message through your application's error-handling path.

```java
try {
    return bankingService.getBalance(accountId);

} catch (DataAccessException ex) {

    log.error("Failed to retrieve account balance", ex);

    throw new IllegalStateException(
        "The banking service is temporarily unavailable."
    );
}
```

This example assumes `log` is configured in the class and `DataAccessException` is imported from Spring.

A few rules to remember:

- Never expose stack traces or database details to the LLM.
- Never treat an error message generated by the LLM as proof that an operation succeeded.
- Never automatically retry a money transfer just because an exception occurred. First determine whether the transaction actually committed.
- Log technical details securely, but return safe messages.
- Keep authorization checks and validation inside Java code.

## **6. Which approach should we use?**

| Situation                 | Recommended handling                             |
| ------------------------- | ------------------------------------------------ |
| Invalid user input        | Safe business error message                      |
| Account not found         | Safe business error message                      |
| Insufficient balance      | Safe business error message                      |
| Unauthorized access       | Reject the operation; don't leak account details |
| Database outage           | Log details and handle at application level      |
| Unexpected internal error | Propagate and handle at application level        |

For our project, we will use safe business exceptions for expected failures and application-level handling for unexpected infrastructure failures.

**Version note:** These examples use the Spring AI 2.0.x error-handling API, matching your Spring AI 2.0.1 setup. The official [Spring AI Tool Calling documentation](https://docs.spring.io/spring-ai/reference/2.0/api/tools.html?utm_source=chatgpt.com) describes this exception processor.

## **7. Lesson 6.10 — Quick revision**

Before the checkpoint, make sure you understand these five concepts:

1. `ToolExecutionException` — represents a tool execution failure.
2. `ToolExecutionExceptionProcessor` — decides how the failure is handled.
3. Default behavior — eligible `RuntimeException` messages go back to the LLM.
4. `spring.ai.tools.throw-exception-on-error=true` — makes the processor throw errors to the caller.
5. Safe error handling — never expose sensitive internal details.
