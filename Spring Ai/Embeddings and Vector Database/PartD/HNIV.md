
# **1. HNSW Parameters**

First, remember that HNSW organizes document embeddings into a multi-layer graph.

Imagine our platform contains 10,000 document embeddings about Java, Spring Boot, React, Python, PostgreSQL, etc.

A student searches:

`I want to learn Spring Boot REST APIs.`

HNSW navigates its graph to find relevant documents.

It has three important parameters.

## **1.1&#x20;**`m`**&#x20;— Number of connections**

Think of every document embedding as a city.

Roads connect one city to other nearby cities.

`m` controls the maximum number of connections that each graph node can have (with some implementation-specific details).

<img src="./PartD_Images/HNIV_Fig1.PNG" alt="HNIV Fig1"/>

For example:

```
WITH (m = 16)
```

This configures the HNSW graph with a maximum of 16 connections per node at the relevant graph level.

What happens if we increase it?

- More connections can improve graph navigation and recall.
- More connections consume additional memory.
- Index construction can become more expensive.

**Remember:&#x20;**`m`**&#x20;= How connected is the graph?**

## **1.2&#x20;**`ef_construction`**&#x20;— Search effort during index creation**

Now imagine we are building our graph.

When inserting a new document embedding, HNSW needs to find suitable neighboring nodes to connect it to.

`ef_construction` controls how many candidate neighbors are considered during this construction process.

For example:

```
WITH (
    m = 16,
    ef_construction = 64
)
```

Think of it this way:

- `ef_construction = 20`: Consider a smaller candidate pool when constructing connections.
- `ef_construction = 100`: Consider a larger candidate pool.

Generally, a larger value can produce a better-connected graph and improve recall, but index creation takes longer.

**Remember:&#x20;**`ef_construction`**&#x20;= How much effort is spent building the graph?**

## **1.3&#x20;**`ef_search`**&#x20;— Search effort during querying**

Now our index is ready.

A student submits a query.

HNSW navigates the graph to find the nearest documents.

`ef_search` controls the size of the dynamic candidate list considered during search.

For example:

```
SET hnsw.ef_search = 40;
```

Compare:

| Value | General effect                                |
| ----- | --------------------------------------------- |
| 20    | Less search effort, potentially faster        |
| 40    | Moderate search effort                        |
| 100   | More search effort, potentially better recall |

Increasing `ef_search` generally improves recall but can increase query latency.

**Remember:&#x20;**`ef_search`**&#x20;= How much effort is spent finding documents?**

### **HNSW — All three parameters together**

**(m) Graph connections**

How many connections can a node have?

**(ef_construction) Index construction**

How many candidates should be considered when building the graph?



**(ef_search) Query execution**

How many candidates should be considered while searching?

# **2. IVFFlat Parameters**

Now let's forget the graph and imagine a different approach.

IVFFlat organizes document embeddings into clusters.

Think about a university library.

Instead of keeping all books together, we organize them into different sections:

- Java books
- Spring Boot books
- React books
- Python books
- Database books

When a student searches for Spring Boot, we first identify the relevant sections and then search inside them.

That's the basic idea behind IVFFlat.


It has two important parameters.

## **2.1&#x20;**`lists`**&#x20;— Number of clusters**

`lists` determines how many clusters the vector collection is divided into when building the index.

For example:

```
WITH (lists = 100)
```

This means the index is configured with 100 clusters.

Imagine we have 10,000 document embeddings and configure:

```
WITH (lists = 10)
```

For a simplified example, imagine each cluster contains approximately 1,000 vectors.

<img src="./PartD_Images/HNIV_Fig2.PNG" alt="HNIV Fig2"/>

**Remember:&#x20;**`lists`**&#x20;= How many clusters should be created?**

Actual cluster sizes are not necessarily equal.

## **2.2&#x20;**`probes`**&#x20;— Number of clusters searched**

Now our clusters have been created.

A student searches:

`Spring Boot REST API development`

IVFFlat identifies the nearest cluster centroids and searches the selected clusters.

`probes` controls how many clusters are searched during a query.

For example:

```
SET ivfflat.probes = 1;
```

This searches one selected cluster.

Compare:

| Probes | Meaning            |
| ------ | ------------------ |
| 1      | Search 1 cluster   |
| 5      | Search 5 clusters  |
| 10     | Search 10 clusters |

Generally:

- Lower probes = less searching, potentially faster.
- Higher probes = more searching, potentially better recall.
- Searching more clusters can increase query latency.

**Remember:&#x20;**`probes`**&#x20;= How many clusters should be searched?**

### **IVFFlat — Both parameters together**

**(lists) Index construction**

How many clusters should be created?


**(probes) Query execution**

How many clusters should be searched?

# **3. Compare all five parameters**

This is the most important revision table. Save this understanding!

| Algorithm | Parameter         | Purpose                                       |
| --------- | ----------------- | --------------------------------------------- |
| HNSW      | `m`               | Number of graph connections                   |
| HNSW      | `ef_construction` | Candidate search effort during index building |
| HNSW      | `ef_search`       | Candidate search effort during querying       |
| IVFFlat   | `lists`           | Number of clusters                            |
| IVFFlat   | `probes`          | Number of clusters searched                   |
