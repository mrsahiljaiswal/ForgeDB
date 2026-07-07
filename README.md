# ForgeDB 💽

> A fully custom Relational Database Management System (RDBMS) engineered from scratch in Java.

**ForgeDB** is a lightweight, embedded database built to demonstrate a deep understanding of systems engineering, memory management, and durable storage. It features zero external dependencies—no Spring Boot, no JDBC, no pre-built parsers. Every component, from the lexical tokenizer down to the byte-level disk I/O, is hand-written.

---

## 🏛 Architecture (Version 2.0)

ForgeDB is built on a multi-stage data pipeline, ensuring ACID compliance, schema isolation, and optimized $O(\log n)$ disk access.

### 1. The System Catalog & Database Manager
* **Multi-Table Routing:** Replaces the standard single-tree toy model with a true `DatabaseManager`.
* **Hardcoded Metadata:** Uses a dedicated System Catalog (hardcoded to Page ID 0) to permanently store table schemas and dynamically route `INSERT` and `SELECT` statements to the correct B-Tree file in memory.

### 2. Storage Engine (Bare-Metal I/O)
* **4KB Slotted Pages:** Data is explicitly packed into 4096-byte fixed-size arrays using a slotted-page architecture, mimicking physical hard drive sectors.

### 3. The Index (B+Tree)
* **Proactive Node Splitting:** The core routing engine is a custom B+Tree. It proactively splits nodes and pushes keys upwards to maintain perfect balance without recursive overflow bugs.
* **Leaf-Level Data:** Follows strict B+Tree principles—internal nodes hold routing signposts, while the actual serialized row data is isolated at the leaf level.

### 4. Durability (Write-Ahead Log)
* **Crash Recovery:** ForgeDB adheres strictly to the WAL protocol. No modifications are made to the B-Tree until an intent record is sequentially appended to the disk.
* **Torn-Write Protection:** Every log record is sealed with a **CRC32 Checksum**. If the database suffers a catastrophic power failure mid-write, the recovery engine detects the mathematical mismatch on boot and safely discards the corrupted bytes.

### 5. Lexical Analysis & Parsing
* **Custom Compiler:** Replaces fragile Regex with a state-machine Tokenizer and a predictive **Recursive-Descent Parser**.
* **Abstract Syntax Trees (AST):** Translates raw SQL strings into structural Java objects, catching syntax errors instantly before they reach the execution layer.

---

## 🚀 Getting Started

ForgeDB operates as an interactive REPL (Read-Eval-Print Loop) or a TCP Network Server.

### Run the Engine Locally
1. Clone the repository.
2. Run `Main.java` in your IDE.
3. You will be dropped into the interactive SQL terminal:

```bash
==================================
      Starting ForgeDB v2.0      
==================================
System ready. Type your SQL commands (or 'exit' to quit).

forge> CREATE TABLE users (id INT, role VARCHAR);
Successfully created table: users

forge> INSERT INTO users VALUES (1, 'Admin');
Successfully inserted 1 row into users

forge> SELECT * FROM users WHERE id = 1;
Found [ID: 1 Data: Admin]