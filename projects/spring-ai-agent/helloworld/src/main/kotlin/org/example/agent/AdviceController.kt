package org.example.agent

import org.springframework.ai.agent.Agent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

private const val DEFAULT_MESSAGE = "Do I need an umbrella in Paris today?"

@RestController
class AdviceController(
    private val weatherAgent: Agent<String, Advice>,
    private val chatClientWeatherAgent: Agent<String, Advice>,
) {

    @GetMapping("/advice")
    fun advice(@RequestParam(value = "message", defaultValue = DEFAULT_MESSAGE) message: String): Advice =
        weatherAgent.result(message).output()

    @GetMapping("/advice/chat-client")
    fun adviceWithChatClient(@RequestParam(value = "message", defaultValue = DEFAULT_MESSAGE) message: String): Advice =
        chatClientWeatherAgent.result(message).output()
}
