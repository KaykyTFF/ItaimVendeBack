package com.example.ItaimVende.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "anuncio")
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    private String titulo;
    private String descricao;
    private Double preco;
    private String categoria;
    private String tipo;
    private String bairro;
    private String cidade;
    private String estado;
    private String contato;

    private Boolean ativo = true;

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

    // Relacionamento com as imagens
    @OneToMany(mappedBy = "anuncio", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ImagemAnuncio> imagens = new ArrayList<>();

    public Anuncio() {}

    // --- MÉTODOS AUXILIARES ---

    // Método para adicionar imagem manualmente
    public void adicionarImagem(String base64, boolean principal) {
        // Usa o construtor novo da ImagemAnuncio
        ImagemAnuncio img = new ImagemAnuncio(base64, principal, this);
        this.imagens.add(img);
    }

    // --- GETTERS E SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }

    public List<ImagemAnuncio> getImagens() { return imagens; }

    // --- CORREÇÃO CRÍTICA AQUI ---
    // Este Setter garante que o ID do anúncio seja gravado na tabela de imagens
    public void setImagens(List<ImagemAnuncio> imagens) {
        this.imagens = imagens;
        if (imagens != null) {
            for (ImagemAnuncio img : imagens) {
                img.setAnuncio(this); // AVISA A IMAGEM QUEM É O Dono
            }
        }
    }
}