package it.alessiadl.taskode.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Table(name="Team",schema="devtaskmanager")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity
public class Team {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id",nullable=false)
    private int id;

    @NotBlank
    @Size(max=50)
    @Column(name="name",nullable=false,length=50)
    private String name;

    @OneToMany(mappedBy = "team",cascade=CascadeType.ALL,orphanRemoval=true,fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"team"})
    private List<TeamMember> members;

    @OneToMany(mappedBy="team",cascade=CascadeType.ALL,orphanRemoval=true,fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"team"})
    private List<Repo> repositories;
}
