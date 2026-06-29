package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.History;
import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import it.alessiadl.taskode.repositories.HistoryRepository;
import it.alessiadl.taskode.specifications.HistorySpecifications;
import it.alessiadl.taskode.support.HistoryEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistoryService {

    @Autowired
    private HistoryRepository historyRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSave(HistoryEvent event) {
       save(event,true);
    }

    @TransactionalEventListener(phase =TransactionPhase.AFTER_ROLLBACK)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(HistoryEvent event){
        save(event,false);
    }
    private void save(HistoryEvent event,boolean success){
        History history = new History();
        history.setUsername(event.getUsername());
        history.setAction(event.getAction());
        history.setEntityType(event.getEntityType());
        if(event.getEntityId()!=null) history.setEntityId(event.getEntityId());
        history.setDetails(event.getDetails());
        history.setSuccess(success);
        historyRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<History> getByUsername(String username) {
        return historyRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public Page<History> filterHistory(String entityType, int entityId,
                                       HistoryAction action, String username,
                                       Boolean success,
                                       LocalDateTime from, LocalDateTime to,
                                       Pageable pageable) {
        Specification<History> spec = Specification
                .where(HistorySpecifications.hasEntityType(entityType))
                .and(HistorySpecifications.hasEntityId(entityId))
                .and(HistorySpecifications.hasAction(action))
                .and(HistorySpecifications.hasUsername(username))
                .and(HistorySpecifications.isSuccess(success))
                .and(HistorySpecifications.createdBetween(from, to));

        return historyRepository.findAll(spec, pageable);
    }
}
