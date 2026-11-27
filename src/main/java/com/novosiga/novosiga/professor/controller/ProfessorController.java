package com.novosiga.novosiga.professor.controller;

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

import com.novosiga.novosiga.professor.entity.Professor;
import com.novosiga.novosiga.professor.service.ProfessorService;

@Controller
@RequestMapping("/professores")
public class ProfessorController {

    @Autowired
    private ProfessorService professorService;

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Professor professor, RedirectAttributes redirectAttributes) {
        try {
            if (professor.getNomeProfessor() != null) {
                String nome = professor.getNomeProfessor().trim();
                professor.setNomeProfessor(nome.length() > 50 ? nome.substring(0, 50) : nome);
            }
            if (professor.getEnderecoProfessor() != null) {
                String end = professor.getEnderecoProfessor().trim();
                professor.setEnderecoProfessor(end.length() > 40 ? end.substring(0, 40) : end);
            }
            if (professor.getGraduacaoProfessor() != null) {
                String grad = professor.getGraduacaoProfessor().trim();
                professor.setGraduacaoProfessor(grad.length() > 50 ? grad.substring(0, 50) : grad);
            }
            if (professor.getRgProfessor() != null) {
                String rg = professor.getRgProfessor().trim();
                professor.setRgProfessor(rg.length() > 20 ? rg.substring(0, 20) : rg);
            }
            if (professor.getCpfProfessor() != null) {
                String cpf = somenteNumeros(professor.getCpfProfessor());
                professor.setCpfProfessor(cpf.length() > 11 ? cpf.substring(0, 11) : cpf);
            }
            if (professor.getTelefoneProfessor() != null) {
                String tel = somenteNumeros(professor.getTelefoneProfessor());
                professor.setTelefoneProfessor(tel.length() > 11 ? tel.substring(0, 11) : tel);
            }
            professorService.save(professor);
            redirectAttributes.addFlashAttribute("sucesso", "Professor salvo com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar professor: " + e.getMessage());
        }
        return "redirect:/professores/listar";
    }

    private String somenteNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        List<Professor> professores = professorService.findAll();
        model.addAttribute("professores", professores);
        return "professor/listarProfessores";
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("professor", new Professor());
        return "professor/formularioProfessor";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Professor professor = professorService.findById(id);
        if (professor == null) {
            return "redirect:/professores/listar";
        }
        model.addAttribute("professor", professor);
        return "professor/formularioProfessor";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            professorService.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Professor excluído com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "O professor não pode ser excluído por ter vínculos ativos no sistema.");
        }
        return "redirect:/professores/listar";
    }

}
