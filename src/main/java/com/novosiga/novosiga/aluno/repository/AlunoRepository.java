package com.novosiga.novosiga.aluno.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.aluno.dto.AlunoCursoDTO;
import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.curso.entity.Curso;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Integer> {

    @Query(
            """
                select new com.novosiga.novosiga.aluno.dto.AlunoCursoDTO(a.nomeAluno, c.nomeCurso)
                from Aluno a join a.curso c
                order by c.nomeCurso, a.nomeAluno
            """
    )
    List<AlunoCursoDTO> listarAlunosPorCurso();

    List<Aluno> findByCurso(Curso curso);

}
