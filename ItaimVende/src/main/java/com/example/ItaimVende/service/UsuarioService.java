package com.example.ItaimVende.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Usuario cadastrar(Usuario usuario) {
        // Converte para minúsculo antes de verificar ou salvar
        String emailNormalizado = usuario.getEmail().toLowerCase();

        if (repository.existsByEmail(emailNormalizado)) {
            throw new RuntimeException("Este email já está cadastrado!");
        }

        usuario.setEmail(emailNormalizado);

        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);

        return repository.save(usuario);
    }

    public Usuario login(String email, String senha) {
        // Converte o que o usuário digitou para minúsculo
        String emailNormalizado = email.toLowerCase();

        Usuario usuario = repository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new RuntimeException("Senha incorreta!");
        }

        return usuario;
    }
}