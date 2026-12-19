package nevg.carpmap2.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LlmsControllerTest {

    @Test
    void llms_ShouldServeBulgarianTextWithExplicitUtf8Charset() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new LlmsController()).build();
        byte[] expected = new ClassPathResource("static/llms.txt").getContentAsByteArray();

        var result = mockMvc.perform(get("/llms.txt"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().bytes(expected))
                .andReturn();

        assertTrue(result.getResponse().getContentAsString(StandardCharsets.UTF_8)
                .contains("CarpMap е български сайт"));
    }
}
