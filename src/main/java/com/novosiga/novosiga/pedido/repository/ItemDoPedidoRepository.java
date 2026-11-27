package com.novosiga.novosiga.pedido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.produto.entity.Produto;

@Repository
public interface ItemDoPedidoRepository extends JpaRepository<ItemDoPedido, Integer> {
    List<ItemDoPedido> findByProduto(Produto produto);
    void deleteByProduto(Produto produto);
}
