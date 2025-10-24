package com.example.controller;

import java.math.BigDecimal;
import java.util.Map;

import com.example.GerenciadorDeProdutos;
import com.example.Produto;

import io.javalin.http.Context;

public class ProdutoController {

    private final GerenciadorDeProdutos service;
    
    public ProdutoController(GerenciadorDeProdutos service) {
        this.service = service;
    }

    public void listar(Context ctx) {
        ctx.render("produtos/lista.html", Map.of("produtos", service.listarTodos())); 
    }
    
    public void exibirFormularioCadastro(Context ctx) {
        ctx.render("produtos/cadastro.html", Map.of("titulo", "Novo Produto"));
    }

    public void exibirFormularioEdicao(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Produto produto = service.buscarPorId(id);
        if (produto != null) {
             ctx.render("produtos/edicao.html", Map.of("produto", produto, "titulo", "Editar Produto"));
        } else {
             ctx.status(404).render("erro.html", Map.of("mensagem", "Produto não encontrado para edição."));
        }
    }

    public void cadastrar(Context ctx) {
        try {
            String nome = ctx.formParam("nome");
            BigDecimal preco = new BigDecimal(ctx.formParam("preco").replace(",", ".")); 

            service.adicionar(nome, preco);
            ctx.redirect("/produtos");
            
        } catch (Exception e) { 
            ctx.status(400).render("erro.html", Map.of("mensagem", "Erro ao cadastrar: " + e.getMessage()));
        }
    }
    
    public void atualizar(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.formParam("id"));
            String nome = ctx.formParam("nome");
            BigDecimal preco = new BigDecimal(ctx.formParam("preco").replace(",", ".")); 

            service.atualizar(id, nome, preco);
            ctx.redirect("/produtos");
            
        } catch (Exception e) {
             ctx.status(400).render("erro.html", Map.of("mensagem", "Erro ao atualizar: " + e.getMessage()));
        }
    }
    
    public void deletar(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.formParam("id")); 
            if (service.remover(id)) {
                ctx.redirect("/produtos");
            } else {
                ctx.status(404).render("erro.html", Map.of("mensagem", "Produto não encontrado para remoção."));
            }
        } catch (NumberFormatException e) {
             ctx.status(400).render("erro.html", Map.of("mensagem", "ID inválido."));
        }
    }
}
