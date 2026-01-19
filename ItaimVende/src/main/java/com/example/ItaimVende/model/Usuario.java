package com.example.ItaimVende.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- SEÇÃO 1: DADOS PESSOAIS ---
    private String nome;
    private LocalDate dataNascimento;
    @Column(unique = true)
    private String cpf;
    private String cidade;
    private String bairro;
    private String telefone;

    // --- SEÇÃO 2: DADOS DA CONTA ---
    @Column(unique = true)
    private String username;
    @Column(unique = true)
    private String email;
    private String senha;

    // --- NOVO CAMPO: FOTO DE PERFIL ---
    // @Lob avisa ao banco que é um objeto grande (Large Object)
    // columnDefinition = "LONGTEXT" garante que o MySQL suporte strings de até 4GB (Base64 é grande)
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String fotoPerfil;

    // --- CONTROLE ---
    private boolean ativo = false;
    private String tokenVerificacao;
    private String tokenRedefinicaoSenha;
    private LocalDateTime tokenExpiracao;

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

    public Usuario() {}

    // --- GETTERS E SETTERS ---

    // Getter e Setter da Foto (ADICIONE ISTO)
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }

    // Demais Getters e Setters (Mantidos iguais)
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public String getTokenVerificacao() { return tokenVerificacao; }
    public void setTokenVerificacao(String tokenVerificacao) { this.tokenVerificacao = tokenVerificacao; }
    public String getTokenRedefinicaoSenha() { return tokenRedefinicaoSenha; }
    public void setTokenRedefinicaoSenha(String tokenRedefinicaoSenha) { this.tokenRedefinicaoSenha = tokenRedefinicaoSenha; }
    public LocalDateTime getTokenExpiracao() { return tokenExpiracao; }
    public void setTokenExpiracao(LocalDateTime tokenExpiracao) { this.tokenExpiracao = tokenExpiracao; }
}