package com.novosiga.novosiga.professor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;
import com.novosiga.novosiga.professor.entity.Professor;
import com.novosiga.novosiga.professor.repository.ProfessorRepository;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceTest {

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @InjectMocks
    private ProfessorService professorService;

    @Test
    void saveDelegatesToRepository() {
        Professor professor = new Professor();
        when(professorRepository.save(professor)).thenReturn(professor);

        assertSame(professor, professorService.save(professor));
        verify(professorRepository).save(professor);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Professor> professores = List.of(new Professor());
        when(professorRepository.findAll()).thenReturn(professores);

        assertEquals(professores, professorService.findAll());
        verify(professorRepository).findAll();
    }

    @Test
    void findByIdReturnsProfessorWhenFound() {
        Professor professor = new Professor();
        when(professorRepository.findById(1)).thenReturn(Optional.of(professor));

        assertSame(professor, professorService.findById(1));
        verify(professorRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(professorRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(professorService.findById(1));
        verify(professorRepository).findById(1);
    }

    @Test
    void deleteByIdDeletesProfessorWhenNoDisciplinas() {
        Professor professor = new Professor();
        professor.setNomeProfessor("Carlos");
        when(professorRepository.findById(1)).thenReturn(Optional.of(professor));
        when(disciplinaRepository.findByProfessor(professor)).thenReturn(List.of());

        professorService.deleteById(1);

        verify(professorRepository).delete(professor);
    }

    @Test
    void deleteByIdThrowsExceptionWhenHasDisciplinas() {
        Professor professor = new Professor();
        professor.setNomeProfessor("Carlos");
        when(professorRepository.findById(1)).thenReturn(Optional.of(professor));
        when(disciplinaRepository.findByProfessor(professor)).thenReturn(List.of(new Disciplina()));

        assertThrows(IllegalStateException.class, () -> professorService.deleteById(1));
        verify(professorRepository, never()).delete(professor);
    }
}
