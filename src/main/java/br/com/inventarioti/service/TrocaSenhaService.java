package br.com.inventarioti.service;

import br.com.inventarioti.model.Usuario;
import br.com.inventarioti.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TrocaSenhaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public TrocaSenhaService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void trocarSenha(String email, String novaSenha) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Usuário não identificado.");
        }

        if (novaSenha == null
                || novaSenha.length() < 12
                || novaSenha.length() > 72) {
            throw new IllegalArgumentException(
                    "A senha deve ter entre 12 e 72 caracteres."
            );
        }

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        if (!usuario.isTrocaSenhaObrigatoria()) {
            throw new IllegalArgumentException(
                    "Não há troca de senha pendente para este usuário."
            );
        }

        usuario.setSenhaHash(passwordEncoder.encode(novaSenha));
        usuario.setTrocaSenhaObrigatoria(false);

        usuarioRepository.save(usuario);
    }
}
