# LangChain4j Spring Boot Example in Kotlin

This project is based on
the [spring-boot-example](https://github.com/langchain4j/langchain4j-examples/tree/main/spring-boot-example)
from the LangChain4j examples repository, rewritten in Kotlin. It shows how to use [LangChain4j](https://docs.langchain4j.dev)
in a Spring Boot application:

- calling a chat model directly (low-level API)
- declarative AI services with chat memory and tools (high-level API)
- streaming the response of an AI service as a Kotlin `Flow`

## Requirements

- A JDK to run Gradle. The JDK the project is compiled with is declared as a toolchain in `build.gradle.kts`;
  Gradle downloads it automatically if it is not installed.
- An OpenAI API key in the `OPENAI_API_KEY` environment variable.

## Running the Project

```bash
git clone https://github.com/Kotlin/Kotlin-AI-Examples.git
cd Kotlin-AI-Examples/projects/langchain4j/langchain4j-spring-boot
export OPENAI_API_KEY="your-api-key"
./gradlew bootRun
```

On Windows, use `set OPENAI_API_KEY=your-api-key` and `gradlew.bat bootRun`.

The application starts at `http://localhost:8080`.

## Endpoints

All endpoints handle `GET` requests and return plain text.

| Endpoint              | Query parameters                                                                     | Description                                                                 |
|-----------------------|--------------------------------------------------------------------------------------|-----------------------------------------------------------------------------|
| `/model`              | `message` (default: `Hello`)                                                         | Sends the message straight to the chat model, without memory or tools       |
| `/assistant`          | `message` (default: `What is the time now?`), `conversationId` (default: `default`) | Answers using an AI service with chat memory and a tool that returns the time |
| `/streamingAssistant` | Same as `/assistant`                                                                 | Same as `/assistant`, but the answer is streamed token by token             |

Examples:

```bash
curl "http://localhost:8080/model?message=Hello"

# The assistant calls the currentTime tool to answer
curl "http://localhost:8080/assistant"

# Chat memory is kept per conversationId and shared by /assistant and /streamingAssistant
curl -G "http://localhost:8080/assistant" \
  --data-urlencode "conversationId=alice" \
  --data-urlencode "message=My name is Alice"
curl -G "http://localhost:8080/streamingAssistant" \
  --data-urlencode "conversationId=alice" \
  --data-urlencode "message=What is my name?"

# -N turns off curl's output buffering, so tokens are printed as they arrive
curl -N -G "http://localhost:8080/streamingAssistant" \
  --data-urlencode "message=Tell me a short story about Kotlin"
```

## How It Works

- `ChatModelController` uses `ChatModel`, the low-level LangChain4j API. The `ChatModel` bean is created
  by the LangChain4j OpenAI Spring Boot starter.
- `Assistant` and `StreamingAssistant` are interfaces annotated with `@AiService`, the high-level LangChain4j API.
  The LangChain4j Spring Boot starter implements them and wires in the chat model, the chat memory provider
  and the tools from the application context.
- `StreamingAssistant` returns a Kotlin `Flow<String>`. This return type is supported by the `langchain4j-kotlin` module.
- `AssistantTools` is a Spring bean with a `@Tool` method that the model can call.
- `AssistantConfiguration` creates a separate chat memory for each conversation, selected by the `@MemoryId`
  parameter, and configures how tool errors are reported to the model.

The models are configured in `src/main/resources/application.properties`
(`langchain4j.open-ai.chat-model.*` and `langchain4j.open-ai.streaming-chat-model.*`).

## Tests

```bash
./gradlew test
```

The test checks that the Spring application context starts. It uses a dummy API key and doesn't call OpenAI.

## Links

- [Original Java example](https://github.com/langchain4j/langchain4j-examples/tree/main/spring-boot-example)
- [LangChain4j documentation](https://docs.langchain4j.dev)
- [Spring Boot integration](https://docs.langchain4j.dev/tutorials/spring-boot-integration)
- [Kotlin support](https://docs.langchain4j.dev/tutorials/kotlin)
- [AI Services](https://docs.langchain4j.dev/tutorials/ai-services)
- [Chat memory](https://docs.langchain4j.dev/tutorials/chat-memory)
- [Tools](https://docs.langchain4j.dev/tutorials/tools)
- [Response streaming](https://docs.langchain4j.dev/tutorials/response-streaming)
