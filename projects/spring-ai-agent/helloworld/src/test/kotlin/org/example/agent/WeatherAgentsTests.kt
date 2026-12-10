package org.example.agent

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.ai.agent.test.ScriptedChatModel
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.messages.ToolResponseMessage

class WeatherAgentsTests {

    private val configuration = AgentConfiguration()

    private val chatModel = ScriptedChatModel()
        .replyWithToolCall("currentWeather", """{"city":"Paris"}""")
        .reply("""{"city":"Paris","temperatureCelsius":14,"conditions":"Light rain","chanceOfRainPercent":80}""")

    @Test
    fun weatherAgent() {
        val agent = configuration.weatherAgent(chatModel, WeatherTools())

        assertAdviceForParis(agent.result("Do I need an umbrella in Paris today?").output())
    }

    @Test
    fun chatClientWeatherAgent() {
        val agent = configuration.chatClientWeatherAgent(ChatClient.builder(chatModel), WeatherTools())

        assertAdviceForParis(agent.result("Do I need an umbrella in Paris today?").output())
    }

    private fun assertAdviceForParis(advice: Advice) {
        val forecast = Forecast("Paris", temperatureCelsius = 14, conditions = "Light rain", chanceOfRainPercent = 80)
        assertThat(advice).isEqualTo(Advice(forecast, umbrella = true, clothing = "a light jacket"))
        val toolResponse = chatModel.prompts[1].instructions.filterIsInstance<ToolResponseMessage>().single()
        assertThat(toolResponse.responses.single().responseData()).contains("80% chance of rain")
    }
}
