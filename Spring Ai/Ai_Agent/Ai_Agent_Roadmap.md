# 1. Phase 7 learning roadmap

|Lesson	|Topic	|
|-------|-------|
|7.1	|[**Introduction to AI Agents**](Ai_Agent1.md)|
|7.2	|[**Understanding the Agent Loop**](Ai_Agent2.md)|
|7.3	|[**Planning in AI Agents**](Ai_Agent3.md)|
|7.4	|Tool Selection and Decision Making|
|7.5	|Multi-Step Task Execution|
|7.6	|State Management in Agents|	
|7.7	|Memory in AI Agents|	
|7.8	|Agent Orchestration|	
|7.9	|Human-in-the-Loop	|
|7.10	|Error Recovery in Agents|	
|7.11	|AI Agent Mini Project	|


## 2. First, understand the evolution of AI applications
Before studying agents, you need to understand how AI applications have evolved.

#### Level 1: Traditional chatbot

**How it works**

User asks a question → LLM generates an answer.

Example:

User: "What is Spring Boot?"

AI: "Spring Boot is a Java framework..."

**Limitation**: It primarily responds using the information available to the model and conversation context. It doesn't automatically access your application's database or perform real-world operations.

#### Level 2: RAG application
**How it works**

User asks → Retrieve relevant documents → Send documents and question to LLM → Generate answer.

Example:

User: "Explain our company's leave policy."

AI retrieves the relevant company policy document and answers using its contents.

**Limitation**: RAG retrieves information, but retrieval alone doesn't make the application an autonomous decision-making system.

#### Level 3: Tool-using AI
**How it works**

User asks → LLM selects a tool → Application executes it → Result returns to LLM.

Example:

User: "What is my bank balance?"

AI selects `getBalance()` and receives the account balance.

**Limitation**: Tool calling provides the ability to execute functions, but a single tool interaction does not necessarily involve planning or autonomous multi-step execution.

#### Level 4: AI Agent
**How it works**

User provides a goal → Agent plans → Selects tools → Executes steps → Observes results → Decides what to do next.

Example:

User: "Analyze my s this month and tell me where I can save money."

An agent might:
1. Retrieve the user's transactions.
2. Categorize expenses.
3. Calculate total s.
4. Identify unusually high expenses.
5. Compare s categories.
6. Generate personalized saving recommendations.

Notice something important: the agent doesn't necessarily know every step beforehand. It can decide what to do next based on previous results.


**The evolution at a glance**

|Application	|Main capability|
|---------------|---------------|
|Chatbot|	Answer questions|
|RAG	|Retrieve relevant knowledge|
|Tool-using AI|Execute application functions|
|AI Agent	|Work toward a goal through adaptive, multi-step execution|

**Important**: These are conceptual levels, not mutually exclusive technologies. An agent can use RAG and tool calling together.
