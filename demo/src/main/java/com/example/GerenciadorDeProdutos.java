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
        // DADOS DE TESTE REMOVIDOS PARA GARANTIR QUE OS TESTES SEJAM INDEPENDENTES
        // this.adicionar("Mouse Sem Fio", new BigDecimal("75.50"));
        // this.adicionar("Teclado Mecânico", new BigDecimal("320.00"));
    }

    // Comando: Adiciona e modifica o estado
    public Produto adicionar(String nome, BigDecimal preco) {
        Produto novoProduto = new Produto(proximoId++, nome, preco);
        produtos.add(novoProduto);
        return novoProduto;
    }

    // Consulta: Retorna o estado, sem modificar a lista interna
    public List<Produto> listarTodos() {
        return new ArrayList<>(produtos); 
    }

    // Consulta: Retorna o estado (Produto ou null)
    public Produto buscarPorId(int id) {
        return produtos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Comando: Atualiza (recriando o objeto, pois Produto é imutável)
    public Produto atualizar(int id, String novoNome, BigDecimal novoPreco) {
        Produto produtoExistente = buscarPorId(id);
        if (produtoExistente == null) {
            throw new IllegalArgumentException("Erro: Produto com ID " + id + " não encontrado.");
        }

        // Removendo o antigo e adicionando o novo (padrão de imutabilidade)
        remover(id);
        
        Produto produtoAtualizado = new Produto(id, novoNome, novoPreco);
        produtos.add(produtoAtualizado);
        
        return produtoAtualizado;
    }
    
    // Comando: Remove
    public boolean remover(int id) {
        Produto produtoParaRemover = buscarPorId(id);
        if (produtoParaRemover != null) {
            return produtos.remove(produtoParaRemover);
        }
        return false;
    }
}