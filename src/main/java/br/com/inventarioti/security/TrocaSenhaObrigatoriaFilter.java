package br.com.inventarioti.security;

import br.com.inventarioti.model.Usuario;
import br.com.inventarioti.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class TrocaSenhaObrigatoriaFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    public TrocaSenhaObrigatoriaFilter(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String caminho = request.getServletPath();

        return caminho.equals("/login")
                || caminho.equals("/logout")
                || caminho.equals("/trocar-senha")
                || caminho.equals("/error")
                || caminho.equals("/favicon.ico")
                || caminho.startsWith("/css/")
                || caminho.startsWith("/js/")
                || caminho.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            filterChain.doFilter(request, response);
            return;
        }

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElse(null);

        if (usuario != null && usuario.isTrocaSenhaObrigatoria()) {
            if ("GET".equalsIgnoreCase(request.getMethod())
                    || "HEAD".equalsIgnoreCase(request.getMethod())) {
                response.sendRedirect(
                        request.getContextPath() + "/trocar-senha"
                );
            } else {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "É obrigatório trocar a senha antes de continuar."
                );
            }
            return;
        }

        filterChain.doFilter(request, response);
    }
}
