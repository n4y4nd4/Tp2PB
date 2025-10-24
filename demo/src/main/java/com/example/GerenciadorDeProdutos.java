package com.example;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorDeProdutos {

    private final List<Produto> produtos;
    private int proximoId;

    public GerenciadorDeProdutos() {
        this.produtos = new ArrayList<>();
        this.proximoId = 1;
      
    }

    public Produto adicionar(String nome, BigDecimal preco) {
        Produto novoProduto = new Produto(proximoId++, nome, preco);
        produtos.add(novoProduto);
        return novoProduto;
    }

    public List<Produto> listarTodos() {
        return new ArrayList<>(produtos); 
    }

    public Produto buscarPorId(int id) {
        return produtos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public Produto atualizar(int id, String novoNome, BigDecimal novoPreco) {
        Produto produtoExistente = buscarPorId(id);
        if (produtoExistente == null) {
            throw new IllegalArgumentException("Erro: Produto com ID " + id + " não encontrado.");
        }

        remover(id);
        
        Produto produtoAtualizado = new Produto(id, novoNome, novoPreco);
        produtos.add(produtoAtualizado);
        
        return produtoAtualizado;
    }
    
    public boolean remover(int id) {
        Produto produtoParaRemover = buscarPorId(id);
        if (produtoParaRemover != null) {
            return produtos.remove(produtoParaRemover);
        }
        return false;
    }
}