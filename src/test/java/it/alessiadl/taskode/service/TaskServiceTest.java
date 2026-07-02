package it.alessiadl.taskode.service;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.RepoStatus;
import it.alessiadl.taskode.entities.enumerations.Status;
import it.alessiadl.taskode.repositories.RepoRepository;
import it.alessiadl.taskode.repositories.TaskRepository;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.services.TaskService;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static it.alessiadl.taskode.entities.enumerations.Status.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private RepoRepository repoRepository;
    @Mock
    private TeamMemberRepository teamMemberRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private Repo repo;

    @BeforeEach
    void setUp() {
        repo = new Repo();
        repo.setStatus(RepoStatus.ACTIVE);

        task = new Task();
        task.setStatus(REVIEW);
        task.setName("Fix bug");
        task.setRepository(repo);
    }

    // APPROVE REVIEW

    @Test
    void approvaReview_TaskNonTrovato_lanciaTaskNotFoundException() {
        when(taskRepository.findById(67)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.approveReview(67));
    }

    @Test
    void approvaReview_RepoCancellata_lanciaRepoCancelledException() {
        repo.setStatus(RepoStatus.CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(RepoCancelledException.class, () -> taskService.approveReview(1));
        }
    }

    @Test
    void approvaReview_TaskCancellato_lanciaTaskCancelledException() {
        task.setStatus(CANCELLED);
        when(taskRepository.findById(3)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(TaskCancelledException.class, () -> taskService.approveReview(3));
        }
    }

    @Test
    void approvaReview_TaskNonInReview_lanciaTaskNotInReviewException() {
        task.setStatus(TO_DO);
        when(taskRepository.findById(2)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(TaskNotInReviewException.class, () -> taskService.approveReview(2));
        }
    }

    @Test
    void approvaReview_passaACompleted() {
        when(taskRepository.findById(4)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            taskService.approveReview(4);
            assertEquals(Status.COMPLETED, task.getStatus());
            verify(taskRepository, times(1)).save(task);
        }
    }

    // REJECT REVIEW

    @Test
    void rejectReview_TaskNonTrovato_lanciaTaskNotFoundException() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.rejectReview(99));
    }

    @Test
    void rejectReview_RepoCancellata_lanciaRepoCancelledException() {
        repo.setStatus(RepoStatus.CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(RepoCancelledException.class, () -> taskService.rejectReview(1));
        }
    }

    @Test
    void rejectReview_TaskCancellato_lanciaTaskCancelledException() {
        task.setStatus(CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(TaskCancelledException.class, () -> taskService.rejectReview(1));
        }
    }

    @Test
    void rejectReview_TaskNonInReview_lanciaTaskNotInReviewException() {
        task.setStatus(IN_PROGRESS);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(TaskNotInReviewException.class, () -> taskService.rejectReview(1));
        }
    }

    @Test
    void rejectReview_tornaInProgress() {
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            taskService.rejectReview(1);
            assertEquals(IN_PROGRESS, task.getStatus());
            verify(taskRepository, times(1)).save(task);
        }
    }

    // ACCEPT TASK

    @Test
    void acceptTask_TaskNonTrovato_lanciaTaskNotFoundException() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.acceptTask(99));
    }

    @Test
    void acceptTask_RepoCancellata_lanciaRepoCancelledException() {
        repo.setStatus(RepoStatus.CANCELLED);
        task.setStatus(TO_DO);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(RepoCancelledException.class, () -> taskService.acceptTask(1));
        }
    }

    @Test
    void acceptTask_TaskCancellato_lanciaTaskCancelledException() {
        task.setStatus(CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(teamMemberRepository.findByUserKeycloakIdAndTeam(anyString(), any()))
                .thenReturn(Optional.of(new TeamMember()));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("alessia-id");
            assertThrows(TaskCancelledException.class, () -> taskService.acceptTask(1));
        }
    }

    @Test
    void acceptTask_TaskGiaAssegnato_lanciaTaskAlreadyAssignedException() {
        task.setStatus(IN_PROGRESS);
        task.setAssignedTo(new TeamMember());
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(teamMemberRepository.findByUserKeycloakIdAndTeam(anyString(), any()))
                .thenReturn(Optional.of(new TeamMember()));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("alessia-id");
            assertThrows(TaskAlreadyAssignedException.class, () -> taskService.acceptTask(1));
        }
    }

    @Test
    void acceptTask_ok_assegnaTaskEPassaAInProgress() {
        task.setStatus(TO_DO);
        task.setAssignedTo(null);
        TeamMember member = new TeamMember();

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(teamMemberRepository.findByUserKeycloakIdAndTeam(anyString(), any()))
                .thenReturn(Optional.of(member));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("alessia-id");
            taskService.acceptTask(1);
            assertEquals(IN_PROGRESS, task.getStatus());
            assertEquals(member, task.getAssignedTo());
            verify(taskRepository, times(1)).save(task);
        }
    }

    // GO TO REVIEW

    @Test
    void goToReview_TaskNonTrovato_lanciaTaskNotFoundException() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.goToReview(99));
    }

    @Test
    void goToReview_RepoCancellata_lanciaRepoCancelledException() {
        repo.setStatus(RepoStatus.CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(RepoCancelledException.class, () -> taskService.goToReview(1));
        }
    }

    @Test
    void goToReview_TaskNonAssegnato_lanciaTaskNotAssignedException() {
        task.setStatus(IN_PROGRESS);
        task.setAssignedTo(null);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("alessia-id");
            assertThrows(TaskNotAssignedException.class, () -> taskService.goToReview(1));
        }
    }

    @Test
    void goToReview_UtenteNonAutorizzato_lanciaUnauthorizedTaskAccessException() {
        task.setStatus(IN_PROGRESS);
        User user = new User();
        user.setKeycloakId("user-id");
        TeamMember assignedTo = new TeamMember();
        assignedTo.setUser(user);
        task.setAssignedTo(assignedTo);

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("other-id");
            assertThrows(UnauthorizedTaskAccessException.class, () -> taskService.goToReview(1));
        }
    }

    @Test
    void goToReview_ok_taskPassaAReview() {
        task.setStatus(IN_PROGRESS);
        User user = new User();
        user.setKeycloakId("user-id");
        TeamMember assignedTo = new TeamMember();
        assignedTo.setUser(user);
        task.setAssignedTo(assignedTo);

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            su.when(SecurityUtils::getUserKeycloakId).thenReturn("user-id");
            taskService.goToReview(1);
            assertEquals(REVIEW, task.getStatus());
            verify(taskRepository, times(1)).save(task);
        }
    }

    // CANCEL TASK

    @Test
    void cancelTask_TaskNonTrovato_lanciaTaskNotFoundException() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.cancelTask(99));
    }

    @Test
    void cancelTask_RepoCancellata_lanciaRepoCancelledException() {
        repo.setStatus(RepoStatus.CANCELLED);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            assertThrows(RepoCancelledException.class, () -> taskService.cancelTask(1));
        }
    }

    @Test
    void cancelTask_ok_taskPassaACancelled() {
        task.setStatus(IN_PROGRESS);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        try (MockedStatic<SecurityUtils> su = mockStatic(SecurityUtils.class)) {
            su.when(SecurityUtils::getUsername).thenReturn("alessia");
            taskService.cancelTask(1);
            assertEquals(CANCELLED, task.getStatus());
            verify(taskRepository, times(1)).save(task);
        }
    }
}
