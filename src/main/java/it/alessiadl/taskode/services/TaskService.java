package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Priority;
import it.alessiadl.taskode.entities.enumerations.Status;
import it.alessiadl.taskode.repositories.RepoRepository;
import it.alessiadl.taskode.repositories.TaskRepository;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.specifications.TaskSpecifications;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.CancelledTaskException;
import it.alessiadl.taskode.support.exceptions.TaskAlreadyAssignedException;
import it.alessiadl.taskode.support.exceptions.TaskNotInReviewException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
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

    @Transactional
    public Task addTask(Task task, int repoId){
        String username= SecurityUtils.getUsername();
        Repo repository=repoRepository.findById(repoId)
                .orElseThrow(()->new RuntimeException("ERROR_REPOSITORY_NOT_FOUND"));
        TeamMember assigner=teamMemberRepository.findByUserUsernameAndTeam(username,repository.getTeam())
                .orElseThrow(()->new RuntimeException("ERROR_NOT_MEMBER"));
        task.setRepository(repository);
        task.setAssigner(assigner);
        taskRepository.save(task);
        return task;
    }
    @Transactional //READ_COMMITTED
    public void acceptTask(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new RuntimeException("ERROR_TASK_NOT_FOUND"));
        String username=SecurityUtils.getUsername();
        Team team=task.getRepository().getTeam();
        TeamMember assignedTo = teamMemberRepository.findByUserUsernameAndTeam(username,team)
                .orElseThrow(()->new RuntimeException("ERROR_NOT_ASSIGNED"));

        if(task.getStatus()==Status.CANCELLED) throw new CancelledTaskException("ERROR_CANCELLED_TASK");
        if(task.getAssignedTo()!=null) throw new TaskAlreadyAssignedException("ERROR_ALREADY_ASSIGNED");


        task.setAssignedTo(assignedTo);
        task.setStatus(Status.IN_PROGRESS);

        taskRepository.save(task);

    }
    @Transactional //READ_COMMITTED
    public void goToReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new RuntimeException("ERROR_TASK_NOT_FOUND"));
        Integer userId=SecurityUtils.getUserId();
        if(task.getAssignedTo()==null) throw new RuntimeException("ERROR_NOT_ASSIGNED");
        if(task.getAssignedTo().getUser().getId()!=userId) throw new RuntimeException("ERROR_NOT_AUTHORIZED");

        task.setStatus(Status.REVIEW);
        taskRepository.save(task);
    }

    @Transactional //READ_COMMITTED
    public void approveReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new RuntimeException("ERROR_TASK_NOT_FOUND"));
        if (task.getStatus() == Status.CANCELLED) throw new CancelledTaskException("ERROR_CANCELLED_TASK");
        if (task.getStatus() != Status.REVIEW) throw new TaskNotInReviewException("ERROR_TASK_NOT_IN_REVIEW");
        task.setStatus(Status.COMPLETED);
        taskRepository.save(task);
    }
    @Transactional //READ_COMMITTED
    public void rejectReview(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new RuntimeException("ERROR_TASK_NOT_FOUND"));
        if (task.getStatus() == Status.CANCELLED) throw new CancelledTaskException("ERROR_CANCELLED_TASK");
        if (task.getStatus() != Status.REVIEW) throw new TaskNotInReviewException("ERROR_TASK_NOT_IN_REVIEW");
        task.setStatus(Status.IN_PROGRESS);
        taskRepository.save(task);
    }

    @Transactional //READ_COMMITTED
    public void cancelTask(int taskId){
        Task task=taskRepository.findById(taskId).
                orElseThrow(()-> new RuntimeException("ERROR_TASK_NOT_FOUND"));
        task.setStatus(Status.CANCELLED);
        taskRepository.save(task);
    }

    //filtri personalizzati. Usa specifications
    @Transactional(readOnly = true)
    public List<Task> filterTasks(Status status, Priority priority, Difficulty difficulty, LocalDateTime from, LocalDateTime to) {
        Specification<Task> spec = Specification
                .where(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.hasDifficulty(difficulty))
                .and(TaskSpecifications.createdBetween(from, to));

        return taskRepository.findAll(spec);
    }
}
