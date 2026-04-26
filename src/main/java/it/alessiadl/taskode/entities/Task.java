package it.alessiadl.taskode.entities;


import it.alessiadl.taskode.entities.compositeKeys.*;
import it.alessiadl.taskode.entities.enumerations.*;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Table(name="Task",schema="devtaskmanager")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity

public class Task {

    @EmbeddedId
    private TaskPKs id;

    @MapsId("repository")
    @ManyToOne
    @JoinColumn(name="repoID")
    private Repository repository;

    @Column(name="taskName",nullable = false,length=50)
    private String name;

    @Column(name="taskDescription",nullable = true,length=255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name="taskStatus",nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name="taskPriority",nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(name="taskDifficulty",nullable = false)
    private Difficulty difficulty;

    @Column(name="dueDate",nullable = true)
    private LocalDate dueDate;

    @Column(name="createdAt",nullable = false)
    private LocalDateTime createdAt;

    @Column(name="branchName",nullable = true,length=50)
    private String branchName;

    @ManyToOne
    @JoinColumn(name="assignerID",nullable=false)
    private TeamMember assigner;

    @ManyToOne
    @JoinColumn(name="assignedToID",nullable=true)
    private TeamMember assignedTo;

    @PrePersist
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
    }


}
