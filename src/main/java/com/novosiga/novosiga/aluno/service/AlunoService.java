package com.novosiga.novosiga.aluno.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.aluno.dto.AlunoCursoDTO;
import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.repository.AlunoRepository;
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Transactional
    public Aluno save(Aluno aluno) {
        return alunoRepository.save(aluno);
    }

    public List<Aluno> findAll() {
        return alunoRepository.findAll();
    }

    public List<AlunoCursoDTO> listarAlunosPorCurso() {
        return alunoRepository.listarAlunosPorCurso();
    }

    @Transactional
    public void deleteById(Integer id) {
        Aluno aluno = alunoRepository.findById(id).orElse(null);
        if (aluno != null) {
            List<Pedido> pedidos = pedidoRepository.findByAluno(aluno);
            if (pedidos != null && !pedidos.isEmpty()) {
                throw new IllegalStateException("O aluno \"" + aluno.getNomeAluno() + "\" não pode ser excluído por ter " 
                        + pedidos.size() + " pedido(s) em seu nome. Apenas cadastros sem vínculos podem ser excluídos.");
            }
            alunoRepository.delete(aluno);
        }
    }

    public Aluno findById(Integer id) {
        return alunoRepository.findById(id).orElse(null);
    }
}
