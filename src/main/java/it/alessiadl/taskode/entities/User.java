package it.alessiadl.taskode.entities;



import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @JsonIgnore
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id",nullable=false)
    private Integer id;

    @Column(name="username",nullable=false,length=50,unique=true)
    private String username;

    @Column(name="email",nullable=false,length=90,unique = true)
    private String email;

    @Column(name="keycloak_id", nullable=true, unique=true,length=36)
    private String keycloakId;

}
