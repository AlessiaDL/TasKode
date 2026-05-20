package it.alessiadl.taskode.entities;

import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "history")
public class History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;


    @Column(name = "username", nullable = false, length = 50)
    private String username;


    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private HistoryAction action;


    @Column(name = "entityType", nullable = false, length = 50)
    private String entityType;


    @Column(name = "entityId", nullable = false)
    private Integer entityId;

    @Column(name = "details", nullable = false,length = 255)
    private String details;


    @Column(name = "createdAt", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "success", nullable = false)
    private boolean success;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}