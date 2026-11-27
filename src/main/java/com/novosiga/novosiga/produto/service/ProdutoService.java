package com.novosiga.novosiga.produto.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.pedido.repository.ItemDoPedidoRepository;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.repository.ProdutoRepository;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ItemDoPedidoRepository itemDoPedidoRepository;

    @Transactional
    public Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }

    public Produto findById(Integer id) {
        return produtoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Integer id) {
        Produto produto = produtoRepository.findById(id).orElse(null);
        if (produto != null) {
            List<ItemDoPedido> itens = itemDoPedidoRepository.findByProduto(produto);
            if (itens != null && !itens.isEmpty()) {
                throw new IllegalStateException("O produto \"" + produto.getDescricaoProduto() + "\" não pode ser excluído por estar vinculado a " 
                        + itens.size() + " pedido(s). Apenas cadastros sem vínculos podem ser excluídos.");
            }
            produtoRepository.delete(produto);
        }
    }
}
