package com.novosiga.novosiga.professor.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;
import com.novosiga.novosiga.professor.entity.Professor;
import com.novosiga.novosiga.professor.repository.ProfessorRepository;

@Service
public class ProfessorService {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Transactional
    public Professor save(Professor professor) {
        return professorRepository.save(professor);
    }

    public List<Professor> findAll() {
        return professorRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        Professor professor = professorRepository.findById(id).orElse(null);
        if (professor != null) {
            List<Disciplina> disciplinas = disciplinaRepository.findByProfessor(professor);
            if (disciplinas != null && !disciplinas.isEmpty()) {
                throw new IllegalStateException("O professor \"" + professor.getNomeProfessor() + "\" não pode ser excluído por ter " 
                        + disciplinas.size() + " disciplina(s) sob sua responsabilidade. Apenas cadastros sem vínculos podem ser excluídos.");
            }
            professorRepository.delete(professor);
        }
    }

    public Professor findById(Integer id) {
        return professorRepository.findById(id).orElse(null);
    }
}
