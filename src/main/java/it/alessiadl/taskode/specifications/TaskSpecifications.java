package it.alessiadl.taskode.specifications;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Priority;
import it.alessiadl.taskode.entities.enumerations.Status;
import it.alessiadl.taskode.support.exceptions.InvalidDateRangeException;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TaskSpecifications {
    public static Specification<Task> hasName(String name) {
        return (root, query, criteriabuilder) -> {
            if (name != null && !name.isBlank())
                return criteriabuilder.like(criteriabuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
            return null;
        };
    }

    public static Specification<Task> hasStatus(Status status) {
        return (root, query, criteriabuilder) -> {
            if (status != null)
                return criteriabuilder.equal(root.get("status"), status);
            return null;
        };
    }

    public static Specification<Task> hasPriority(Priority priority){
        return (root, query, criteriabuilder) -> {
            if (priority != null)
                return criteriabuilder.equal(root.get("priority"), priority);
            return null;
        };
    }

    public static Specification<Task> hasDifficulty(Difficulty difficulty){
        return (root, query, criteriabuilder) -> {
            if (difficulty!= null)
                return criteriabuilder.equal(root.get("difficulty"), difficulty);
            return null;
        };
    }

    public static Specification<Task> hasRepo(Repo repo){
        return (root, query, criteriabuilder) -> {
            if (repo!= null)
                return criteriabuilder.equal(root.get("repository"), repo);
            return null;
        };
    }

    public static Specification<Task> createdBetween(LocalDateTime from, LocalDateTime to){
        return (root,query,criteriabuilder) ->{
            if (from != null && to != null && from.isAfter(to)) {
                throw new InvalidDateRangeException("Data inserita non valida");
            }
            if(from!=null){
                if(to==null) return criteriabuilder.greaterThanOrEqualTo(root.get("createdAt"),from);
                return criteriabuilder.between(root.get("createdAt"),from,to);
            }
            else{
                if(to==null) return null;
                return criteriabuilder.lessThanOrEqualTo(root.get("createdAt"),to);
            }
        };
    }

    public static Specification<Task> expiringInDays(Integer days){
        return(root, query, criteriabuilder) -> {
            if(days == null) return null;
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime then = now.plusDays(days);
            return criteriabuilder.between(root.get("dueDate"),now,then);
        };
    }

}
