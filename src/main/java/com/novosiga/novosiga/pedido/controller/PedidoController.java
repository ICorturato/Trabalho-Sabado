package com.novosiga.novosiga.pedido.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.service.AlunoService;
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.service.PedidoService;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.service.ProdutoService;

@Controller 
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired 
    private PedidoService pedidoService;

    @Autowired 
    private AlunoService alunoService;

    @Autowired 
    private ProdutoService produtoService;

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidoService.findAll());
        return "pedido/listarPedidos";
    }

    @PostMapping 
    @ResponseBody
    public Pedido salvarPedido(@RequestBody Pedido pedido) {
        return pedidoService.salvarPedido(pedido);
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {

        model.addAttribute("pedido", new Pedido());
        
        List<Aluno> alunos = alunoService.findAll();
        model.addAttribute("alunos", alunos);

        List<Produto> produtos = produtoService.findAll();
        model.addAttribute("produtos", produtos);

        return "pedido/formularioPedido";
    }
}
