package com.novosiga.novosiga.curso.service;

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

import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.repository.AlunoRepository;
import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.curso.repository.CursoRepository;
import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @InjectMocks
    private CursoService cursoService;

    @Test
    void saveDelegatesToRepository() {
        Curso curso = new Curso();
        when(cursoRepository.save(curso)).thenReturn(curso);

        assertSame(curso, cursoService.save(curso));
        verify(cursoRepository).save(curso);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Curso> cursos = List.of(new Curso());
        when(cursoRepository.findAll()).thenReturn(cursos);

        assertEquals(cursos, cursoService.findAll());
        verify(cursoRepository).findAll();
    }

    @Test
    void findByIdReturnsCursoWhenFound() {
        Curso curso = new Curso();
        when(cursoRepository.findById(1)).thenReturn(Optional.of(curso));

        assertSame(curso, cursoService.findById(1));
        verify(cursoRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(cursoRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(cursoService.findById(1));
        verify(cursoRepository).findById(1);
    }

    @Test
    void deleteByIdDeletesCursoWhenNoVinculos() {
        Curso curso = new Curso();
        curso.setNomeCurso("Sistemas");
        when(cursoRepository.findById(1)).thenReturn(Optional.of(curso));
        when(alunoRepository.findByCurso(curso)).thenReturn(List.of());
        when(disciplinaRepository.findByCurso(curso)).thenReturn(List.of());

        cursoService.deleteById(1);

        verify(cursoRepository).delete(curso);
    }

    @Test
    void deleteByIdThrowsExceptionWhenHasAlunos() {
        Curso curso = new Curso();
        curso.setNomeCurso("Sistemas");
        when(cursoRepository.findById(1)).thenReturn(Optional.of(curso));
        when(alunoRepository.findByCurso(curso)).thenReturn(List.of(new Aluno()));

        assertThrows(IllegalStateException.class, () -> cursoService.deleteById(1));
        verify(cursoRepository, never()).delete(curso);
    }

    @Test
    void deleteByIdThrowsExceptionWhenHasDisciplinas() {
        Curso curso = new Curso();
        curso.setNomeCurso("Sistemas");
        when(cursoRepository.findById(1)).thenReturn(Optional.of(curso));
        when(alunoRepository.findByCurso(curso)).thenReturn(List.of());
        when(disciplinaRepository.findByCurso(curso)).thenReturn(List.of(new Disciplina()));

        assertThrows(IllegalStateException.class, () -> cursoService.deleteById(1));
        verify(cursoRepository, never()).delete(curso);
    }
}
