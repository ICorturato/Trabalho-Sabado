package com.novosiga.novosiga.aluno.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.novosiga.novosiga.aluno.dto.AlunoCursoDTO;
import com.novosiga.novosiga.aluno.entity.Aluno;
import com.novosiga.novosiga.aluno.service.AlunoService;
import com.novosiga.novosiga.curso.entity.Curso;
import com.novosiga.novosiga.curso.service.CursoService;

@Controller
@RequestMapping("/alunos")
public class AlunoController {

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private CursoService cursoService;

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Aluno aluno, @RequestParam("foto") MultipartFile foto, RedirectAttributes redirectAttributes) {
        try {
            if (aluno.getNomeAluno() != null) {
                String nome = aluno.getNomeAluno().trim();
                aluno.setNomeAluno(nome.length() > 50 ? nome.substring(0, 50) : nome);
            }
            if (aluno.getEnderecoAluno() != null) {
                String end = aluno.getEnderecoAluno().trim();
                aluno.setEnderecoAluno(end.length() > 40 ? end.substring(0, 40) : end);
            }
            if (aluno.getBairroAluno() != null) {
                String bairro = aluno.getBairroAluno().trim();
                aluno.setBairroAluno(bairro.length() > 40 ? bairro.substring(0, 40) : bairro);
            }
            if (aluno.getCidadeAluno() != null) {
                String cidade = aluno.getCidadeAluno().trim();
                aluno.setCidadeAluno(cidade.length() > 30 ? cidade.substring(0, 30) : cidade);
            }
            if (aluno.getCpfAluno() != null) {
                String cpf = somenteNumeros(aluno.getCpfAluno());
                aluno.setCpfAluno(cpf.length() > 11 ? cpf.substring(0, 11) : cpf);
            }
            if (aluno.getCepAluno() != null) {
                String cep = somenteNumeros(aluno.getCepAluno());
                aluno.setCepAluno(cep.length() > 8 ? cep.substring(0, 8) : cep);
            }
            if (aluno.getTelefoneAluno() != null) {
                String tel = somenteNumeros(aluno.getTelefoneAluno());
                aluno.setTelefoneAluno(tel.length() > 11 ? tel.substring(0, 11) : tel);
            }
            if (aluno.getEstadoAluno() != null) {
                String estado = aluno.getEstadoAluno().trim().toUpperCase();
                aluno.setEstadoAluno(estado.length() > 2 ? estado.substring(0, 2) : estado);
            }

            if (aluno.getCurso() != null && (aluno.getCurso().getIdCurso() == null || aluno.getCurso().getIdCurso() <= 0)) {
                aluno.setCurso(null);
            }

            if (!foto.isEmpty()) {
                aluno.setFotoAluno(foto.getBytes());
                aluno.setTipoFoto(foto.getContentType());
            } else if (aluno.getIdAluno() != null) {
                Aluno alunoExistente = alunoService.findById(aluno.getIdAluno());
                if (alunoExistente != null) {
                    aluno.setFotoAluno(alunoExistente.getFotoAluno());
                    aluno.setTipoFoto(alunoExistente.getTipoFoto());
                }
            }
            alunoService.save(aluno);
            redirectAttributes.addFlashAttribute("sucesso", "Aluno salvo com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar aluno: " + e.getMessage());
        }
        return "redirect:/alunos/listar";
    }

    private String somenteNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        List<Aluno> alunos = alunoService.findAll();
        model.addAttribute("alunos", alunos);
        return "aluno/listarAlunos";
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("aluno", new Aluno());
        List<Curso> cursos = cursoService.findAll();
        model.addAttribute("cursos", cursos);
        return "aluno/formularioAluno";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Aluno aluno = alunoService.findById(id);
        if (aluno == null) {
            return "redirect:/alunos/listar";
        }
        model.addAttribute("aluno", aluno);
        List<Curso> cursos = cursoService.findAll();
        model.addAttribute("cursos", cursos);
        return "aluno/formularioAluno";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            alunoService.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Aluno excluído com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "O aluno não pode ser excluído por ter vínculos ativos no sistema.");
        }
        return "redirect:/alunos/listar";
    }

    @GetMapping("/foto/{id}")
    public ResponseEntity<byte[]> foto(@PathVariable Integer id) {
        Aluno aluno = alunoService.findById(id);
        if (aluno == null || aluno.getFotoAluno() == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = MediaType.IMAGE_JPEG;
        if (aluno.getTipoFoto() != null && !aluno.getTipoFoto().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(aluno.getTipoFoto());
            } catch (Exception ignored) {
            }
        }
        return ResponseEntity.ok()
            .contentType(mediaType)
            .body(aluno.getFotoAluno());
    }

    @GetMapping("/alunos-por-curso")
    public String listarAlunosPorCurso(Model model) {
        List<AlunoCursoDTO> alunos = alunoService.listarAlunosPorCurso();
        model.addAttribute("alunos", alunos);
        return "aluno/alunosPorCurso";
    }

}
