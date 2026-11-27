package com.novosiga.novosiga.curso.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.repository.AlunoRepository;
import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.curso.repository.CursoRepository;
import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;

@Service
public class CursoService {

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Transactional
    public Curso save(Curso curso) {
        return cursoRepository.save(curso);
    }

    public List<Curso> findAll() {
        return cursoRepository.findAll();
    }

    public Curso findById(Integer id) {
        return cursoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Integer id) {
        Curso curso = cursoRepository.findById(id).orElse(null);
        if (curso != null) {
            List<Aluno> alunos = alunoRepository.findByCurso(curso);
            if (alunos != null && !alunos.isEmpty()) {
                throw new IllegalStateException("O curso \"" + curso.getNomeCurso() + "\" não pode ser excluído por ter " 
                        + alunos.size() + " aluno(s) matriculado(s). Apenas cadastros sem vínculos podem ser excluídos.");
            }
            List<Disciplina> disciplinas = disciplinaRepository.findByCurso(curso);
            if (disciplinas != null && !disciplinas.isEmpty()) {
                throw new IllegalStateException("O curso \"" + curso.getNomeCurso() + "\" não pode ser excluído por ter " 
                        + disciplinas.size() + " disciplina(s) vinculada(s). Apenas cadastros sem vínculos podem ser excluídos.");
            }
            cursoRepository.delete(curso);
        }
    }
}
