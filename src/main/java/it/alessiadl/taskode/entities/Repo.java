package it.alessiadl.taskode.entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.alessiadl.taskode.entities.enumerations.RepoStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Table(name="Repository",schema="devtaskmanager")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity
public class Repo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id",nullable=false)
    private int id;

    @NotBlank
    @Size(max=100)
    @Column(name="name",nullable=false,length=100)
    private String name;

    @NotBlank
    @Pattern(regexp = "^(https?://)?([\\w-]+\\.)+[\\w-]+(/.*)?$")
    @Size(max=255)
    @Column(name="url",nullable=false,length=255,unique = true)
    private String url;

    @ManyToOne
    @JoinColumn(name="teamID",nullable=false)
    private Team team;

    @OneToMany(mappedBy = "repository",cascade=CascadeType.PERSIST,orphanRemoval = false,fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"repository"})
    private List<Task> tasks;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable=false,length=50)
    private RepoStatus status;
}
