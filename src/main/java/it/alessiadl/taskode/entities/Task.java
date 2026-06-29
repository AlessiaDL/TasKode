package it.alessiadl.taskode.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.alessiadl.taskode.entities.enumerations.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Id
    @Column(name= "id",nullable=false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name="repoID",nullable=false)
    private Repo repository;

    @NotBlank
    @Size(max=50)
    @Column(name="name",nullable = false,length=50)
    private String name;

    @Size(max=255)
    @Column(name="description",nullable = true,length=255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name="priority",nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(name="difficulty",nullable = false)
    private Difficulty difficulty;

    @Column(name="dueDate",nullable = true)
    private LocalDate dueDate;

    @Column(name="createdAt",nullable = false)
    private LocalDateTime createdAt;

    @Size(max=50)
    @Column(name="branchName",nullable = true,length=50)
    private String branchName;

    @ManyToOne
    @JoinColumn(name="assignerID",nullable=false)
    @JsonIgnoreProperties({"team"})
    private TeamMember assigner;

    @ManyToOne
    @JoinColumn(name="assignedToID",nullable=true)
    @JsonIgnoreProperties({"team"})
    private TeamMember assignedTo;

    @PrePersist
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
    }


}
