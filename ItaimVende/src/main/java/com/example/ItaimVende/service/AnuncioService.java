package com.example.ItaimVende.service;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.repository.AnuncioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnuncioService {

    @Autowired
    private AnuncioRepository repository;

    // Listar tudo o que tem no banco
    public List<Anuncio> listarTudo() {
        return repository.findAll();
    }

    // Salvar um novo anúncio
    public Anuncio cadastrar(Anuncio anuncio) {
        return repository.save(anuncio);
    }
}