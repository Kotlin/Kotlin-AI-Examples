package org.example.agent

import org.springframework.ai.agent.Agent
import org.springframework.ai.agent.chatclient.ChatClientAgent
import org.springframework.ai.agent.graph.builtins.toolCallLoop
import org.springframework.ai.agent.graph.graphAgent
import org.springframework.ai.agent.graph.modelGraphAgent
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.model.ChatModel
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

private const val INSTRUCTIONS =
    "You are a weather assistant. Find the city the user asks about and get its current weather with the tools."

@Configuration
class AgentConfiguration {

    @Bean
    fun weatherAgent(chatModel: ChatModel, weatherTools: WeatherTools): Agent<String, Advice> =
        modelGraphAgent<String, Advice>(chatModel) {
            instructions(INSTRUCTIONS)
            tools(weatherTools)
            val forecast = subgraph("forecast", toolCallLoop<String, Forecast>())
            val advise = node("advise", ::adviceFor)
            start then forecast then advise then end
        }

    @Bean
    fun chatClientWeatherAgent(chatClientBuilder: ChatClient.Builder, weatherTools: WeatherTools): Agent<String, Advice> {
        val chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS).defaultTools(weatherTools).build()
        val forecaster = ChatClientAgent.of(chatClient, Forecast::class.java)
        return graphAgent<String, Advice> {
            val forecast = subAgent("forecast", forecaster)
            val advise = node("advise", ::adviceFor)
            start then forecast then advise then end
        }
    }
}
