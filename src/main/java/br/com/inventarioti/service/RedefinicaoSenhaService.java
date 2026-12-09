package br.com.inventarioti.service;

import br.com.inventarioti.model.Usuario;
import br.com.inventarioti.repository.UsuarioRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RedefinicaoSenhaService {

    private static final Logger logger =
            LoggerFactory.getLogger(RedefinicaoSenhaService.class);

    private static final String SENHA_TEMPORARIA = "12345678";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RedefinicaoSenhaService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void redefinir(Long usuarioId, String administradorEmail) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException("ID de usuário inválido.");
        }

        if (administradorEmail == null || administradorEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Não foi possível identificar o administrador."
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuário não encontrado."
                ));

        usuario.setSenhaHash(
                passwordEncoder.encode(SENHA_TEMPORARIA)
        );

        usuario.setTrocaSenhaObrigatoria(true);

        usuario.setTentativasFalhas(0);
        usuario.setBloqueadoAte(null);

        usuarioRepository.save(usuario);

        logger.warn(
                "REDEFINICAO DE SENHA: administrador={} usuarioId={} usuarioEmail={}",
                administradorEmail,
                usuario.getId(),
                usuario.getEmail()
        );
    }
}
