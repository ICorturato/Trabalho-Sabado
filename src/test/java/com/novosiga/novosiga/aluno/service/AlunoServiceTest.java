package com.novosiga.novosiga.aluno.service;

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
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void saveDelegatesToRepository() {
        Aluno aluno = new Aluno();
        when(alunoRepository.save(aluno)).thenReturn(aluno);

        assertSame(aluno, alunoService.save(aluno));
        verify(alunoRepository).save(aluno);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Aluno> alunos = List.of(new Aluno());
        when(alunoRepository.findAll()).thenReturn(alunos);

        assertEquals(alunos, alunoService.findAll());
        verify(alunoRepository).findAll();
    }

    @Test
    void findByIdReturnsAlunoWhenFound() {
        Aluno aluno = new Aluno();
        when(alunoRepository.findById(1)).thenReturn(Optional.of(aluno));

        assertSame(aluno, alunoService.findById(1));
        verify(alunoRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(alunoRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(alunoService.findById(1));
        verify(alunoRepository).findById(1);
    }

    @Test
    void deleteByIdDeletesAlunoWhenNoPedidos() {
        Aluno aluno = new Aluno();
        aluno.setNomeAluno("Lucas");
        when(alunoRepository.findById(1)).thenReturn(Optional.of(aluno));
        when(pedidoRepository.findByAluno(aluno)).thenReturn(List.of());

        alunoService.deleteById(1);

        verify(alunoRepository).delete(aluno);
    }

    @Test
    void deleteByIdThrowsExceptionWhenHasPedidos() {
        Aluno aluno = new Aluno();
        aluno.setNomeAluno("Lucas");
        when(alunoRepository.findById(1)).thenReturn(Optional.of(aluno));
        when(pedidoRepository.findByAluno(aluno)).thenReturn(List.of(new Pedido()));

        assertThrows(IllegalStateException.class, () -> alunoService.deleteById(1));
        verify(alunoRepository, never()).delete(aluno);
    }
}
