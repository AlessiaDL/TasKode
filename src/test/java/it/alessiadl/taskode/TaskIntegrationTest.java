package it.alessiadl.taskode;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.*;
import it.alessiadl.taskode.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private RepoRepository repoRepository;
    @Autowired
    private TaskRepository taskRepository;

    private Task task;
    private TeamMember devSenior;
    private TeamMember devJunior;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername("alessia");
        user.setEmail("alessia@test.it");
        userRepository.save(user);

        Team team = new Team();
        team.setName("Team Alpha");
        teamRepository.save(team);

        devSenior = new TeamMember();
        devSenior.setUser(user);
        devSenior.setTeam(team);
        devSenior.setRole(Role.DEV_SENIOR);
        teamMemberRepository.save(devSenior);

        Repo repo = new Repo();
        repo.setTeam(team);
        repo.setUrl("https://github.com/test/repo");
        repo.setStatus(RepoStatus.ACTIVE);
        repoRepository.save(repo);

        task = new Task();
        task.setRepository(repo);
        task.setName("Fix bug");
        task.setStatus(Status.TO_DO);
        task.setPriority(Priority.HIGH);
        task.setDifficulty(Difficulty.HARD);
        task.setAssigner(devSenior);
        taskRepository.save(task);
    }

    @Test
    void devSenior_accettaTaskHard_ritorna200() throws Exception {
        mockMvc.perform(post("/teams/" + devSenior.getTeam().getId() + "/tasks/" + task.getId() + "/accept")
                        .with(jwt().jwt(j -> j.claims(c -> c.put("preferred_username", "alessia")))))
                .andExpect(status().isOk());
    }

    @Test
    void taskGiaAssegnato_ritornaEccezione() throws Exception {
        // Prima accettazione — deve andare bene
        mockMvc.perform(post("/teams/" + devSenior.getTeam().getId() + "/tasks/" + task.getId() + "/accept")
                        .with(jwt().jwt(j -> j.claims(c -> c.put("preferred_username", "alessia")))))
                .andExpect(status().isOk());

        // Seconda accettazione — deve fallire con 409
        mockMvc.perform(post("/teams/" + devSenior.getTeam().getId() + "/tasks/" + task.getId() + "/accept")
                        .with(jwt().jwt(j -> j.claims(c -> c.put("preferred_username", "alessia")))))
                .andExpect(status().isConflict());
    }
}