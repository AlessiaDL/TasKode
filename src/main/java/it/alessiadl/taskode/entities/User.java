package it.alessiadl.taskode.entities;


import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Table(name="UserData",schema="devtaskmanager")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@Entity
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="userID",nullable=false)
    private int id;

    @Column(name="username",nullable=false,length=50,unique=true)
    private String username;

    @Column(name="email",nullable=false,length=90,unique = true)
    private String email;

}
