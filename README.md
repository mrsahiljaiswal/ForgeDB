# ForgeDB 💽

> A fully custom Relational Database Management System (RDBMS) engineered from scratch in Java.

**ForgeDB** is a lightweight, embedded database built to demonstrate a deep understanding of systems engineering, memory management, and durable storage. It features zero external dependencies—no Spring Boot, no JDBC, no pre-built parsers. Every component, from the lexical tokenizer down to the byte-level disk I/O, is hand-written.

---

## 🏛 Architecture (Version 1.0)

ForgeDB is built on a 5-stage data pipeline, ensuring ACID compliance and optimized $O(\log n)$ disk access.

### 1. Storage Engine (Bare-Metal I/O)
* **4KB Slotted Pages:** Data is explicitly packed into 4096-byte fixed-size arrays using a slotted-page architecture, mimicking physical hard drive sectors.
* **Pointer Management:** Handles variable-length strings by managing raw memory offsets and free-space pointers directly in RAM before flushing to disk.

### 2. The Index (B+Tree)
* **Proactive Node Splitting:** The core routing engine is a custom B+Tree. It proactively splits nodes and pushes keys upwards to maintain perfect balance without recursive overflow bugs.
* **Leaf-Level Data:** Follows strict B+Tree principles—internal nodes hold routing signposts, while the actual serialized row data is isolated at the leaf level.

### 3. Durability (Write-Ahead Log)
* **Crash Recovery:** ForgeDB adheres strictly to the WAL protocol. No modifications are made to the B-Tree until an intent record is sequentially appended to the disk.
* **Torn-Write Protection:** Every log record is sealed with a **CRC32 Checksum**. If the database suffers a catastrophic power failure mid-write, the recovery engine detects the mathematical mismatch on boot and safely discards the corrupted bytes.

### 4. Lexical Analysis & Parsing
* **Custom Compiler:** Replaces fragile Regex with a state-machine Tokenizer and a predictive **Recursive-Descent Parser**.
* **Abstract Syntax Trees (AST):** Translates raw SQL strings into structural Java objects, catching syntax errors instantly before they reach the execution layer.

### 5. Query Execution
* **ACID Router:** The pipeline coordinator. It intercepts the AST, writes to the WAL, and executes the B+Tree manipulations in a strictly ordered transaction boundary.

---

## 🚀 Getting Started

ForgeDB operates as an interactive REPL (Read-Eval-Print Loop).

### Prerequisites
* Java 17 or higher
* Maven

### Run the Engine
1. Clone the repository.
2. Run `Main.java` in your IDE, or compile via Maven.
3. You will be dropped into the interactive SQL terminal:

```bash
==================================
      Starting ForgeDB v1.0      
==================================
System ready. Type your SQL commands (or 'exit' to quit).

sector> INSERT INTO users VALUES (99, 'Zack', 'Engineering');
Successfully inserted 1 row into users

sector> SELECT * FROM users WHERE id = 99;
Found [ID: 99 Data: Zack,Engineering]
```

### 📜 Supported SQL Grammar
ForgeDB v1.0 intentionally supports a tight subset of SQL to focus on storage engine mechanics.

Insertions: ``` INSERT INTO <table> VALUES (<id>, <val1>, <val2>);```

Point Lookups: ```SELECT * FROM <table> WHERE <column> = <value>;```

### 🗺 The V2.0 Roadmap: Path to Production
ForgeDB v1.0 proves the foundational physics of database storage. To evolve this into a production-ready system, the following architectural upgrades are mapped out:

Buffer Pool Manager (Performance): Implement an in-memory cache of 4KB pages with an LRU (Least Recently Used) eviction algorithm to drastically minimize physical disk I/O latency.

Client-Server Architecture (Network): Detach the CLI from the engine by wrapping the database in a multi-threaded TCP Socket Server, allowing external applications to connect over localhost:5432.

Concurrency Control (Thread Safety): Introduce Page-Level Locking using Read/Write latches on the B-Tree nodes to prevent race conditions and memory corruption during concurrent transactions.

System Catalog (Strict Schema): Implement a hidden metadata table to dynamically store table schemas, shifting from untyped byte-arrays to strictly typed columns (INT, VARCHAR, BOOLEAN).

### 💡 Why I Built This
Most engineers use databases as a black box. I built ForgeDB to open that box. This project represents hundreds of hours studying database internals, shifting from a mindset of "how to query data" to "how a machine physically guarantees data survives."