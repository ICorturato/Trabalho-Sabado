package com.novosiga.novosiga.pedido.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.service.ProdutoService;

@Service 
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired 
    private ProdutoService produtoService;

    public List<Pedido> findAll() {
        return pedidoRepository.findAll();
    }

    public Pedido findById(Integer id) {
        return pedidoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Integer id) {
        pedidoRepository.deleteById(id);
    }

    @Transactional
    public Pedido salvarPedido(Pedido pedido) {
        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter pelo menos um item");
        }

        pedido.setDataPedido(LocalDate.now());
        
        for (ItemDoPedido item : pedido.getItens()) {
            if (item.getProduto() == null || item.getProduto().getIdProduto() == null) {
                throw new IllegalArgumentException("Produto inválido no item do pedido");
            }
            Produto produto = produtoService.findById(item.getProduto().getIdProduto());
            if (produto == null) {
                throw new RuntimeException("Produto não encontrado");
            }
            item.setProduto(produto);
            item.setPreco(produto.getValorProduto());
            item.atualizarSubtotal();
            item.setPedido(pedido);
        }

        pedido.atualizarTotal();
        return pedidoRepository.save(pedido);
    }
}
