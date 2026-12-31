# Lesson 7.2 — Understanding the Agent Loop

## 1. First, understand the problem
In Lesson 7.1, we learned that an AI Agent can:
- Understand a user's goal.
- Decide which tool to use.
- Execute the tool.
- Observe the result.
- Decide what to do next.

But here's an important question:

**How does an AI Agent continuously perform these operations until the user's goal is achieved?**

The answer is the **Agent Loop**.

An Agent Loop is a repeated execution process in which an AI model decides what action to take, receives the result, and decides whether another action is necessary.

Think of it like this:

A developer debugging an application doesn't necessarily solve everything in one attempt.

1. Run the application.
2. Observe the error.
3. Investigate the cause.
4. Fix the problem.
5. Run the application again.
6. Check whether the problem is solved.

An AI Agent follows a similar pattern.

## 2. The five major stages of an Agent Loop

![Ai Agent2 Fig2](./Ai_Agent_Images/Ai_Agent2_Fig1.svg)

The most important part is that **the next action depends on the result of the previous action**.

## 3. Practical example — Banking AI Agent
Let's use our Banking AI Assistant from Phase 6.

Suppose the user asks:
> "Check my bank balance, retrieve my recent transactions, and tell me how much I spent this month."

Our application has three tools:
```
getBalance()
getTransactions()
calculateMonthlySpending()
```

The agent might execute the following workflow.

**Step-by-step execution**

#### 1. Understand the goal
   User wants their balance, transactions, and monthly spending.

#### 2. First decision
   The agent decides to retrieve the account balance.
   
   `getBalance()`
   
   Result: NPR 25,000
#### 3. Second decision
   The agent determines that transaction information is also required.

   `getTransactions()`
   
   Result: List of recent transactions.

#### 4. Third decision
   The agent needs to calculate monthly spending using the retrieved transactions.

   `calculateMonthlySpending()`
   
   Result: NPR 8,500

#### 5. Observe and finish
    The agent has the information required to answer the user.

Possible final response:
```
Your available balance is NPR 25,000.

Your monthly spending is NPR 8,500.

Here is your spending summary...
```

Notice that the agent performs multiple operations to achieve one user goal.

This is the power of an Agent Loop.

## 4. What does the Agent Loop look like internally?
Let's understand its programming structure.

An agent loop can be represented using pseudocode:
```
while (true) {

    // Step 1: Ask the AI what to do next
    Action action = ai.decide(goal, state);

    // Step 2: Check whether the goal is complete
    if (action.isFinished()) {
        break;
    }

    // Step 3: Execute the selected action
    Result result = execute(action);

    // Step 4: Store the result
    state.add(result);

    // Step 5: Repeat with updated state
}
```

Let's understand each part.
|Code	|Responsibility|
|-------|--------------|
|`ai.decide()`|	Determines the next action|
|`action.isFinished()`|	Checks the completion decision|
|`execute(action)`|	Executes the selected operation|
|`state.add(result)`|	Stores the observation|
|`while(true)`|	Repeats the execution process|

**Important**: This is educational pseudocode, not a ready-to-run Spring AI implementation.

## 5. How does Spring AI handle the Agent Loop?
Now let's connect this concept with your Spring AI knowledge.

Remember our Phase 6 implementation?
```
return chatClient.prompt()
        .user(question)
        .tools(bankingTools)
        .call()
        .content();
```

You might wonder:

**Does Spring AI automatically execute the tool-calling cycle?**

Yes!

When the model requests a tool call, Spring AI can execute the registered tool, send its result back to the model, and continue the interaction until the model produces a final response.

Conceptually:
```
Application
    |
    v
ChatClient
    |
    v
LLM decides to call a tool
    |
    v
Spring AI executes the tool
    |
    v
Tool result returned to LLM
    |
    v
LLM evaluates the result
    |
    +------ Another tool required?
    |               |
    |              YES
    |               |
    |          Execute again
    |
    NO
    |
    v
Final response
```

There is an important distinction here:
- **Spring AI tool execution loop**: Handles model-requested tool calls and their results.
- **Application-level agent loop**: Controls a broader task, including planning, state, stopping conditions, retries, approvals, and multiple interactions.

We'll learn how to implement the broader agent architecture as we progress through Phase 7.

## 6. Build a simplified Agent Loop in Java
Let's create a small educational implementation without an LLM first.

Why?

Because I want you to understand the programming structure before introducing AI decision-making.

Imagine an agent that needs to collect two pieces of banking information.

Example Java implementation — simplified agent orchestration
```
public class SimpleBankingAgent {

    public void execute() {

        boolean goalCompleted = false;

        while (!goalCompleted) {

            System.out.println("Agent is deciding...");

            String result = executeNextAction();

            System.out.println("Observation: " + result);

            if (result.equals("ALL_TASKS_COMPLETED")) {
                goalCompleted = true;
            }
        }

        System.out.println("Agent finished!");
    }

    private String executeNextAction() {

        // Educational decision logic

        return "ALL_TASKS_COMPLETED";
    }
}
```

**Understanding the code**4

`goalCompleted`

Tracks whether the agent has finished its objective.

`while (!goalCompleted)`

Keeps the agent working until the completion condition is satisfied.

`executeNextAction()`

Represents the agent's decision and action execution. In a real AI agent, the LLM would help determine the next action.

`result`

Represents the observation received after executing an action.

This example only demonstrates the loop structure. It doesn't yet implement actual LLM reasoning or tool selection.

**A critical production consideration**

Never allow an agent loop to run forever.

A production agent should have safeguards such as:
- Maximum iteration count.
- Execution timeout.
- Tool-call limits.
- Error handling.
- Permission checks.
- Human approval for sensitive actions.

For example:
```
int maxIterations = 10;
int iteration = 0;

while (!goalCompleted && iteration < maxIterations) {

    iteration++;

    // Decide, execute and observe
}
```

This prevents uncontrolled execution if the agent cannot achieve its goal.

## 7. Real-world applications of Agent Loops
|Application	|Example loop|
|---------------|------------|
|Coding agent	|Read code → Modify → Run tests → Fix errors|
|Banking agent	|Check balance → Retrieve transactions → Analyze spending|
|Research agent	|Search → Read sources → Compare → Prepare report|
|Customer support agent|	Identify issue → Retrieve customer data → Resolve or escalate|
|Career assistant|	Analyze skills → Find gaps → Retrieve resources → Generate roadmap|

## 8. Lesson 7.2 — What you should remember
**Agent Loop = Repeated decision and execution**

1. Understand the goal.
2. Decide the next action.
3. Execute the action.
4. Observe the result.
5. Continue or finish.

**Key distinction**: An agent doesn't necessarily execute a fixed sequence of operations. Its next action can change depending on the results it receives.
