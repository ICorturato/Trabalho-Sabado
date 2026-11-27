package com.novosiga.novosiga.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.service.UsuarioService;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/login")
    public String login() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastroForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        model.addAttribute("usuario", new Usuario());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(
            @ModelAttribute Usuario usuario,
            @RequestParam(name = "confirmarSenha", required = false) String confirmarSenha,
            Model model) {

        if (usuario.getNomeUsuario() == null || usuario.getNomeUsuario().trim().isBlank()) {
            model.addAttribute("erro", "Por favor, informe seu nome completo.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        if (usuario.getCpfUsuario() == null || usuario.getCpfUsuario().trim().isBlank()) {
            model.addAttribute("erro", "Por favor, informe seu CPF.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        String cpfLimpo = usuario.getCpfUsuario().replaceAll("\\D", "");
        if (cpfLimpo.length() != 11) {
            model.addAttribute("erro", "O CPF deve conter exatamente 11 dígitos numéricos.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }
        usuario.setCpfUsuario(cpfLimpo);

        if (usuario.getLoginUsuario() == null || usuario.getLoginUsuario().trim().isBlank()) {
            model.addAttribute("erro", "Por favor, defina um nome de usuário (login).");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        String loginNormalizado = usuario.getLoginUsuario().trim().toLowerCase();
        usuario.setLoginUsuario(loginNormalizado);

        if (usuarioService.existsByLogin(loginNormalizado)) {
            model.addAttribute("erro", "O login '" + loginNormalizado + "' já está em uso por outro usuário.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        if (usuarioService.existsByCpf(cpfLimpo)) {
            model.addAttribute("erro", "Já existe um usuário cadastrado com este CPF.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        if (usuario.getSenhaUsuario() == null || usuario.getSenhaUsuario().length() < 4) {
            model.addAttribute("erro", "A senha deve ter no mínimo 4 caracteres.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        if (!usuario.getSenhaUsuario().equals(confirmarSenha)) {
            model.addAttribute("erro", "A senha e a confirmação de senha não coincidem.");
            model.addAttribute("usuario", usuario);
            return "cadastro";
        }

        usuario.setRole("ROLE_USER");
        usuarioService.save(usuario);

        return "redirect:/login?cadastrado=true";
    }
}
