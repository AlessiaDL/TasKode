package it.alessiadl.taskode.entities;



import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @NotBlank
    @Size(max=50)
    @Column(name="username",nullable=false,length=50,unique=true)
    private String username;

    @NotBlank
    @Size(max=90)
    @Column(name="email",nullable=false,length=90,unique = true)
    private String email;

    @Size(max=36)
    @Column(name="keycloak_id", nullable=true, unique=true,length=36)
    private String keycloakId;

}
