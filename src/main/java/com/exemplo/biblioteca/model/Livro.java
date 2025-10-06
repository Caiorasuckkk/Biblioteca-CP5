package com.exemplo.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Livro {

    public enum Status { DISPONIVEL, EMPRESTADO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Título não pode ser vazio.")
    private String titulo;

    @NotBlank(message = "Autor não pode ser vazio.")
    private String autor;

    private Integer anoPublicacao;

    @Enumerated(EnumType.STRING)
    private Status status = Status.DISPONIVEL;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public Integer getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(Integer anoPublicacao) { this.anoPublicacao = anoPublicacao; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
