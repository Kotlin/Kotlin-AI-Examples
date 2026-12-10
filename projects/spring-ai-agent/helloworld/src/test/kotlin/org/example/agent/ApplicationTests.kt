package org.example.agent

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(properties = ["spring.ai.openai.api-key=test"])
class ApplicationTests {

    @Test
    fun contextLoads() {
    }
}
