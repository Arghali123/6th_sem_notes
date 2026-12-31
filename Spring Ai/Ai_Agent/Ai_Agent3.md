# Lesson 7.3 — Planning in AI Agents

## 1. What is planning in an AI Agent?
Imagine you ask an AI Agent:
> "Help me become a Java Backend Developer within six months."

What should the agent do?

Should it immediately search for Java tutorials?

Should it start generating a roadmap?

Should it first understand your current Java knowledge?

Obviously, it needs to think about the task before acting.

This process is **called Planning**.

**Planning is the process through which an AI Agent breaks a user's goal into smaller, manageable tasks and determines an appropriate sequence for completing them.**

For example:

![AiAgent3 Fig1](./Ai_Agent_Images/Ai_Agent3_Fig1.svg)


Notice that the agent doesn't treat the entire request as one operation.

It divides the goal into smaller tasks.

That's planning!

## 2. Why is planning necessary?
Consider two AI applications.

**Application A — Without planning**

User:

"Analyze my bank spending and recommend ways to save money."

The AI immediately attempts to generate recommendations without first gathering sufficient transaction information.

Result: It may produce generic or inaccurate suggestions.

**Application B — With planning**

The agent creates a plan:
1. Retrieve transaction history.
2. Filter transactions for the requested month.
3. Categorize expenses.
4. Calculate total expenditure.
5. Identify the highest spending categories.
6. Generate saving recommendations.

Result: It has a structured approach to achieving the user's goal.

|Without planning	|With planning|
|-------------------|-------------|
|May act immediately|	Determines tasks first|
|Can miss important steps|	Breaks goals into subtasks|
|Difficult to manage complex tasks|	Provides an execution structure|
|More likely to overlook dependencies|Can account for task dependencies|

Planning is especially useful when a task requires multiple tools, data sources, or dependent operations.

## 3. Understand task decomposition
One of the most important concepts in agent planning is Task Decomposition.

Task decomposition means breaking a large task into smaller tasks.

Let's use our Banking AI Assistant.

User:
> "Analyze my monthly spending and tell me whether I can afford to buy a laptop costing NPR 80,000."

The agent could decompose this into:

![AiAgent3 Fig2](./Ai_Agent_Images/Ai_Agent3_Fig2.svg)


Here, Task 2 depends on Task 1, and Task 3 depends on the financial information gathered in the earlier tasks.

This brings us to another important concept.

## 4. Task dependencies and execution order
Not every task can be executed immediately.

Some tasks depend on the results of other tasks.

For example:
```
Retrieve Transactions
        |
        v
Categorize Transactions
        |
        v
Calculate Monthly Spending
        |
        v
Generate Financial Report
```

The agent must respect this dependency order.

However, some tasks can run independently.

For example:
```
          Retrieve Account Details
                 |
          -------------------
          |                 |
          v                 v
     Get Balance      Get Transactions
          |                 |
          -------------------
                  |
                  v
           Generate Report
```

This is useful because independent tasks may be executed in parallel, while dependent tasks must wait for their prerequisites.

**Remember**: Planning determines not `only what to do`, but also `when to do` it.

## 5. Different planning strategies used by AI Agents
There are several ways an agent can plan its work.
#### A. Fixed planning
The agent follows a predefined sequence of tasks.

Example:
```
Step 1 → Retrieve transactions
Step 2 → Categorize transactions
Step 3 → Calculate spending
Step 4 → Generate report
```

The sequence is already determined.

**Where useful?**

- Predictable business workflows.
- Banking reports.
- Document processing pipelines.

#### B. Dynamic planning
The agent creates a plan and can modify it based on observations.

Example:
```
User: Analyze my monthly expenses.

Agent:
1. Retrieve transactions.
2. Categorize expenses.
3. Notice several uncategorized transactions.
4. Decide to investigate those transactions.
5. Update the analysis.
6. Generate the report.
```

The agent adapts its plan when new information becomes available.

**Where useful?**

- Research agents.
- Coding agents.
- Complex customer support agents.

#### C. Replanning
Sometimes an existing plan cannot be completed.

Suppose the agent planned:
```
1. Retrieve transactions.
2. Calculate spending.
3. Generate report.
```

But the transaction API is unavailable.

The agent may need to create a revised plan:
```
1. Retry transaction retrieval.
2. If unavailable, check an approved alternative data source.
3. If no source is available, report the limitation.
```

This is called **Replanning**.

|Strategy	|Main characteristic|
|-----------|-------------------|
|Fixed planning	|Follows a predetermined sequence|
|Dynamic planning|	Adjusts tasks as new information arrives|
|Replanning|	Creates or modifies a plan when the current plan cannot proceed|

## 6. How do we implement planning in Spring AI?
Now let's move toward actual Java development!

We will use Spring AI's `ChatClient` and structured output capabilities.

Our objective:

Ask Gemini to convert a user's goal into a structured execution plan.

#### Step 1 — Create a Plan DTO
Create `AgentPlan.java.`
```
public record AgentPlan(
        String goal,
        List<PlanStep> steps
) {
}
```

Create `PlanStep.java`.
```
public record PlanStep(
        int stepNumber,
        String description,
        String expectedOutcome
) {
}
```

**Why use records?**

We want the LLM to return structured information rather than an unorganized paragraph.

For example:
```
{
  "goal": "Analyze monthly spending",
  "steps": [
    {
      "stepNumber": 1,
      "description": "Retrieve transactions",
      "expectedOutcome": "Transaction history",
    },
    {
      "stepNumber": 2,
      "description": "Categorize expenses",
      "expectedOutcome": "Expense categories"
    }
  ]
}
```

The example illustrates the intended structure; in actual JSON, trailing commas must be omitted.

#### Step 2 — Create the Planning Service
Create `AgentPlanningService.java`.
```
@Service
public class AgentPlanningService {

    private final ChatClient chatClient;

    public AgentPlanningService(
            ChatClient.Builder builder) {

        this.chatClient = builder.build();
    }

    public AgentPlan createPlan(String goal) {

        return chatClient.prompt()

                .system("""
                    You are an AI agent planning assistant.

                    Your job is to break the user's goal
                    into small, logical execution steps.

                    Requirements:
                    1. Identify the main goal.
                    2. Create sequential tasks.
                    3. Each task must have an expected outcome.
                    4. Avoid unnecessary tasks.
                    5. Do not execute the tasks.
                    """)

                .user(goal)

                .call()

                .entity(AgentPlan.class);
    }
}
```

#### Step 3 — Understand the important method
```
.entity(AgentPlan.class);
```

This is particularly important.

It tells Spring AI to convert the model's response into our Java `AgentPlan` object.

Instead of receiving:
```
String response;
```

We receive:
```
AgentPlan plan;
```

Now our application can access individual steps using Java methods.

For example:
```
AgentPlan plan = planningService.createPlan(
        "Analyze my monthly spending"
);

System.out.println(plan.goal());

for (PlanStep step : plan.steps()) {

    System.out.println(step.stepNumber());

    System.out.println(step.description());

    System.out.println(step.expectedOutcome());
}
```

##### Step 4 — What happens internally?

![AiAgent3 Fig3](./Ai_Agent_Images/Ai_Agent3_Fig3.svg)

**Important engineering point**: Structured output gives us a Java object, but it doesn't guarantee that the plan is correct or safe. In production, validate task counts, dependencies, allowed operations, and business constraints before execution.

Also, our current example only generates a plan. It does not execute any tools. We'll connect planning with execution in later lessons.

## 7. What is the relationship between Planning and the Agent Loop?
This is a very important connection!

In Lesson 7.2, we learned about the Agent Loop.

Now we've learned that planning determines the tasks that the agent should perform.

These concepts work together:
```
             USER GOAL
                 |
                 v
              PLANNING
                 |
                 v
          CREATE EXECUTION PLAN
                 |
                 v
             AGENT LOOP
                 |
           Decide next task
                 |
                 v
            Execute task
                 |
                 v
             Observe result
                 |
                 v
          Is plan still valid?
              /       \
            YES        NO
             |          |
         Next task    Replan
             |          |
             -----------
                 |
                 v
           Goal completed?
              /    \
            YES     NO
             |       |
          Finish   Continue
```

One subtle point: planning does not always happen only once. An agent may create an initial plan and replan during execution when circumstances change.

## 8. Lesson 7.3 — Key takeaways
Let's check what you've learned:
- **Planning**: Breaking a user's goal into smaller tasks.
- **Task decomposition**: Dividing complex work into manageable subtasks.
- **Task dependencies**: Determining which tasks must finish before others begin.
- **Fixed planning**: Following a predetermined sequence.
- **Dynamic planning**: Adjusting the plan during execution.
- **Replanning**: Creating a revised plan when the existing plan cannot proceed.
- **Spring AI structured output**: Converting an LLM-generated plan into Java objects using `.entity()`.

