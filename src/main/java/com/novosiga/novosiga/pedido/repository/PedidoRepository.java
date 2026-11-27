package com.novosiga.novosiga.pedido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.pedido.entity.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByAluno(Aluno aluno);
    void deleteByAluno(Aluno aluno);
}
