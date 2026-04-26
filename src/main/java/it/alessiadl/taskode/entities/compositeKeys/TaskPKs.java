package it.alessiadl.taskode.entities.compositeKeys;

import it.alessiadl.taskode.entities.*;
import jakarta.persistence.Embeddable;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;

@EqualsAndHashCode
@Getter
@Embeddable
public class TaskPKs implements Serializable {

    @ManyToOne
    @JoinColumn(name="repoID",nullable = false)
    private Repository repository;

    @Column(name="num",nullable=false)
    private int num;

    public TaskPKs(int num,Repository repository){
        this.num=num;
        this.repository=repository;
    }

    public TaskPKs(){};
}
