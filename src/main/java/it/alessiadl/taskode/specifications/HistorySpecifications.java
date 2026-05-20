package it.alessiadl.taskode.specifications;

import it.alessiadl.taskode.entities.History;
import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import it.alessiadl.taskode.support.exceptions.InvalidDateRangeException;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class HistorySpecifications {
    public static Specification<History> hasUsername(String username) {
        return (root, query, criteriabuilder) -> {
            if (username != null)
                return criteriabuilder.equal(root.get("username"), username);
            return null;
        };
    }

    public static Specification<History> hasAction(HistoryAction action) {
        return (root, query, criteriabuilder) -> {
            if (action != null)
                return criteriabuilder.equal(root.get("action"), action);
            return null;
        };
    }

    public static Specification<History> hasEntityType(String entityType) {
        return (root, query, criteriabuilder) -> {
            if (entityType != null)
                return criteriabuilder.equal(root.get("entityType"), entityType);
            return null;
        };
    }

    public static Specification<History> hasEntityId(int entityId) {
        return (root, query, criteriabuilder) -> {
                return criteriabuilder.equal(root.get("entityId"), entityId);
        };
    }

    public static Specification<History> isSuccess(Boolean success) {
        return (root, query, cb) -> {
            if (success != null)
                return cb.equal(root.get("success"), success);
            return null;
        };
    }


    public static Specification<History> createdBetween(LocalDateTime from, LocalDateTime to){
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

}
