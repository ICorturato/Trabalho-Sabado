package com.novosiga.novosiga.pedido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.service.ProdutoService;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoService produtoService;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void salvarPedidoFillsItemDataAndSavesOrder() {
        Produto produto = new Produto();
        produto.setIdProduto(7);
        produto.setValorProduto(12.5);

        ItemDoPedido item = new ItemDoPedido();
        item.setQuantidade(3);
        item.setProduto(produto);

        Pedido pedido = new Pedido();
        pedido.setItens(List.of(item));
        when(produtoService.findById(7)).thenReturn(produto);
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        Pedido saved = pedidoService.salvarPedido(pedido);

        assertEquals(LocalDate.now(), pedido.getDataPedido());
        assertEquals(produto, item.getProduto());
        assertEquals(12.5, item.getPreco());
        assertEquals(37.5, item.getSubtotal());
        assertEquals(37.5, pedido.getTotalPedido());
        assertEquals(pedido, item.getPedido());
        assertEquals(pedido, saved);
        verify(produtoService).findById(7);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void salvarPedidoRejectsUnknownProduct() {
        Produto produto = new Produto();
        produto.setIdProduto(7);
        ItemDoPedido item = new ItemDoPedido();
        item.setProduto(produto);
        item.setQuantidade(1);
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(item));
        when(produtoService.findById(7)).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> pedidoService.salvarPedido(pedido));

        assertEquals("Produto não encontrado", exception.getMessage());
        verify(produtoService).findById(7);
    }

    @Test
    void salvarPedidoRejectsEmptyItems() {
        Pedido pedido = new Pedido();
        pedido.setItens(List.of());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> pedidoService.salvarPedido(pedido));
        assertEquals("O pedido deve conter pelo menos um item", exception.getMessage());
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Pedido> pedidos = List.of(new Pedido());
        when(pedidoRepository.findAll()).thenReturn(pedidos);

        assertEquals(pedidos, pedidoService.findAll());
        verify(pedidoRepository).findAll();
    }

    @Test
    void findByIdReturnsPedidoWhenFound() {
        Pedido pedido = new Pedido();
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));

        assertEquals(pedido, pedidoService.findById(1));
        verify(pedidoRepository).findById(1);
    }

    @Test
    void deleteByIdDelegatesToRepository() {
        pedidoService.deleteById(1);

        verify(pedidoRepository).deleteById(1);
    }
}
