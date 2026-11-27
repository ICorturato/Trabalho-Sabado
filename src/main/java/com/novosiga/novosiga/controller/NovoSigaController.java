package com.novosiga.novosiga.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.novosiga.novosiga.aluno.repository.AlunoRepository;
import com.novosiga.novosiga.curso.repository.CursoRepository;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;
import com.novosiga.novosiga.produto.repository.ProdutoRepository;
import com.novosiga.novosiga.professor.repository.ProfessorRepository;
import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.service.UsuarioService;

@Controller
public class NovoSigaController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @GetMapping({"", "/", "/novosiga"})
    public String index(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String login = auth.getName();
            Usuario usuario = usuarioService.findByLogin(login).orElse(null);
            model.addAttribute("usuarioLogado", usuario);
            model.addAttribute("isAutenticado", true);
        } else {
            model.addAttribute("isAutenticado", false);
        }

        model.addAttribute("totalAlunos", alunoRepository.count());
        model.addAttribute("totalProfessores", professorRepository.count());
        model.addAttribute("totalCursos", cursoRepository.count());
        model.addAttribute("totalDisciplinas", disciplinaRepository.count());
        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("totalPedidos", pedidoRepository.count());

        return "index";
    }
}
