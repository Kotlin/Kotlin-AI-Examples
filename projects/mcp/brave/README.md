# Brave Search MCP Client

This project shows how to use the [MCP Kotlin SDK](https://github.com/modelcontextprotocol/kotlin-sdk) as a client of
the official [Brave Search MCP server](https://github.com/brave/brave-search-mcp-server) together with
[Ktor](https://ktor.io). The application starts the server with `npx`, connects to it over standard I/O and exposes a
`/chat` endpoint that runs a Brave web search for the text it receives.

## Requirements

- A JDK to run Gradle. The JDK the project is compiled with is declared as a toolchain in `build.gradle.kts`;
  Gradle downloads it automatically if it is not installed.
- [Node.js](https://nodejs.org), which provides `npx`.
- A Brave Search API key in the `BRAVE_API_KEY` environment variable. You can get one
  at [brave.com/search/api](https://brave.com/search/api/).

## Running the Project

```bash
git clone https://github.com/Kotlin/Kotlin-AI-Examples.git
cd Kotlin-AI-Examples/projects/mcp/brave
export BRAVE_API_KEY="your-api-key"
./gradlew run
```

On Windows, use `set BRAVE_API_KEY=your-api-key` and `gradlew.bat run`.

The application starts at `http://localhost:8080`.

## Usage

Send a search query in the body of a `POST` request to `/chat`:

```bash
curl -X POST -d "Model Context Protocol Kotlin SDK" http://localhost:8080/chat
```

The response is plain text with the results of the `brave_web_search` tool: one JSON object per line with the URL,
title and description of a result. If the tool fails, for example because the API key is invalid, the response
contains the error message and has the status `502 Bad Gateway`. A request with an empty body gets `400 Bad Request`.

## How it works

1. The application starts the Brave Search MCP server as a child process and passes the API key to it in the
   `BRAVE_API_KEY` environment variable:
   ```kotlin
   ProcessBuilder("npx", "-y", "@brave/brave-search-mcp-server", "--transport", "stdio")
   ```
   The error output of the server goes to the console of the application.
2. A `StdioClientTransport` is created from the standard input and output of the process, and the MCP client connects
   through it. The handshake with the server happens in `connect`:
   ```kotlin
   val client = Client(clientInfo = Implementation(name = "brave-client", version = "1.0.0"))
   client.connect(transport)
   ```
   After connecting, the application checks that the server provides the `brave_web_search` tool.
3. For each request to `/chat`, the application calls `brave_web_search` with the request body as the `query`
   argument and returns the text content of the result.

When the application stops, it stops the server process.

## Dependencies

- [MCP Kotlin SDK](https://github.com/modelcontextprotocol/kotlin-sdk) (client module) for the MCP client.
- [Ktor](https://ktor.io/) for the HTTP server.
- [kotlinx-io](https://github.com/Kotlin/kotlinx-io) to wrap the streams of the process.
- [SLF4J Simple](https://www.slf4j.org) for logging.
