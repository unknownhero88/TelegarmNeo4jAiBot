
# TelegarmNeo4jAiBot 🚀

An enterprise-grade, graph-backed Telegram AI Assistant powered by **Spring Boot**, **Spring AI**, **Groq Cloud (Llama 3.1)**, and **Neo4j Graph Database**. 

This application maintains conversational state using a high-performance **sequential linked-list graph model** inside Neo4j, enforces production rate-limiting via **Bucket4j**, and seamlessly bypasses Telegram's message size boundaries by auto-generating and streaming text file documents for heavy payloads.

---

## 🏗️ Architecture & Graph Data Model

Unlike traditional flat relational message logs, this application structures your chat history as a linear timeline chain directly inside a graph space. This optimizes conversational memory retrieval for LLM context windows:


```


(u:User {telegramId}) —[:FIRST_MESSAGE]→ (m1:ChatMessage {role: 'user'})
                                                │
                                             [:NEXT]
                                                ▼
(u:User {telegramId}) ◄—————[:SENT]──────── (m2:ChatMessage {role: 'assistant'})
                                                │
                                             [:NEXT]
                                                ▼
                                            (m3:ChatMessage)

```

* **`User` Node**: Identified uniquely by their native Telegram `telegramId`.
* **`ChatMessage` Node**: Tracks roles (`user` or `assistant`), contents, and precise local creation timestamps.
* **`[:NEXT]` Relationship**: Connects consecutive prompt-response pairs to preserve historical timeline continuity.

---

## ✨ Features

* **⚡ Blazing-Fast Conversational Inference**: Integrated with **Groq Cloud API** running `llama-3.1-8b-instant` for sub-300ms reply delivery.
* **📊 Graph-Native Context Tracing**: Automatically fetches your previous conversation blocks up to your configured boundary limits to provide contextual memory to the LLM.
* **🛡️ Token-Bucket Rate Limiting**: Powered by **Bucket4j** to restrict spam and safeguard your API token limits per user account context.
* **📂 Smart Dynamic Payloads**: Automatically intercepts heavy context traces or outputs exceeding Telegram's strict **4,096-character threshold**, instantly packaging the results into a file stream document in memory without creating local disk clutter.
* **🎛️ Contextual Commands Matrix**:
* `/start`: Registers/fetches the user node safely.
* `/help`: Displays the comprehensive suite of commands.
* `/clear`: Detaches and purges conversational message subgraphs safely.
* `/history`: Traverses the sequential network to render past thread layers.
* Custom Flows (`/summarize`, `/explain`, `/code`, `/roadmap`, `/quiz`, `/resume`): Directs system prompts using targeted domain directives based on previous contexts.



---

## 🛠️ Tech Stack

* **Framework**: Spring Boot 3.3.4 (Java 17 )
* **AI Integration**: Spring AI 1.1.8 (`spring-ai-starter-model-openai` over custom proxy configurations)
* **Database Service**: Neo4j Object-Graph Mapping (OGM) via Spring Data Neo4j
* **Bot Engine API**: Telegram Bots Spring Boot Starter 6.9.7.1
* **Rate Limiting Engine**: Bucket4j Core 8.10.1

---

## 🚀 Local Quickstart Guide

### 1. Prerequisites

Ensure you have the following installed on your local system:

* **Java JDK 17** or higher
* **Maven 3.6+**
* **Neo4j Desktop** or a live database cluster

### 2. Fork & Clone the Repository

```bash
git clone https://github.com/unknownhero88/TelegarmNeo4jAiBot.git
cd TelegarmNeo4jAiBot

```

### 3. Get Your API Keys

1. **Telegram Token**: Create a bot using [@BotFather](https://t.me/BotFather) and copy the HTTP API token string.
2. **Groq Key**: Go to the [Groq Cloud Console](https://console.groq.com/) and generate an API key (`gsk_...`).

### 4. Local Database Setup

Ensure your local Neo4j instance is running. The default local configurations are loaded inside `src/main/resources/application.yml`:

* URL: `neo4j://127.0.0.1:7687`
* Default User credentials fallback: `neo4j` / `password`

### 5. Run the Application

You can run it directly from your terminal or hit the green **Play** button inside IntelliJ IDEA:

```bash
mvn clean compile spring-boot:run

```

---

## ☁️ Production Hardening & Cloud Deployment (Railway)

This application is built fully production-hardened using environment variable fallbacks, making it ready for an immediate click-to-deploy launch on **Railway**, **Render**, or **AWS EC2**.

### 1. Provision Your Production Graph Database

1. Set up a free managed graph instance on **[Neo4j Aura Cloud](https://www.google.com/search?q=https://neo4j.com/cloud/aura/)**.
2. Download your credentials text file containing your custom `neo4j+s://...` instance address URL, your custom alphanumeric username string, and password token.

### 2. Configure Environment Variables

When setting up your web service container inside your **Railway Console**, click on the **Variables** tab panel and declare these 6 essential production environment variable keys:

| Environment Variable Key | Description | Example Value |
| --- | --- | --- |
| `NEO4J_URI` | Your live Neo4j Aura cloud database endpoint connection address | `neo4j+s://xxxxxx.aura.neo4j.io:7687` |
| `NEO4J_USERNAME` | Alphanumeric security username identifier from your Aura file | `4f7b65c9` |
| `NEO4J_PASSWORD` | Secure string password token from your downloaded Aura file | `U3oHXPXm56um-SJHKIkb...` |
| `GROQ_API_KEY` | Your live Groq Cloud API access key | `gsk_YOUR_ACTUAL_GROQ_KEY` |
| `TELEGRAM_BOT_TOKEN` | Your HTTP API token string fetched from BotFather | `123456789:ABCdefGhIJKlmNo...` |
| `TELEGRAM_BOT_USERNAME` | The exact username handle of your Telegram Bot | `my_neo4j_ai_assistant_bot` |

### 3. Build & Package

Railway reads your root `pom.xml` configuration structures and builds everything automatically. If building locally for standard distribution platforms, pack the final executable enterprise artifact by running:

```bash
mvn clean package -DskipTests

```

The deployable executable binary will be generated under `target/telegram-ai-assistant-1.0.0.jar`.

---

## 🤝 Contributing

Contributions, issue reports, and structural feedback loops are always welcome! Feel free to open a pull request or submit issue tickers anytime.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is open-source and available under the [MIT License](https://www.google.com/search?q=LICENSE).


