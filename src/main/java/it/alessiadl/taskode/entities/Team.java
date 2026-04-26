package it.alessiadl.taskode.entities;

import jakarta.persistence.*;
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
    @Column(name="teamID",nullable=false)
    private int id;

    @Column(name="teamName",nullable=false,length=50)
    private String name;

    @OneToMany(mappedBy = "team")
    private List<TeamMember> members;

    @OneToMany(mappedBy="team")
    private List<Repository> repositories;
}
