package br.com.inventarioti.controller;

import br.com.inventarioti.service.TrocaSenhaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TrocaSenhaController {

    private final TrocaSenhaService trocaSenhaService;

    public TrocaSenhaController(TrocaSenhaService trocaSenhaService) {
        this.trocaSenhaService = trocaSenhaService;
    }

    @GetMapping("/trocar-senha")
    public String exibirTela() {
        return "trocar-senha";
    }

    @PostMapping("/trocar-senha")
    public String trocarSenha(
            @RequestParam String novaSenha,
            @RequestParam String confirmarSenha,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (authentication == null || authentication.getName() == null) {
            return "redirect:/login";
        }

        if (novaSenha == null || !novaSenha.equals(confirmarSenha)) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    "A nova senha e a confirmação não são iguais."
            );
            return "redirect:/trocar-senha";
        }

        try {
            trocaSenhaService.trocarSenha(
                    authentication.getName(),
                    novaSenha
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Senha alterada com sucesso. Seu acesso foi liberado."
            );

            return "redirect:/";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/trocar-senha";
        }
    }
}
