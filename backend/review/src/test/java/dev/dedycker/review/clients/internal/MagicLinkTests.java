package dev.dedycker.review.clients.internal;

import dev.dedycker.review.clients.ClientManagement;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MagicLinkTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ClientManagement clients;

    @MockitoBean
    MagicLinkSender sender;

    @Test
    void clientCanLogInWithMagicLinkOnlyOnce() throws Exception {
        String email = "client-" + UUID.randomUUID() + "@example.com";
        clients.create("Test Client", email);

        requestLink(email);

        ArgumentCaptor<String> link = ArgumentCaptor.forClass(String.class);
        verify(sender).send(eq(email), eq("Test Client"), link.capture());
        String token = link.getValue().substring(link.getValue().indexOf("token=") + "token=".length());

        MockHttpSession session = (MockHttpSession) mvc.perform(verifyToken(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_CLIENT"))
                .andReturn().getRequest().getSession();

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_CLIENT"));

        mvc.perform(get("/api/projects").session(session))
                .andExpect(status().isForbidden());

        mvc.perform(verifyToken(token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownEmailGetsSameAnswerButNoMail() throws Exception {
        requestLink("nobody-" + UUID.randomUUID() + "@example.com");
        verify(sender, never()).send(any(), any(), any());
    }

    @Test
    void invalidTokenIsRejected() throws Exception {
        mvc.perform(verifyToken("not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    private void requestLink(String email) throws Exception {
        mvc.perform(post("/api/auth/magic-link")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s" }
                                """.formatted(email)))
                .andExpect(status().isAccepted());
    }

    private RequestBuilder verifyToken(String token) {
        return post("/api/auth/magic-link/verify")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "token": "%s" }
                        """.formatted(token));
    }
}