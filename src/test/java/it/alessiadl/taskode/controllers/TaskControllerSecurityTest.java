package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.services.HistoryService;
import it.alessiadl.taskode.services.TaskService;
import it.alessiadl.taskode.support.authorization.TeamSecurity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(controllers = TaskController.class,
        excludeAutoConfiguration = {
                org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet.OAuth2ResourceServerAutoConfiguration.class,
                org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration.class
        })
@Import({it.alessiadl.taskode.configurations.SecurityConfiguration.class,
        it.alessiadl.taskode.support.authorization.TeamSecurity.class})
@ActiveProfiles("test")
class TaskControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private HistoryService historyService;

    @MockitoBean
    private TeamSecurity teamSecurity;


    @MockitoBean
    private it.alessiadl.taskode.repositories.TeamMemberRepository teamMemberRepository;

    @MockitoBean
    private it.alessiadl.taskode.repositories.TaskRepository taskRepository;

    @MockitoBean
    private it.alessiadl.taskode.repositories.TeamRepository teamRepository;

    @MockitoBean
    private it.alessiadl.taskode.support.authentication.JwtAuthenticationConverter jwtAuthenticationConverter;

    @MockitoBean
    private org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;

    @Test
    void accettaTask_senzaToken_ritorna401() throws Exception {
        mockMvc.perform(post("/teams/1/tasks/1/accept"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accettaTask_devJuniorTaskHard_ritorna403() throws Exception {
        when(teamSecurity.canAcceptTask(anyInt())).thenReturn(false);

        mockMvc.perform(post("/teams/1/tasks/1/accept")
                        .with(jwt()))
                .andExpect(status().isForbidden());
    }

    @Test
    void accettaTask_devSeniorTaskHard_nonBloccatoDallaSicurezza() throws Exception {
        when(teamSecurity.canAcceptTask(anyInt())).thenReturn(true);

        int status = mockMvc.perform(post("/teams/1/tasks/1/accept")
                        .with(jwt()))
                .andReturn().getResponse().getStatus();

        assertNotEquals(401, status);
        assertNotEquals(403, status);
    }
}