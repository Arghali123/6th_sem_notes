# Lesson 7.1 — Introduction to AI Agents

## 3. What exactly is an AI Agent?
**An AI Agent is a system that uses an AI model to work toward a goal by deciding what actions to take, executing those actions, observing the results, and deciding what to do next.**

Let's break that definition into four important concepts.

**1. Goal**

The user provides an objective.

Example:

"Find my recent transactions and identify unnecessary expenses."

**2. Decision making**

The AI determines which actions are needed to achieve the objective.

**3. Action**

The agent invokes tools, APIs, database queries, or other available capabilities.

**4. Observation**

The agent examines the results and decides whether another action is necessary or whether the goal has been achieved.

## 4. Real-world example: Banking AI Agent
Imagine we are developing a Banking AI Assistant using Spring AI.

The user asks:
> "I want to transfer NPR 5,000 to account 987654 and check whether I have enough balance."

Our application has these tools:
```
getBalance()
getAccountDetails()
transferMoney()
```

A possible agent workflow:

![AiAgent1 Fig1](./Ai_Agent_Images/Ai_Agent1_Fig1.svg)

This is an example of agentic behavior: the next action depends on the previous result.

**A critical security lesson**: An LLM must never be trusted to authorize a bank transfer by itself. The backend must independently enforce account ownership, balance checks, transaction limits, and explicit user authorization.

## 5. How do we build an AI Agent using Spring AI?
Here's where your previous learning becomes extremely valuable!

Spring AI provides building blocks that we can combine to develop agentic applications.

|Spring AI concept|	Purpose|
|-----------------|--------|
|`ChatClient`	|Communicate with the LLM|
|`@Tool`	|Expose Java methods as tools|
|`ToolCallback`|	Represent executable tools|
|`ChatMemory`	|Maintain conversation history|
|`VectorStore`|Retrieve relevant knowledge|
|`Application logic`|Control execution and business rules|

One important distinction:

**Spring AI's `ChatClient` with tool calling is not automatically a complete autonomous agent**. We build agent behavior by combining these capabilities with an execution loop, state management, planning, and safety controls.

**A simple Java example**

Imagine our agent has access to a banking tool.
```
@Component
public class BankingTools {

    @Tool(description = "Get the available bank balance")
    public String getBalance() {

        // In a real application, fetch this
        // from the authenticated user's account.

        return "Available balance: NPR 15000";
    }
}
```

We can expose this tool to the model through Spring AI:
```
@Service
public class BankingAgent {

    private final ChatClient chatClient;
    private final BankingTools bankingTools;

    public BankingAgent(
            ChatClient.Builder builder,
            BankingTools bankingTools) {

        this.chatClient = builder.build();
        this.bankingTools = bankingTools;
    }

    public String askAgent(String question) {

        return chatClient.prompt()
                .user(question)
                .tools(bankingTools)
                .call()
                .content();
    }
}
```

The model can decide to invoke `getBalance()` when answering a relevant question.

However, this example is still a basic tool-enabled AI interaction. It does not yet implement our complete agent loop.

We'll build that in Lesson 7.2.

## 6. Where are AI Agents used in the present industry?
Here are some practical applications:


#### Software engineering agents
Analyze code, identify bugs, modify files, and run tests.

#### Customer support agents
Retrieve customer information, investigate problems, and initiate authorized workflows.

#### Financial agents
Analyze transactions, detect unusual patterns, and prepare financial reports.

#### Research agents
Search multiple sources, compare findings, and prepare research summaries.

**Why should a Spring Boot developer learn this?**

Suppose you build your AI Skill and Career Management Platform.

A normal chatbot might answer:

"What should I learn to become a Java backend developer?"

An agent could:
1. Retrieve the student's current skills.
2. Analyze their skill gaps.
3. Search your career knowledge database.
4. Build a learning roadmap.
5. Generate a prioritized study plan.
6. Save the roadmap after user approval.

That's a much more powerful application than a simple question-answering chatbot!

## 7. Lesson 7.1 — Key takeaways
By now, you should understand:
- An AI Agent works toward a goal rather than merely answering a question.
- Agents can select and execute tools.
- Agents can perform multiple dependent steps.
- Agents observe previous results before deciding what to do next.
- RAG and tool calling can be combined inside an agent.
- Business rules and security must remain under backend control.
