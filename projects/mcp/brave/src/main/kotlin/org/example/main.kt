package org.example

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.StdioClientTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered

private const val WEB_SEARCH_TOOL = "brave_web_search"

fun main() {
    embeddedServer(CIO, port = 8080, host = "127.0.0.1", module = Application::module).start(wait = true)
}

suspend fun Application.module() {
    // Get the Brave Search API key from environment variables
    val braveApiKey = System.getenv("BRAVE_API_KEY")?.takeIf { it.isNotBlank() }
        ?: error("The environment variable BRAVE_API_KEY is not set")

    // Starting the Brave Search process via npx
    val process = ProcessBuilder("npx", "-y", "@brave/brave-search-mcp-server", "--transport", "stdio")
        .apply { environment()["BRAVE_API_KEY"] = braveApiKey }
        .redirectError(ProcessBuilder.Redirect.INHERIT)
        .start()
    monitor.subscribe(ApplicationStopped) { process.destroy() }

    // Create transport using the standard streams of a running process
    val transport = StdioClientTransport(
        input = process.inputStream.asSource().buffered(),
        output = process.outputStream.asSink().buffered()
    )

    // Initialize the MCP client with client information
    val client = Client(
        clientInfo = Implementation(name = "brave-client", version = "1.0.0")
    )

    // Connecting to the server (handshake is performed in connecting)
    client.connect(transport)
    log.info("MCP Client connected. Server: ${client.serverVersion}")

    // Request a list of available tools from the server.
    val tools = client.listTools().tools.map { it.name }
    check(WEB_SEARCH_TOOL in tools) { "The server has no $WEB_SEARCH_TOOL tool. Available tools: $tools" }

    // Defining Ktor routing
    routing {
        post("/chat") {
            // Get the question text from the request body
            val question = call.receiveText()
            if (question.isBlank()) {
                call.respondText("The request body must contain a query", status = HttpStatusCode.BadRequest)
                return@post
            }
            log.info("The following question has been received: $question")

            // Call the tool, passing the "query" field with the question text as an argument
            val toolResult = client.callTool(WEB_SEARCH_TOOL, mapOf("query" to question))
            val resultText = toolResult.content.filterIsInstance<TextContent>().joinToString("\n") { it.text }

            // Returning the result to the client
            val status = if (toolResult.isError == true) HttpStatusCode.BadGateway else HttpStatusCode.OK
            call.respondText(resultText, status = status)
        }
    }
}
