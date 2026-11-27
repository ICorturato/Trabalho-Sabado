package com.novosiga.novosiga.disciplina.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.curso.service.CursoService;
import com.novosiga.novosiga.disciplina.entity.Disciplina;
import com.novosiga.novosiga.disciplina.service.DisciplinaService;
import com.novosiga.novosiga.professor.entity.Professor;
import com.novosiga.novosiga.professor.service.ProfessorService;

@Controller
@RequestMapping("/disciplinas")
public class DisciplinaController {

    @Autowired
    private DisciplinaService disciplinaService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private ProfessorService professorService;

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Disciplina disciplina, RedirectAttributes redirectAttributes) {
        try {
            if (disciplina.getNomeDisciplina() != null) {
                String nome = disciplina.getNomeDisciplina().trim();
                disciplina.setNomeDisciplina(nome.length() > 50 ? nome.substring(0, 50) : nome);
            }
            if (disciplina.getSiglaDisciplina() != null) {
                String sigla = disciplina.getSiglaDisciplina().trim().toUpperCase();
                disciplina.setSiglaDisciplina(sigla.length() > 10 ? sigla.substring(0, 10) : sigla);
            }
            if (disciplina.getCurso() != null && (disciplina.getCurso().getIdCurso() == null || disciplina.getCurso().getIdCurso() <= 0)) {
                disciplina.setCurso(null);
            }
            if (disciplina.getProfessor() != null && (disciplina.getProfessor().getIdProfessor() == null || disciplina.getProfessor().getIdProfessor() <= 0)) {
                disciplina.setProfessor(null);
            }

            disciplinaService.save(disciplina);
            redirectAttributes.addFlashAttribute("sucesso", "Disciplina salva com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar disciplina: " + e.getMessage());
        }
        return "redirect:/disciplinas/listar";
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        List<Disciplina> disciplinas = disciplinaService.findAll();
        model.addAttribute("disciplinas", disciplinas);
        return "disciplina/listarDisciplinas";
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("disciplina", new Disciplina());
        carregarOpcoes(model);
        return "disciplina/formularioDisciplina";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Disciplina disciplina = disciplinaService.findById(id);
        if (disciplina == null) {
            return "redirect:/disciplinas/listar";
        }
        model.addAttribute("disciplina", disciplina);
        carregarOpcoes(model);
        return "disciplina/formularioDisciplina";
    }

    private void carregarOpcoes(Model model) {
        List<Curso> cursos = cursoService.findAll();
        List<Professor> professores = professorService.findAll();
        model.addAttribute("cursos", cursos);
        model.addAttribute("professores", professores);
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            disciplinaService.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Disciplina excluída com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "A disciplina não pode ser excluída por ter vínculos ativos no sistema.");
        }
        return "redirect:/disciplinas/listar";
    }

}
