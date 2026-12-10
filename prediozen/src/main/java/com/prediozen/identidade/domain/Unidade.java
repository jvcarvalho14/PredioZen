package com.prediozen.identidade.domain;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "tb_unidade")
public class Unidade implements Serializable {
    public static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bloco;
    private String numero;

    protected Unidade(){}

    public Unidade(String bloco, String numero) {
        this.bloco = bloco;
        this.numero = numero;
    }

    public Long getId() {
        return id;
    }

    public String getBloco() {
        return bloco;
    }

    public String getNumero() {
        return numero;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Unidade unidade = (Unidade) o;
        return Objects.equals(bloco, unidade.bloco) && Objects.equals(numero, unidade.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bloco, numero);
    }
}
