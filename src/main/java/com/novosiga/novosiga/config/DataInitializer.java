package com.novosiga.novosiga.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.repository.AlunoRepository;
import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.curso.repository.CursoRepository;
import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.repository.DisciplinaRepository;
import com.novosiga.novosiga.pedido.entity.ItemDoPedido;
import com.novosiga.novosiga.pedido.entity.Pedido;
import com.novosiga.novosiga.pedido.repository.PedidoRepository;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.repository.ProdutoRepository;
import com.novosiga.novosiga.professor.entity.Professor;
import com.novosiga.novosiga.professor.repository.ProfessorRepository;
import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.repository.UsuarioRepository;
import com.novosiga.novosiga.usuario.service.UsuarioService;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Override
    public void run(String... args) {
        inicializarUsuarios();
        inicializarCursos();
        inicializarProfessores();
        inicializarDisciplinas();
        inicializarAlunos();
        inicializarProdutos();
        inicializarPedidos();
    }

    private void inicializarUsuarios() {
        if (usuarioRepository.findByLoginUsuario("admin").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNomeUsuario("Administrador do Sistema");
            admin.setCpfUsuario("00000000000");
            admin.setLoginUsuario("admin");
            admin.setSenhaUsuario("admin123");
            admin.setRole("ROLE_ADMIN");
            usuarioService.save(admin);
        }
    }

    private void inicializarCursos() {
        if (cursoRepository.count() == 0) {
            cursoRepository.save(new Curso(null, "Sistemas para Internet", "Desenvolvimento de aplicações web modernas, encontrabilidade e cloud.", 2200));
            cursoRepository.save(new Curso(null, "Análise e Desenv. de Sistemas", "Formação prática em engenharia de software, banco de dados e APIs.", 2400));
            cursoRepository.save(new Curso(null, "Engenharia de Software", "Metodologias ágeis, arquitetura corporativa e ciclo de vida de sistemas.", 3600));
            cursoRepository.save(new Curso(null, "Ciência da Computação", "Algoritmos avançados, inteligência computacional e estruturas de dados.", 3200));
            cursoRepository.save(new Curso(null, "Redes de Computadores", "Infraestrutura de redes, cibersegurança, switches, roteamento e nuvem.", 2000));
            cursoRepository.save(new Curso(null, "Inteligência Artificial", "Aprendizado de máquina, redes neurais e processamento de linguagem natural.", 2400));
        }
    }

    private void inicializarProfessores() {
        if (professorRepository.count() == 0) {
            Professor p1 = new Professor();
            p1.setNomeProfessor("Dr. Carlos Eduardo Silva");
            p1.setCpfProfessor("11122233344");
            p1.setRgProfessor("123456789");
            p1.setTelefoneProfessor("11987654321");
            p1.setEnderecoProfessor("Av. Paulista, 1000");
            p1.setGraduacaoProfessor("Doutor em Ciência da Computação");
            professorRepository.save(p1);

            Professor p2 = new Professor();
            p2.setNomeProfessor("Ma. Fernanda Souza Lima");
            p2.setCpfProfessor("22233344455");
            p2.setRgProfessor("234567890");
            p2.setTelefoneProfessor("11987654322");
            p2.setEnderecoProfessor("Rua das Flores, 250");
            p2.setGraduacaoProfessor("Mestre em Engenharia de Software");
            professorRepository.save(p2);

            Professor p3 = new Professor();
            p3.setNomeProfessor("Me. Roberto Martins Costa");
            p3.setCpfProfessor("33344455566");
            p3.setRgProfessor("345678901");
            p3.setTelefoneProfessor("11987654323");
            p3.setEnderecoProfessor("Av. Ipiranga, 450");
            p3.setGraduacaoProfessor("Mestre em Sistemas de Informação");
            professorRepository.save(p3);

            Professor p4 = new Professor();
            p4.setNomeProfessor("Dra. Juliana Barbosa Rocha");
            p4.setCpfProfessor("44455566677");
            p4.setRgProfessor("456789012");
            p4.setTelefoneProfessor("11987654324");
            p4.setEnderecoProfessor("Rua Augusta, 820");
            p4.setGraduacaoProfessor("Doutora em Inteligência Artificial");
            professorRepository.save(p4);

            Professor p5 = new Professor();
            p5.setNomeProfessor("Me. Lucas Gabriel Pereira");
            p5.setCpfProfessor("55566677788");
            p5.setRgProfessor("567890123");
            p5.setTelefoneProfessor("11987654325");
            p5.setEnderecoProfessor("Rua Vergueiro, 1200");
            p5.setGraduacaoProfessor("Mestre em Redes e Segurança");
            professorRepository.save(p5);

            Professor p6 = new Professor();
            p6.setNomeProfessor("Ma. Aline Santos Oliveira");
            p6.setCpfProfessor("66677788899");
            p6.setRgProfessor("678901234");
            p6.setTelefoneProfessor("11987654326");
            p6.setEnderecoProfessor("Alameda Santos, 310");
            p6.setGraduacaoProfessor("Mestre em Interação Humano-Computador");
            professorRepository.save(p6);
        }
    }

    private void inicializarDisciplinas() {
        if (disciplinaRepository.count() == 0) {
            List<Curso> cursos = cursoRepository.findAll();
            List<Professor> professores = professorRepository.findAll();

            if (!cursos.isEmpty() && !professores.isEmpty()) {
                disciplinaRepository.save(new Disciplina(null, "Projeto de Encontrabilidade", "ENCONT01", 80, 80, cursos.get(0), professores.get(0)));
                disciplinaRepository.save(new Disciplina(null, "Programação Web Back-End", "PWBE02", 100, 100, cursos.get(Math.min(1, cursos.size() - 1)), professores.get(Math.min(1, professores.size() - 1))));
                disciplinaRepository.save(new Disciplina(null, "Estrutura de Dados e Algoritmos", "EDAL03", 80, 80, cursos.get(Math.min(3, cursos.size() - 1)), professores.get(Math.min(2, professores.size() - 1))));
                disciplinaRepository.save(new Disciplina(null, "Inteligência Artificial Aplicada", "IAAP04", 80, 80, cursos.get(Math.min(5, cursos.size() - 1)), professores.get(Math.min(3, professores.size() - 1))));
                disciplinaRepository.save(new Disciplina(null, "Segurança em Redes Corporativas", "SRED05", 80, 80, cursos.get(Math.min(4, cursos.size() - 1)), professores.get(Math.min(4, professores.size() - 1))));
                disciplinaRepository.save(new Disciplina(null, "Design de Interfaces e Acessibilidade", "DIAC06", 60, 60, cursos.get(0), professores.get(Math.min(5, professores.size() - 1))));
            }
        }
    }

    private void inicializarAlunos() {
        if (alunoRepository.count() == 0) {
            List<Curso> cursos = cursoRepository.findAll();

            Aluno a1 = new Aluno(null, "Lucas Henrique Ramos", "Rua Treze de Maio, 100", "Bela Vista", "São Paulo", "SP", "01310100", "11971234567", "12345678901", null, null, !cursos.isEmpty() ? cursos.get(0) : null);
            Aluno a2 = new Aluno(null, "Beatriz Silva Mendonça", "Rua Abílio Soares, 250", "Paraíso", "São Paulo", "SP", "04001001", "11972345678", "23456789012", null, null, cursos.size() > 1 ? cursos.get(1) : null);
            Aluno a3 = new Aluno(null, "Gabriel Souza Alcântara", "Rua dos Pinheiros, 540", "Pinheiros", "São Paulo", "SP", "05402000", "11973456789", "34567890123", null, null, cursos.size() > 2 ? cursos.get(2) : null);
            Aluno a4 = new Aluno(null, "Mariana Dias Fagundes", "Rua Haddock Lobo, 780", "Cerqueira César", "São Paulo", "SP", "01414000", "11974567890", "45678901234", null, null, cursos.size() > 3 ? cursos.get(3) : null);
            Aluno a5 = new Aluno(null, "Rafael Costa Nogueira", "Rua Rangel Pestana, 320", "Brás", "São Paulo", "SP", "03010000", "11975678901", "56789012345", null, null, cursos.size() > 4 ? cursos.get(4) : null);
            Aluno a6 = new Aluno(null, "Camila Oliveira Santos", "Rua Voluntários da Pátria, 900", "Santana", "São Paulo", "SP", "02011000", "11976789012", "67890123456", null, null, cursos.size() > 5 ? cursos.get(5) : null);

            alunoRepository.save(a1);
            alunoRepository.save(a2);
            alunoRepository.save(a3);
            alunoRepository.save(a4);
            alunoRepository.save(a5);
            alunoRepository.save(a6);
        }
    }

    private void inicializarProdutos() {
        if (produtoRepository.count() == 0) {
            Produto p1 = new Produto();
            p1.setDescricaoProduto("Notebook Dell Inspiron 15 Core i7 16GB 512GB SSD");
            p1.setMarcaProduto("Dell");
            p1.setModeloProduto("Inspiron 15 3520");
            p1.setValorProduto(3899.90);
            produtoRepository.save(p1);

            Produto p2 = new Produto();
            p2.setDescricaoProduto("Monitor Gamer Samsung Odyssey 27 Polegadas Curvo 144Hz");
            p2.setMarcaProduto("Samsung");
            p2.setModeloProduto("Odyssey CRG50");
            p2.setValorProduto(1199.00);
            produtoRepository.save(p2);

            Produto p3 = new Produto();
            p3.setDescricaoProduto("Mouse Sem Fio Logitech MX Master 3S Bluetooth");
            p3.setMarcaProduto("Logitech");
            p3.setModeloProduto("MX Master 3S");
            p3.setValorProduto(549.90);
            produtoRepository.save(p3);

            Produto p4 = new Produto();
            p4.setDescricaoProduto("Teclado Mecânico Logitech G413 Carbon Retroiluminado");
            p4.setMarcaProduto("Logitech");
            p4.setModeloProduto("G413 SE");
            p4.setValorProduto(349.50);
            produtoRepository.save(p4);

            Produto p5 = new Produto();
            p5.setDescricaoProduto("Projetor Multimídia Epson PowerLite W49 WXGA 3800 Lumens");
            p5.setMarcaProduto("Epson");
            p5.setModeloProduto("PowerLite W49");
            p5.setValorProduto(2850.00);
            produtoRepository.save(p5);

            Produto p6 = new Produto();
            p6.setDescricaoProduto("Headset Profissional Dell Pro Stereo WH3022 USB");
            p6.setMarcaProduto("Dell");
            p6.setModeloProduto("WH3022");
            p6.setValorProduto(189.90);
            produtoRepository.save(p6);
        }
    }

    private void inicializarPedidos() {
        if (pedidoRepository.count() == 0) {
            List<Aluno> alunos = alunoRepository.findAll();
            List<Produto> produtos = produtoRepository.findAll();

            if (!alunos.isEmpty() && !produtos.isEmpty()) {
                criarPedido(alunos.get(0), LocalDate.now().minusDays(5), List.of(
                        criarItem(produtos.get(0), 1) // Notebook Dell
                ));

                criarPedido(alunos.get(Math.min(1, alunos.size() - 1)), LocalDate.now().minusDays(4), List.of(
                        criarItem(produtos.get(Math.min(1, produtos.size() - 1)), 1), // Monitor Samsung
                        criarItem(produtos.get(Math.min(2, produtos.size() - 1)), 1)  // Mouse Logitech
                ));

                criarPedido(alunos.get(Math.min(2, alunos.size() - 1)), LocalDate.now().minusDays(3), List.of(
                        criarItem(produtos.get(Math.min(3, produtos.size() - 1)), 1) // Teclado Logitech
                ));

                criarPedido(alunos.get(Math.min(3, alunos.size() - 1)), LocalDate.now().minusDays(2), List.of(
                        criarItem(produtos.get(Math.min(4, produtos.size() - 1)), 1) // Projetor Epson
                ));

                criarPedido(alunos.get(Math.min(4, alunos.size() - 1)), LocalDate.now().minusDays(1), List.of(
                        criarItem(produtos.get(Math.min(5, produtos.size() - 1)), 2) // 2x Headset Dell
                ));

                criarPedido(alunos.get(Math.min(5, alunos.size() - 1)), LocalDate.now(), List.of(
                        criarItem(produtos.get(Math.min(2, produtos.size() - 1)), 1), // Mouse Logitech
                        criarItem(produtos.get(Math.min(3, produtos.size() - 1)), 1)  // Teclado Logitech
                ));
            }
        }
    }

    private ItemDoPedido criarItem(Produto produto, int quantidade) {
        ItemDoPedido item = new ItemDoPedido();
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        item.setPreco(produto.getValorProduto());
        item.setSubtotal(produto.getValorProduto() * quantidade);
        return item;
    }

    private void criarPedido(Aluno aluno, LocalDate data, List<ItemDoPedido> itens) {
        Pedido pedido = new Pedido();
        pedido.setAluno(aluno);
        pedido.setDataPedido(data);
        pedido.setItens(new ArrayList<>());

        double total = 0.0;
        for (ItemDoPedido it : itens) {
            it.setPedido(pedido);
            pedido.getItens().add(it);
            total += it.getSubtotal();
        }
        pedido.setTotalPedido(total);
        pedidoRepository.save(pedido);
    }
}

