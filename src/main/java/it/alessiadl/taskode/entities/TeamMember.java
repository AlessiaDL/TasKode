package it.alessiadl.taskode.entities;

import it.alessiadl.taskode.entities.enumerations.Role;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Table(name="TeamMember",schema="devtaskmanager")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity
public class TeamMember {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="teamMemberID")
    private int id;

    @ManyToOne
    @JoinColumn(name="userID")
    private User user;

    @ManyToOne
    @JoinColumn(name="teamID")
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(name="teamRole",nullable=false,length=50)
    private Role role;

}
