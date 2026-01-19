package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.repository.AnuncioRepository; // Importante
import com.example.ItaimVende.service.AnuncioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // Importante
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/anuncios") // http://localhost:8083/anuncios
public class AnuncioController {

    @Autowired
    private AnuncioService service;

    @Autowired
    private AnuncioRepository repository; // Injetamos o repository para buscas específicas

    // Listar todos
    @GetMapping
    public List<Anuncio> listar() {
        return service.listarTudo();
    }

    // Criar novo anúncio
    @PostMapping
    public Anuncio criar(@RequestBody Anuncio anuncio) {
        return service.cadastrar(anuncio);
    }

    // --- MÉTODOS ADICIONADOS ---

    // 1. Buscar apenas anúncios de um usuário específico (Para a tela 'Meus Anúncios')
    @GetMapping("/meus/{usuarioId}")
    public List<Anuncio> listarPorUsuario(@PathVariable Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    // 2. Deletar um anúncio
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarAnuncio(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.ok("Deletado com sucesso!");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}