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
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.specifications.TaskSpecifications;
import it.alessiadl.taskode.support.exceptions.CancelledTaskException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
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

    @Transactional(readOnly = false)
    public void addTask(Task task, int repoId, int assignerId){
        Repo repo=repoRepository.getReferenceById(repoId);
        TeamMember assigner=teamMemberRepository.getReferenceById(assignerId);
        if(!assigner.getTeam().equals(repo.getTeam()))
            throw new RuntimeException("Il team dell'assegnatario e della repository non coincidono");

        task.setRepository(repo);
        task.setAssigner(assigner);
        taskRepository.save(task);

    }
    @Transactional(readOnly = false)
    public void acceptTask(Task task,int assignedToId){
        TeamMember assignedTo = getMemberInTeam(task, assignedToId);
        task.setAssignedTo(assignedTo);
        task.setStatus(Status.IN_PROGRESS);
        taskRepository.save(task);
    }
    @Transactional(readOnly = false)
    public void goToReview(Task task,int assignedToId){
        TeamMember assignedTo = getMemberInTeam(task, assignedToId);
        task.setAssignedTo(assignedTo);
        task.setStatus(Status.REVIEW);
        taskRepository.save(task);
    }

    private TeamMember getMemberInTeam(Task task, int memberId) { //logica duplicata in goToReview e addTask
        //dove si cerca di verificare che il task sia cancellato e il team del task sia uguale
        //al team dell'utente
        if (task.getStatus() == Status.CANCELLED) {
            throw new CancelledTaskException("Non puoi operare su un task cancellato");
        }
        TeamMember member = teamMemberRepository.getReferenceById(memberId);
        if (!task.getRepository().getTeam().equals(member.getTeam()))
            throw new RuntimeException("Il team del task e il team dell'assegnante non coincidono");
        return member;
    }
    @Transactional(readOnly = false)
    public void reviewTask(Task task,boolean acceptance){
        if (task.getStatus() == Status.CANCELLED) {
            throw new CancelledTaskException("Non puoi operare su un task cancellato");
        }
        if(acceptance){
            task.setStatus(Status.COMPLETED);
        } else {
            task.setStatus(Status.IN_PROGRESS);
        }
        taskRepository.save(task);
    }

    @Transactional(readOnly = false)
    public void cancelTask(Task task){
        task.setStatus(Status.CANCELLED);
        taskRepository.save(task);
    }

    //filtri personalizzati. Usa specifications
    public List<Task> filterTasks(Status status, Priority priority, Difficulty difficulty, LocalDateTime from, LocalDateTime to) {
        Specification<Task> spec = Specification
                .where(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.hasDifficulty(difficulty))
                .and(TaskSpecifications.createdBetween(from, to));

        return taskRepository.findAll(spec);
    }
}
