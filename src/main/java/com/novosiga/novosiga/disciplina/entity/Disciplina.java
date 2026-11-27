package com.novosiga.novosiga.disciplina.entity;

import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.professor.entity.Professor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class Disciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer idDisciplina;

    @Column(nullable = false, length = 50)
    private String nomeDisciplina;

    @Column(nullable = false, length = 10)
    private String siglaDisciplina;

    @Column(nullable = false)
    private Integer cargaHorariaDisciplina;

    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHorariaSchema;

    @ManyToOne
    @JoinColumn(name = "id_curso_fk", nullable = false)
    private Curso curso;

    @ManyToOne
    @JoinColumn(name = "id_professor_fk", nullable = false)
    private Professor professor;

    @PrePersist
    @PreUpdate
    private void sincronizarColunaLegada() {
        cargaHorariaSchema = cargaHorariaDisciplina;
    }

    @PostLoad
    private void carregarLegada() {
        if (cargaHorariaDisciplina == null) {
            cargaHorariaDisciplina = cargaHorariaSchema;
        }
    }

}
