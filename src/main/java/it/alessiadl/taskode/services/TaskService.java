package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.enumerations.*;
import it.alessiadl.taskode.repositories.RepoRepository;
import it.alessiadl.taskode.repositories.TaskRepository;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.specifications.TaskSpecifications;
import it.alessiadl.taskode.support.HistoryEvent;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private RepoRepository repoRepository;
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    public Task addTask(Task task, int repoId){

        Repo repository=repoRepository.findById(repoId)
                .orElseThrow(()->new RepoNotFoundException("ERROR_REPOSITORY_NOT_FOUND"));

        if(task.getName().isEmpty()) throw new IllegalArgumentException("ERROR_INVALID_TASK_NAME");

        task.setRepository(repository);
        isRepoActive(task);

        String userId= SecurityUtils.getUserKeycloakId();
        TeamMember assigner=teamMemberRepository.findByUserKeycloakIdAndTeam(userId,repository.getTeam())
                .orElseThrow(()->new MemberNotFoundException("ERROR_MEMBER_NOT_FOUND"));
        task.setAssigner(assigner);
        taskRepository.save(task);
        publishTaskEvent(HistoryAction.TASK_ADDED, task, "taskId=" + task.getId() + " " + task.getName());

        return task;
    }
    @Transactional
    public void acceptTask(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new TaskNotFoundException("ERROR_TASK_NOT_FOUND"));

        publishTaskEvent(HistoryAction.TASK_ACCEPTED, task, "taskId=" + task.getId() + " " + task.getName());

        isRepoActive(task);
        String userId=SecurityUtils.getUserKeycloakId();
        Team team=task.getRepository().getTeam();
        TeamMember assignedTo = teamMemberRepository.findByUserKeycloakIdAndTeam(userId,team)
                .orElseThrow(()->new MemberNotFoundException("ERROR_MEMBER_NOT_FOUND"));

        if(task.getStatus()==Status.CANCELLED) throw new TaskCancelledException("ERROR_CANCELLED_TASK");
        if(task.getStatus()==Status.COMPLETED) throw new TaskCompletedException("ERROR_TASK_ALREADY_COMPLETED");
        if(task.getAssignedTo()!=null) throw new TaskAlreadyAssignedException("ERROR_ALREADY_ASSIGNED");


        task.setAssignedTo(assignedTo);
        task.setStatus(Status.IN_PROGRESS);

        taskRepository.save(task);


    }
    @Transactional
    public void goToReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new TaskNotFoundException("ERROR_TASK_NOT_FOUND"));

        publishTaskEvent(HistoryAction.TASK_REVIEW_SENT, task, "taskId=" + task.getId() + " " + task.getName());

        isRepoActive(task);
        String userId=SecurityUtils.getUserKeycloakId();
        if(task.getStatus()==Status.CANCELLED) throw new TaskCancelledException("ERROR_CANCELLED_TASK");
        if(task.getStatus()==Status.COMPLETED) throw new TaskCompletedException("ERROR_TASK_ALREADY_COMPLETED");
        if(task.getAssignedTo()==null) throw new TaskNotAssignedException("ERROR_NOT_ASSIGNED");
        if(!task.getAssignedTo().getUser().getKeycloakId().equals(userId)) throw new UnauthorizedTaskAccessException("ERROR_NOT_AUTHORIZED");

        task.setStatus(Status.REVIEW);
        taskRepository.save(task);

    }

    @Transactional
    public void approveReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new TaskNotFoundException("ERROR_TASK_NOT_FOUND"));

        publishTaskEvent(HistoryAction.TASK_REVIEW_APPROVED, task, "taskId=" + task.getId() + " " + task.getName());

        isRepoActive(task);
        if (task.getStatus() == Status.CANCELLED) throw new TaskCancelledException("ERROR_CANCELLED_TASK");
        if (task.getStatus() != Status.REVIEW) throw new TaskNotInReviewException("ERROR_TASK_NOT_IN_REVIEW");
        task.setStatus(Status.COMPLETED);
        taskRepository.save(task);

    }
    @Transactional
    public void rejectReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new TaskNotFoundException("ERROR_TASK_NOT_FOUND"));
        publishTaskEvent(HistoryAction.TASK_REVIEW_REJECTED, task, "taskId=" + task.getId() + " " + task.getName());
        isRepoActive(task);
        if (task.getStatus() == Status.CANCELLED) throw new TaskCancelledException("ERROR_CANCELLED_TASK");
        if (task.getStatus() != Status.REVIEW) throw new TaskNotInReviewException("ERROR_TASK_NOT_IN_REVIEW");
        task.setStatus(Status.IN_PROGRESS);
        taskRepository.save(task);

    }

    @Transactional
    public void cancelTask(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new TaskNotFoundException("ERROR_TASK_NOT_FOUND"));
        publishTaskEvent(HistoryAction.TASK_CANCELLED, task, "taskId=" + task.getId() + " " + task.getName());
        if(task.getStatus()==Status.CANCELLED) throw new TaskCancelledException("ERROR_TASK_ALREADY_CANCELLED");
        if(task.getStatus()==Status.COMPLETED) throw new TaskCompletedException("ERROR_TASK_ALREADY_COMPLETED");
        isRepoActive(task);
        task.setStatus(Status.CANCELLED);
        taskRepository.save(task);

    }

    @Transactional(propagation= Propagation.MANDATORY)
    public void isRepoActive(Task task){
        Repo repo=task.getRepository();
        if(repo.getStatus()== RepoStatus.CANCELLED)
            throw new RepoCancelledException("ERROR_REPOSITORY_CANCELLED");

    }



    @Transactional(readOnly = true)
    public List<Task> getActiveTasksByRepo(int repoId) {
        return taskRepository.findByRepositoryIdAndStatusIn(
                repoId,
                List.of(Status.TO_DO, Status.IN_PROGRESS, Status.REVIEW)
        );
    }

    @Transactional(readOnly = true)
    public List<Task> getActiveTasksByTeam(int teamId) {
        return taskRepository.findByRepositoryTeamIdAndStatusIn(
                teamId,
                List.of(Status.TO_DO, Status.IN_PROGRESS, Status.REVIEW)
        );
    }

    @Transactional(readOnly = true)
    public List<Task> getActiveTasks() {
        String userId = SecurityUtils.getUserKeycloakId();
        return taskRepository.findByAssignedToUserKeycloakIdAndStatusIn(
                userId,
                List.of(Status.IN_PROGRESS, Status.REVIEW)
        );
    }

    private void publishTaskEvent(HistoryAction action, Task task, String details){
        eventPublisher.publishEvent(
                new HistoryEvent(
                        SecurityUtils.getUsername(),
                        action,
                        "Task",
                        task.getRepository().getId(),
                        details));
    }

    //Filtri personalizzati. Usa specifications
    @Transactional(readOnly = true)
    public Page<Task> filterTasks(Repo repo, String name, Status status, Priority priority, Difficulty difficulty, LocalDateTime from, LocalDateTime to, Integer expiringDays, Pageable pageable) {
        Specification<Task> spec = Specification
                .where(TaskSpecifications.hasRepo(repo))
                .and(TaskSpecifications.hasName(name))
                .and(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.hasDifficulty(difficulty))
                .and(TaskSpecifications.createdBetween(from, to))
                .and(TaskSpecifications.expiringInDays(expiringDays));

        return taskRepository.findAll(spec,pageable);
    }
}
