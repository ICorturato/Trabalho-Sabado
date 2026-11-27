package com.novosiga.novosiga.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.service.UsuarioService;

@ControllerAdvice
public class GlobalModelAttributes {

    @Autowired
    private UsuarioService usuarioService;

    @ModelAttribute
    public void addSecurityAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String login = auth.getName();
            Usuario usuario = usuarioService.findByLogin(login).orElse(null);
            model.addAttribute("usuarioLogado", usuario);
            model.addAttribute("isAutenticado", true);
            model.addAttribute("usernameLogado", login);
        } else {
            model.addAttribute("isAutenticado", false);
        }
    }
}
