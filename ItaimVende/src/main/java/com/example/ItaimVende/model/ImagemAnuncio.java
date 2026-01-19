package com.example.ItaimVende.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "imagens_anuncio")
public class ImagemAnuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("foto_base64")
    @Column(name = "foto_base64", columnDefinition = "TEXT", nullable = false)
    private String fotoBase64;

    @JsonProperty("e_principal")
    @Column(name = "e_principal")
    private boolean principal;

    @ManyToOne
    @JoinColumn(name = "anuncio_id")
    @JsonBackReference
    private Anuncio anuncio;

    // --- CONSTRUTORES ---
    public ImagemAnuncio() {}


    public ImagemAnuncio(String fotoBase64, boolean principal, Anuncio anuncio) {
        this.fotoBase64 = fotoBase64;
        this.principal = principal;
        this.anuncio = anuncio;
    }

    // --- GETTERS E SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }

    public boolean isPrincipal() { return principal; }
    public void setPrincipal(boolean principal) { this.principal = principal; }

    public Anuncio getAnuncio() { return anuncio; }
    public void setAnuncio(Anuncio anuncio) { this.anuncio = anuncio; }
}