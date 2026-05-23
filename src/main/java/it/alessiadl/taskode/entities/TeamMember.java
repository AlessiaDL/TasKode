package it.alessiadl.taskode.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.alessiadl.taskode.entities.enumerations.Role;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Table(name="TeamMember",schema="devtaskmanager",
        uniqueConstraints = @UniqueConstraint(columnNames = {"teamID", "userID"}))
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity
public class TeamMember {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    private int id;

    @ManyToOne
    @JoinColumn(name="userID",nullable=false)
    private User user;

    @ManyToOne
    @JoinColumn(name="teamID",nullable=false)
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(name="role",nullable=false,length=50)
    private Role role;

}
