package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Produto {

    private final int id;
    private final String nome;
    private final BigDecimal preco;

    public Produto(int id, String nome, BigDecimal preco) {
        if (id < 0) {
             throw new IllegalArgumentException("ID não pode ser negativo.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do produto não pode ser vazio.");
        }
        
        // CORREÇÃO: Deve ser menor ou igual a ZERO (<= 0)
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) { 
            throw new IllegalArgumentException("Preço não pode ser nulo, negativo ou zero.");
        }

        this.id = id;
        this.nome = nome;
        this.preco = preco.setScale(2, RoundingMode.HALF_UP); 
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
    
    @Override
    public String toString() {
        return "ID: " + id + " | Nome: " + nome + " | Preço: R$" + preco;
    }
}