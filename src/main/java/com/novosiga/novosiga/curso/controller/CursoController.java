package com.novosiga.novosiga.curso.controller;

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

@Controller
@RequestMapping("/cursos")
public class CursoController {

    @Autowired
    private CursoService cursoService;

    @GetMapping("/listar")
    public String listar(Model model) {
        List<Curso> cursos = cursoService.findAll();
        model.addAttribute("cursos", cursos);
        return "curso/listarCursos";
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("curso", new Curso());
        return "curso/formularioCurso";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Curso curso, RedirectAttributes redirectAttributes) {
        try {
            if (curso.getNomeCurso() != null) {
                String nome = curso.getNomeCurso().trim();
                curso.setNomeCurso(nome.length() > 50 ? nome.substring(0, 50) : nome);
            }
            if (curso.getDescricaoCurso() != null) {
                String desc = curso.getDescricaoCurso().trim();
                curso.setDescricaoCurso(desc.length() > 100 ? desc.substring(0, 100) : desc);
            }
            cursoService.save(curso);
            redirectAttributes.addFlashAttribute("sucesso", "Curso salvo com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar curso: " + e.getMessage());
        }
        return "redirect:/cursos/listar";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Curso curso = cursoService.findById(id);
        if (curso == null) {
            return "redirect:/cursos/listar";
        }
        model.addAttribute("curso", curso);
        return "curso/formularioCurso";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            cursoService.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Curso excluído com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "O curso não pode ser excluído por ter vínculos ativos no sistema.");
        }
        return "redirect:/cursos/listar";
    }
}
