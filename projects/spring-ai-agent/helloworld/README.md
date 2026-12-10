# Spring AI Agent Hello World in Kotlin

This project is a first step with [Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent),
an incubating framework for building agents on top of [Spring AI](https://spring.io/projects/spring-ai).
A weather assistant reads a question in plain language and answers with a forecast and advice on what to take.
The project shows how to:

- build an agent as a typed graph with the `modelGraphAgent { }` Kotlin DSL
- give the agent a tool and get its answer as a Kotlin data class
- mix model calls with plain Kotlin code in one graph
- turn an existing `ChatClient` into an agent with `ChatClientAgent`
- test an agent offline with `ScriptedChatModel`

> [!NOTE]
> Spring AI Agent is an incubating project, so its API may still change.

## Requirements

- A JDK to run Gradle. The JDK the project is compiled with is declared as a toolchain in `build.gradle.kts`;
  Gradle downloads it automatically if it is not installed.
- An OpenAI API key in the `OPENAI_API_KEY` environment variable.

## Running the Project

```bash
git clone https://github.com/Kotlin/Kotlin-AI-Examples.git
cd Kotlin-AI-Examples/projects/spring-ai-agent/helloworld
export OPENAI_API_KEY="your-api-key"
./gradlew bootRun
```

On Windows, use `set OPENAI_API_KEY=your-api-key` and `gradlew.bat bootRun`.

The application starts at `http://localhost:8080`.

## Endpoints

Both endpoints handle `GET` requests with a `message` query parameter
(default: `Do I need an umbrella in Paris today?`) and return an `Advice` as JSON.
They differ only in how the agent is built.

| Endpoint              | Agent                                                                                  |
|-----------------------|----------------------------------------------------------------------------------------|
| `/advice`             | `weatherAgent`: a `ModelGraphAgent` built with the `modelGraphAgent { }` DSL           |
| `/advice/chat-client` | `chatClientWeatherAgent`: a `GraphAgent` that runs a `ChatClient` as its forecast step |

Examples:

```bash
curl "http://localhost:8080/advice"

curl -G "http://localhost:8080/advice/chat-client" \
  --data-urlencode "message=I'm flying to Lisbon this afternoon, what should I wear?"
```

A sample response, formatted:

```json
{
  "forecast": {
    "city": "Paris",
    "temperatureCelsius": 14,
    "conditions": "Light rain",
    "chanceOfRainPercent": 80
  },
  "umbrella": true,
  "clothing": "a light jacket"
}
```

The weather comes from `WeatherTools`, a stand-in for a real weather service: it has fixed data for Paris, Lisbon
and Oslo, and returns the same forecast for any other city. So the OpenAI key is the only one you need.

## How It Works

Both agents run the same graph of two steps:

```kotlin
start then forecast then advise then end
```

1. `forecast`: the model reads the message, calls the `currentWeather` tool and answers with a `Forecast`.
2. `advise`: the plain Kotlin function `adviceFor` turns the `Forecast` into an `Advice`. It decides on the umbrella
   and the clothing without calling the model, so the same forecast always gets the same advice.

The graph is typed: each `then` compiles only if the next step accepts the output of the previous one.
The agents, both defined in `AgentConfiguration`, differ in how they run the `forecast` step:

- `weatherAgent` is a `ModelGraphAgent`: an agent that owns a model, instructions and tools, and uses them in its graph.
  Its `forecast` step is the built-in tool call loop, `toolCallLoop<String, Forecast>()`, run as a subgraph.
  The loop calls the model, runs the tools the model asks for until it gives a final answer, and converts that
  answer to a `Forecast`.
- `chatClientWeatherAgent` is a `GraphAgent`: an agent without a model that runs other agents as its steps.
  Its `forecast` step is a subagent made from a `ChatClient` with
  `ChatClientAgent.of(chatClient, Forecast::class.java)`. The `ChatClient` owns the model, the system prompt and the
  tools, and runs its own tool loop. This is how an existing `ChatClient` becomes a step of a graph.

`WeatherTools` is a Spring bean with a Spring AI `@Tool` method. `AdviceController` runs an agent with
`agent.result(message).output()`.

The model is configured in `src/main/resources/application.properties` (`spring.ai.openai.*`).

## Tests

```bash
./gradlew test
```

- `ApplicationTests` checks that the Spring application context starts. It uses a dummy API key and doesn't call
  OpenAI.
- `WeatherAgentsTests` runs both agents on a `ScriptedChatModel` from `spring-ai-agent-test`. Instead of calling
  OpenAI, it plays back a call to the `currentWeather` tool and a final answer, so the test runs offline.
  The test checks the advice and that the result of the tool was sent back to the model.

## Links

- [Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent)
- [Spring AI Agent design](https://github.com/spring-projects-experimental/spring-ai-agent/blob/main/DESIGN.md)
- [Introducing Spring AI Agent](https://spring.io/blog/2026/12/03/spring-ai-agent-announcement)
- [Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/)
- [Tool calling in Spring AI](https://docs.spring.io/spring-ai/reference/api/tools.html)
