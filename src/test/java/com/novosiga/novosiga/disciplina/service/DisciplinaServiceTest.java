package com.novosiga.novosiga.disciplina.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

@ExtendWith(MockitoExtension.class)
class DisciplinaServiceTest {

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @InjectMocks
    private DisciplinaService disciplinaService;

    @Test
    void saveDelegatesToRepository() {
        Disciplina disciplina = new Disciplina();
        when(disciplinaRepository.save(disciplina)).thenReturn(disciplina);

        assertSame(disciplina, disciplinaService.save(disciplina));
        verify(disciplinaRepository).save(disciplina);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Disciplina> disciplinas = List.of(new Disciplina());
        when(disciplinaRepository.findAll()).thenReturn(disciplinas);

        assertEquals(disciplinas, disciplinaService.findAll());
        verify(disciplinaRepository).findAll();
    }

    @Test
    void findByIdReturnsDisciplinaWhenFound() {
        Disciplina disciplina = new Disciplina();
        when(disciplinaRepository.findById(1)).thenReturn(Optional.of(disciplina));

        assertSame(disciplina, disciplinaService.findById(1));
        verify(disciplinaRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(disciplinaRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(disciplinaService.findById(1));
        verify(disciplinaRepository).findById(1);
    }

    @Test
    void deleteByIdDelegatesToRepository() {
        disciplinaService.deleteById(1);

        verify(disciplinaRepository).deleteById(1);
    }
}
