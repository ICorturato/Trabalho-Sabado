package com.novosiga.novosiga.professor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Professor {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer idProfessor;

    @Column(nullable = false, length = 50)
    private String nomeProfessor;

    @Column(nullable = false, length = 11)
    private String cpfProfessor;

    @Column(nullable = false, length = 20)
    private String rgProfessor;

    @Column(name = "tel_professor", nullable = false, length = 11)
    private String telefoneProfessor;

    @Column(name = "telefone_professor", nullable = false, length = 11)
    private String telefoneProfessorSchema;

    @Column(name = "end_professor", nullable = false, length = 40)
    private String enderecoProfessor;

    @Column(name = "endereco_professor", nullable = false, length = 40)
    private String enderecoProfessorSchema;

    @Column(nullable = false, length = 50)
    private String graduacaoProfessor;

    @PrePersist
    @PreUpdate
    private void sincronizarColunasLegadas() {
        telefoneProfessorSchema = telefoneProfessor;
        enderecoProfessorSchema = enderecoProfessor;
    }

    @PostLoad
    private void carregarLegadas() {
        if (telefoneProfessor == null) telefoneProfessor = telefoneProfessorSchema;
        if (enderecoProfessor == null) enderecoProfessor = enderecoProfessorSchema;
    }

}
