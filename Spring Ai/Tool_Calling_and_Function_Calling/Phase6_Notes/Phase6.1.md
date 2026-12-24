# Lesson 6.1 — Introduction to Tool Calling
## 1. What is Tool Calling?
Imagine you build an AI-powered banking assistant.

A user asks:
> What is my current account balance?

You send this question to Gemini using Spring AI.

Gemini understands the question, but there is a problem.

**How does Gemini know the actual account balance stored in your PostgreSQL database?**

It doesn't!

An LLM cannot automatically access your application's Java methods, databases, or internal business logic.

This is where Tool Calling comes into the picture.

**Tool Calling** is a capability that allows an LLM to request the execution of functions (tools) provided by your application.

Your application executes the requested function and sends its result back to the LLM.

The LLM then uses that result to generate a natural-language response.

## 2. How does Tool Calling work?
Let's understand the complete workflow.
<img src="../Phase6_Images/Phase6_Fig1.PNG" alt="Phase6.1 Fig1"/>


Suppose our banking application provides this Java method:
```
public double getAccountBalance() {

    return 25000.00;
}
```

The user asks:
```
What is my account balance?
```

Here's what happens internally:

![Spring AI tool calling flow](../Phase6_Images/flow.svg)


**Important:** Gemini does not directly execute your Java method. It requests a tool call. Spring AI and your application handle the actual execution.

## 3. Why do we need Tool Calling?
Before Tool Calling, an LLM was primarily used for generating responses based on its existing knowledge and the context provided to it.

But modern AI applications need more than answering questions.

They need to interact with real application functionality.

Consider these examples:
|Application	|Tool	|Purpose|
|---------------|-------|-------|
|Banking	|`getBalance()`|	Retrieve account balance|
|Banking	|`transferMoney()`|	Initiate a money transfer|
|E-commerce|	`getOrderStatus()`|	Check an order|
|Education	|`getStudentMarks()`|	Retrieve student marks|
|Career Platform|	`getStudentSkills()`|	Retrieve student skills|
|Weather|	getWeather()|	Retrieve weather information|

For example, in our AI Skill and Career Management Platform, imagine a student asks:
```
Which backend skills am I missing?
```

The LLM could request an application tool:
```
getStudentSkillGaps(studentId);
```

Your Spring Boot application retrieves the student's actual skill gaps from PostgreSQL.

The LLM then explains those gaps in understandable language.

This is one of the practical ways to build AI-powered applications.

## 4. Traditional LLM vs Tool Calling
Let's compare the two approaches.

**Without Tool Calling**
```
User:
"What is my account balance?"

LLM:
"I don't have access to your
banking information."
```

**With Tool Calling**
```
User:
"What is my account balance?"

LLM:
Requests getAccountBalance()

Spring AI:
Executes Java method

Database:
Returns NPR 25,000

LLM:
"Your account balance is NPR 25,000."
```

The difference is that the second approach connects AI intelligence with actual application functionality.

## 5. Does Tool Calling make an LLM more powerful?
Yes, in terms of what the overall application can accomplish.

However, remember this important distinction:
- **LLM**: Understands the user's request and decides which tool may be useful.
- **Spring AI**: Coordinates tool calling between the model and application.
- **Java application**: Executes the actual business logic.
- **Database**: Stores and retrieves application data.

Also, never assume that an LLM's decision is authorization. Your Java application must independently validate user permissions, especially for sensitive operations such as money transfers.
