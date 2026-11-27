package com.novosiga.novosiga.disciplina.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.professor.entity.Professor;

@Repository
public interface DisciplinaRepository extends JpaRepository<Disciplina, Integer> {
    List<Disciplina> findByCurso(Curso curso);
    List<Disciplina> findByProfessor(Professor professor);
}
