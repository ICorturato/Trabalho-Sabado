package com.novosiga.novosiga.produto.service;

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

import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.pedido.repository.ItemDoPedidoRepository;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.repository.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ItemDoPedidoRepository itemDoPedidoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void saveDelegatesToRepository() {
        Produto produto = new Produto();
        when(produtoRepository.save(produto)).thenReturn(produto);

        assertSame(produto, produtoService.save(produto));
        verify(produtoRepository).save(produto);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Produto> produtos = List.of(new Produto());
        when(produtoRepository.findAll()).thenReturn(produtos);

        assertEquals(produtos, produtoService.findAll());
        verify(produtoRepository).findAll();
    }

    @Test
    void findByIdReturnsProdutoWhenFound() {
        Produto produto = new Produto();
        when(produtoRepository.findById(1)).thenReturn(Optional.of(produto));

        assertSame(produto, produtoService.findById(1));
        verify(produtoRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(produtoRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(produtoService.findById(1));
        verify(produtoRepository).findById(1);
    }

    @Test
    void deleteByIdDeletesProdutoWhenNoItens() {
        Produto produto = new Produto();
        produto.setDescricaoProduto("Notebook");
        when(produtoRepository.findById(1)).thenReturn(Optional.of(produto));
        when(itemDoPedidoRepository.findByProduto(produto)).thenReturn(List.of());

        produtoService.deleteById(1);

        verify(produtoRepository).delete(produto);
    }

    @Test
    void deleteByIdThrowsExceptionWhenHasItens() {
        Produto produto = new Produto();
        produto.setDescricaoProduto("Notebook");
        when(produtoRepository.findById(1)).thenReturn(Optional.of(produto));
        when(itemDoPedidoRepository.findByProduto(produto)).thenReturn(List.of(new ItemDoPedido()));

        assertThrows(IllegalStateException.class, () -> produtoService.deleteById(1));
        verify(produtoRepository, never()).delete(produto);
    }
}
