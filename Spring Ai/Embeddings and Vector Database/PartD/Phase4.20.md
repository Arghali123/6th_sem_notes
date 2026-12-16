# **4.20 — Vector Indexing**

Welcome to another important topic! 🚀

So far, we've learned how to:

- Generate embeddings using Gemini.
- Store embeddings in PostgreSQL + pgvector.
- Retrieve similar documents.
- Apply metadata filtering.
- Improve document retrieval using chunking.

But imagine our Career Management Platform grows.

Initially, we have 1,000 documents. Later, we have 100,000 documents. Eventually, we might have millions of document chunks.

Will searching through all those embeddings remain efficient?

This is where **Vector Indexing** becomes important.

## **4.20 Learning roadmap**

We'll study each subtopic separately and complete a checkpoint before moving forward.

1. **4.20.1 — Why do vector databases need indexes?**

   Starting now
2. 4.20.2 — Exact Search vs Approximate Nearest-Neighbor Search
3. 4.20.3 — Introduction to HNSW
4. 4.20.4 — Introduction to IVFFlat
5. 4.20.5 — Performance vs Search Accuracy
6. 4.20.6 — When does indexing become important?

# **4.20.1 — Why Do Vector Databases Need Indexes?**

## **1. First, what is an index?**

Before understanding vector indexes, let's revise a concept from traditional databases.

Imagine we have a PostgreSQL table containing 100,000 student records.

```
SELECT *
FROM students
WHERE student_id = 5000;
```

Without an index, PostgreSQL may need to examine many rows to find the requested student.

This is called a **Sequential Scan**.

We can create an index:

```
CREATE INDEX idx_student_id
ON students(student_id);
```

Now PostgreSQL can use the index to locate matching records more efficiently.

An index is an additional data structure that helps a database locate information without scanning every row.

## **2. Why do vector databases need indexes?**

Let's apply the same idea to vector databases.

Suppose our PostgreSQL + pgvector database contains 100,000 document embeddings.

A student searches:

```
I want to learn Spring Boot REST APIs.
```

Spring AI converts this query into an embedding vector using Gemini.

The database then needs to compare the query embedding with stored document embeddings.

For example:

**Without a vector index**

<img src="./PartD_Images/Phase4.20_Fig1.PNG" alt="Phase4.20 Fig1"/>

**With a vector index**

<img src="./PartD_Images/Phase4.20_Fig2.PNG" alt="Phase4.20 Fig2"/>

The important point is that vector indexes help reduce the amount of searching required.

Unlike traditional B-tree indexes, vector indexes are designed to help locate vectors that are close to a query vector in vector space.

## **3. What happens without an index?**

Let's understand the underlying SQL.

Remember this query from our previous lessons?

```
SELECT *
FROM vector_store
ORDER BY embedding <=> :query_embedding
LIMIT 3;
```

Here:

- `embedding` contains stored vectors.
- `<=>` calculates cosine distance.
- `ORDER BY` sorts by distance.
- `LIMIT 3` returns the three nearest results.

Without a suitable vector index, PostgreSQL generally performs an exact search by examining the eligible vectors and determining their distances.

If we have 100,000 vectors, this can involve a large number of distance calculations.

As the collection grows, the search can become expensive.

## **4. What happens with an index?**

We can create a vector index using pgvector.

For example:

```
CREATE INDEX idx_vector_embedding
ON vector_store
USING hnsw (embedding vector_cosine_ops);
```

Don't worry about understanding every part of this SQL yet. We'll study HNSW separately in 4.20.3.

For now, understand:

| SQL component          | Meaning                          |
| ---------------------- | -------------------------------- |
| `CREATE INDEX`         | Creates an index                 |
| `idx_vector_embedding` | Index name                       |
| `USING hnsw`           | Uses the HNSW indexing algorithm |
| `embedding`            | Vector column                    |
| `vector_cosine_ops`    | Uses cosine distance operations  |

Now PostgreSQL can use the HNSW index to find approximate nearest neighbors instead of examining every vector.

**Important:** An index does not guarantee faster execution for every query. For small datasets or selective metadata filters, PostgreSQL may choose a sequential scan instead.

## **5. How does this relate to our Spring AI project?**

Remember our existing configuration:

```
spring.ai.vectorstore.pgvector.initialize-schema=true
```

This initializes the pgvector table schema.

However, creating a vector table and creating a vector index are two different things.

For example:

```
-- Create a vector index
CREATE INDEX idx_vector_embedding
ON vector_store
USING hnsw (embedding vector_cosine_ops);
```

We can use Spring AI's `VectorStore` abstraction exactly as before:

```
SearchRequest request = SearchRequest.builder()
        .query("Spring Boot REST API")
        .topK(3)
        .build();

List<Document> results =
        vectorStore.similaritySearch(request);
```

Spring AI handles the vector search request, while PostgreSQL and pgvector handle the underlying database search and index usage.

We don't need to change our Java search code just because we introduce a database index.

## **4.20.1 — Summary**

Remember these five points:

1. An index is a data structure that helps locate information efficiently.
2. Vector databases use specialized indexes for nearest-neighbor searches.
3. Without a vector index, exact search may examine every eligible vector.
4. With an approximate-nearest-neighbor index, the database can search fewer candidates.
5. PostgreSQL + pgvector supports vector indexing through algorithms such as HNSW and IVFFlat.

# **4.20.2 — Exact Search vs Approximate Nearest-Neighbor Search**

This is a very important concept because it explains the fundamental trade-off behind modern vector databases.

Let's start with a simple question:

Suppose our PostgreSQL + pgvector database contains 100,000 document embeddings.

A student asks:

"How do I build a REST API using Spring Boot?"

We generate the query embedding and want to retrieve the three most relevant documents.

There are two approaches:

1. Exact Nearest-Neighbor Search (Exact Search).
2. Approximate Nearest-Neighbor Search (ANN).

Let's understand them separately.

## **4.20.2.1 — What is Exact Search?**

**Exact Search** means calculating the distance between the query vector and every eligible stored vector to find the actual nearest neighbors.

In simple words:

The database checks every eligible vector and determines which vectors are closest to the query vector.

### **Example**

Suppose our vector database contains only five documents.

| Document   | Distance from query |
| ---------- | ------------------- |
| Document A | 0.80                |
| Document B | 0.15                |
| Document C | 0.45                |
| Document D | 0.10                |
| Document E | 0.30                |

Remember: With cosine distance, a smaller distance means greater similarity.

The database calculates the distance for all five documents.

Then it sorts the results:

| Rank | Document   | Distance |
| ---- | ---------- | -------- |
| 1    | Document D | 0.10     |
| 2    | Document B | 0.15     |
| 3    | Document E | 0.30     |
| 4    | Document C | 0.45     |
| 5    | Document A | 0.80     |



<img src="./PartD_Images/Phase4.20_Fig3.PNG" alt="Phase4.20 Fig3"/>

**Advantage**

It finds the actual nearest neighbors among the eligible vectors.


**Disadvantage**

Searching large collections can become computationally expensive.



## **4.20.2.2 — What is Approximate Nearest-Neighbor Search (ANN)?**

**Approximate Nearest-Neighbor Search (ANN)** is a searching technique that tries to find vectors that are very close to the query vector without necessarily checking every stored vector.

In simple words:

Instead of examining every document, the database uses a vector index to search promising candidates.

It aims to provide good results much faster, especially when the database contains millions of vectors.

### **Example**

Suppose our database contains 100,000 document embeddings.

With ANN, the database doesn't necessarily compare the query against all 100,000 embeddings.

Instead, it uses an index to identify promising candidates.

For example:

<img src="./PartD_Images/Phase4.20_Fig4.PNG" alt="Phase4.20 Fig4"/>

Notice that ANN may not always find the exact same nearest neighbors that exact search would find.

That is the trade-off.

### **Why is ANN useful?**

Imagine our Career Management Platform grows to 1 million document chunks.

If every student search requires examining all eligible vectors, search can become expensive.

ANN helps us:

- Reduce search time.
- Reduce the number of distance comparisons.
- Handle large vector collections more efficiently.
- Build scalable semantic search applications.

## **4.20.2.3 — Exact Search vs ANN: The Main Difference**

Let's compare them directly.

| Feature            | Exact Search                      | Approximate Search              |
| ------------------ | --------------------------------- | ------------------------------- |
| Vector examination | All eligible vectors              | Selected candidates             |
| Accuracy           | Exact nearest neighbors           | May miss some nearest neighbors |
| Search speed       | Can be slower at scale            | Usually faster at scale         |
| Index requirement  | Not required                      | Usually uses an ANN index       |
| Best suited for    | Smaller datasets or exact results | Large-scale retrieval           |

### **A practical comparison**

Suppose the actual nearest neighbors are:

<img src="./PartD_Images/Phase4.20_Fig5.PNG" alt="Phase4.20 Fig5"/>

Both approaches return relevant documents, but exact search guarantees the true top three for the searched set, while ANN trades some recall for speed.

## **4.20.2.4 — How Does pgvector Support Both Approaches?**

Since we're using PostgreSQL + pgvector, this is particularly important.

pgvector supports:

1. Exact nearest-neighbor search.
2. Approximate nearest-neighbor search using indexes such as HNSW and IVFFlat.

Consider our existing SQL:

```
SELECT *
FROM vector_store
ORDER BY embedding <=> :query_embedding
LIMIT 3;
```

**Without a vector index:**

PostgreSQL can perform exact nearest-neighbor search.

**With an appropriate HNSW or IVFFlat index:**

PostgreSQL can use approximate nearest-neighbor search when the query and planner conditions permit index usage.

This means we can continue using the same general similarity-search API in Spring AI. The underlying database index determines the available search strategy.

A useful detail: ANN indexes can also interact with metadata filters. Filtering may reduce the candidate set, and approximate indexes can sometimes return fewer matching rows than requested. pgvector provides iterative index scans to help with filtered ANN searches.

## **4.20.2.5 — Understanding Recall**

There's one more important term you should know: **Recall**.

Recall measures how many of the actual nearest neighbors were successfully retrieved by approximate search.

For example:

- Exact search finds the true top 5 documents.
- ANN finds 4 of those 5 documents.

Then:

$$
 Recall = \frac{4}{5}\times100 = 80\\% 
$$

<img src="./PartD_Images/Phase4.20_Fig6.PNG" alt="Phase4.20 Fig6"/>

Higher recall means ANN is finding more of the true nearest neighbors.

However, recall and speed often involve a trade-off. We want fast searches without losing too many relevant documents.

## **4.20.2.6 — Summary**

Let's revise the important concepts.

| Concept        | Explanation                                               |
| -------------- | --------------------------------------------------------- |
| Exact Search   | Examines all eligible vectors                             |
| ANN            | Searches promising candidates                             |
| Exact accuracy | Finds the actual nearest neighbors                        |
| ANN accuracy   | May miss some actual nearest neighbors                    |
| Recall         | Measures how many actual nearest neighbors were retrieved |
| pgvector       | Supports exact and approximate search                     |

**Remember this simple rule:**

- Exact Search prioritizes finding the correct nearest neighbors.
- ANN prioritizes finding good nearest neighbors efficiently.

Neither is universally better. The right choice depends on dataset size, latency requirements, and acceptable recall.


# **4.20.3 + 4.20.4 — HNSW and IVFFlat**

## **4.20.3 — Introduction to HNSW**

HNSW = Graph-based index

**HNSW** stands for **Hierarchical Navigable Small World**.

It is an approximate nearest-neighbor (ANN) algorithm that organizes vectors into a multi-layer graph.

Think of it like a road network:

- Higher layers contain fewer connections and help the search move quickly across the graph.
- Lower layers contain more detailed connections and help find nearby vectors.
- The search starts at an upper layer, moves toward promising areas, then searches more closely in lower layers.

<img src="./PartD_Images/Phase4.20_Fig7.PNG" alt="Phase4.20 Fig7"/>

**Example:** Your platform has one million document embeddings. A student searches for:

`Spring Boot REST API development`

Instead of comparing the query with every document, HNSW navigates its graph to find promising nearby vectors.

### **Important HNSW parameters in pgvector**

| Parameter         | Meaning                                        |
| ----------------- | ---------------------------------------------- |
| `m`               | Maximum number of connections per node         |
| `ef_construction` | Controls search effort when building the index |
| `ef_search`       | Controls search effort when querying the index |

Generally:

- Higher `ef_construction` can improve index quality but increases build time.
- Higher `ef_search` can improve recall but increases query time.
- Higher `m` can improve connectivity but uses more memory.

### **Creating an HNSW index in PostgreSQL**

For cosine distance:

```
CREATE INDEX idx_hnsw_embedding
ON vector_store
USING hnsw (embedding vector_cosine_ops)
WITH (
    m = 16,
    ef_construction = 64
);
```

You can increase search effort for a query:

```
SET hnsw.ef_search = 100;
```

**Remember:** HNSW is often a strong choice when you want fast ANN search with good recall, but it can require more memory and take longer to build than IVFFlat.

[For more Details Click me](HNIV.md)

## **4.20.4 — Introduction to IVFFlat**

IVFFlat = Cluster-based index

**IVFFlat** stands for **Inverted File with Flat Compression**.

It organizes vectors into clusters (also called lists), generally using a clustering technique such as K-means.

Think of a university library:

- Books are grouped into categories.
- When you search, you first identify relevant categories.
- Then you search within selected categories instead of examining every book.

<img src="./PartD_Images/Phase4.20_Fig8.PNG" alt="Phase4.20 Fig8"/> 

**Example:** Your platform has one million embeddings grouped into clusters.

A student searches:

`Spring Boot REST API development`

IVFFlat identifies the closest clusters and searches vectors inside selected clusters.

### **Important IVFFlat parameters**

| Parameter | Meaning                                     |
| --------- | ------------------------------------------- |
| `lists`   | Number of clusters created in the index     |
| `probes`  | Number of clusters examined during a search |

Generally:

- More `lists` means smaller clusters, but finding the right clusters becomes important.
- More `probes` means searching more clusters, which can improve recall but increase query time.

### **Creating an IVFFlat index in PostgreSQL**

```
CREATE INDEX idx_ivfflat_embedding
ON vector_store
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);
```

Increase the number of clusters searched:

```
SET ivfflat.probes = 10;
```

**Important:** IVFFlat needs existing data to train its clusters effectively. It is generally better to create this index after inserting a reasonable amount of representative data.

## **HNSW vs IVFFlat — Important comparison**

| Feature          | HNSW                                 | IVFFlat                                       |
| ---------------- | ------------------------------------ | --------------------------------------------- |
| Structure        | Multi-layer graph                    | Vector clusters                               |
| Search strategy  | Navigate graph                       | Search selected clusters                      |
| Main parameters  | `m`, `ef_construction`, `ef_search`  | `lists`, `probes`                             |
| Memory           | Generally higher                     | Generally lower                               |
| Index building   | Can take longer                      | Often faster                                  |
| Tuning           | Search effort and graph connectivity | Cluster count and number of clusters searched |
| Data requirement | Can build without pre-existing rows  | Needs data to form useful clusters            |

**Which should you choose?**

For your AI Skill and Career Management Platform:

- **HNSW:** A strong starting candidate when fast search and good recall are priorities.
- **IVFFlat:** Worth considering when memory usage and index-building cost matter.

Neither is universally better. Benchmark both using your actual document collection, metadata filters, query patterns, and recall requirements.

## **How Spring AI fits into this**

Remember this from our earlier lessons:

```
List<Document> results =
    vectorStore.similaritySearch(
        SearchRequest.builder()
            .query("Spring Boot REST API development")
            .topK(5)
            .build()
    );
```

You don't need to change this Spring AI code just because you switch between HNSW and IVFFlat.

The index is created and configured at the PostgreSQL/pgvector level. Spring AI continues to use the `VectorStore` abstraction.

One important detail: creating an index does not guarantee PostgreSQL will use it for every query. The query planner considers the query, filters, index, and available data.

[Clike me to get more details of Both Algorithms](./HNIV.md)

//

# **4.20.5 — Performance vs Search Accuracy**

The central idea is a trade-off:

- **Search performance:** How quickly the database returns results.
- **Search accuracy:** How closely ANN results match the true nearest neighbors from exact search.

For ANN, we commonly measure accuracy using **Recall**:

$$
Recall@K = \frac{\text{Relevant true neighbors retrieved}}{K} 
$$

Example: Exact search returns 10 nearest documents. ANN finds 9 of them.


$$
 Recall@10 = \frac{9}{10}\times100=90 % 
$$

## **How do we balance performance and accuracy?**

The key is tuning ANN search parameters.

| Algorithm | Increase this parameter | Typical effect                                          |
| --------- | ----------------------- | ------------------------------------------------------- |
| HNSW      | `ef_search`             | Better recall, usually slower search                    |
| HNSW      | `m`                     | More graph connections, more memory                     |
| HNSW      | `ef_construction`       | Potentially better index quality, slower index building |
| IVFFlat   | `probes`                | Better recall, usually slower search                    |
| IVFFlat   | `lists`                 | More clusters; changes cluster size and search behavior |

**Simple example:**

Suppose your student searches for Spring Boot REST API resources.

- Fast search with lower recall might return 8 of the true top 10 documents.
- More search effort might return 9 or 10 of the true top 10, but take longer.

The goal isn't always 100% recall. It's finding a good balance between response time and useful results.

**Practical tuning approach:**

1. Start with reasonable index settings.
2. Test using real platform queries.
3. Compare ANN results against exact-search results.
4. Measure recall and query latency.
5. Adjust parameters until you meet your quality and speed requirements.

# **4.20.6 — When Does Indexing Become Important?**

An index becomes important when searching every vector starts becoming too expensive.

Consider these examples:

| Collection size    | Likely approach                         |
| ------------------ | --------------------------------------- |
| 100 vectors        | Exact search is usually sufficient      |
| 1,000 vectors      | Exact search may still be sufficient    |
| 100,000 vectors    | Benchmark exact search against ANN      |
| 1 million+ vectors | ANN indexing is often worth considering |

These are illustrative sizes, not strict thresholds. Hardware, vector dimensions, filters, query volume, and latency requirements all matter.

### **When should you consider indexing?**

1. **Large datasets:** Millions of embeddings make exact search increasingly expensive.
2. **High traffic:** Many students search simultaneously.
3. **Low response-time requirements:** Your API needs to return results quickly.
4. **Growing collections:** Search cost increases as documents accumulate.

### **When might indexing not be necessary?**

- Your collection is small.
- Exact search already meets your response-time requirements.
- Metadata filters reduce the eligible dataset substantially.
- Index maintenance costs more than the search-time benefit.

### **Applying this to your platform**

Imagine your Career Management Platform grows:

- Initially: 500 career-resource documents — exact search may be enough.
- Later: 100,000 documents — benchmark exact search and ANN.
- Eventually: 1 million documents and many concurrent students — consider HNSW or IVFFlat and tune for your workload.

**Important:** Indexes have costs too: storage, memory, index-building time, and maintenance when data changes. An ANN index is not automatically beneficial just because it exists.


