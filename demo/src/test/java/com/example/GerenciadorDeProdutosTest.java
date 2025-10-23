package com.example;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GerenciadorDeProdutosTest {

    private GerenciadorDeProdutos gerenciador;
    
    // O @BeforeEach garante que o GerenciadorDeProdutos é resetado para cada teste.
    @BeforeEach
    void setUp() {
        gerenciador = new GerenciadorDeProdutos(); 
    }

    @Test
    void testAdicionarProduto() {
        // A lista deve começar vazia (0 produtos)
        int tamanhoInicial = gerenciador.listarTodos().size(); 
        
        gerenciador.adicionar("Mousepad", new BigDecimal("50.00"));
        
        // Verifica se o tamanho agora é 1.
        assertEquals(tamanhoInicial + 1, gerenciador.listarTodos().size(), 
                     "O produto deve ter sido adicionado e o tamanho da lista deve ser 1.");
    }
    
    @Test
    void testAdicionarProdutoComValoresInvalidos() {
        // 1. Nome vazio
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("", new BigDecimal("10.00")),
            "Deve lançar exceção para nome vazio."
        );
        
        // 2. Preço negativo
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("Cabo USB", new BigDecimal("-1.00")),
            "Deve lançar exceção para preço negativo."
        );
        
        // 3. Preço zero (CORRIGIDO: Agora falha corretamente devido à lógica <= 0)
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("Cabo USB", new BigDecimal("0.00")),
            "Deve lançar exceção para preço zero."
        );
    }
    
    @Test
    void testBuscarProdutoInexistente() {
        assertNull(gerenciador.buscarPorId(999), "Buscar por ID inexistente deve retornar null.");
    }

    @Test
    void testAtualizarProdutoExistente() {
        // ARRANGE: Cria um produto (ID 1)
        gerenciador.adicionar("Fone de Ouvido", new BigDecimal("150.00")); 
        final int ID_DO_TESTE = 1;

        // ACT: Atualiza o produto
        gerenciador.atualizar(ID_DO_TESTE, "Fone Atualizado", new BigDecimal("199.90"));
        Produto buscado = gerenciador.buscarPorId(ID_DO_TESTE);

        // ASSERT
        assertNotNull(buscado, "O produto atualizado deve ser encontrado.");
        assertEquals("Fone Atualizado", buscado.getNome(), "O nome deve ser atualizado.");
    }

    @Test
    void testAtualizarProdutoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.atualizar(999, "Inexistente", new BigDecimal("10.00")),
            "Atualizar produto inexistente deve lançar exceção."
        );
    }

    @Test
    void testRemoverProdutoExistente() {
        // ARRANGE: Cria um produto (ID 1)
        gerenciador.adicionar("Teclado", new BigDecimal("300.00")); 
        final int ID_DO_TESTE = 1;

        // ACT & ASSERT
        assertTrue(gerenciador.remover(ID_DO_TESTE), "Remover produto existente deve retornar true.");
        assertNull(gerenciador.buscarPorId(ID_DO_TESTE), "O produto não deve mais ser encontrado após a remoção.");
    }

    @Test
    void testRemoverProdutoInexistente() {
        assertFalse(gerenciador.remover(999), "Remover produto inexistente deve retornar false.");
    }
    
    @Test
    void testIntegridadeDaLista() {
        // ARRANGE: Cria um produto (ID 1)
        gerenciador.adicionar("Monitor", new BigDecimal("1200.00")); 
        final int ID_DO_TESTE = 1;

        // ACT: Pega a lista, remove o item da *cópia*
        List<Produto> listaExterna = gerenciador.listarTodos();
        listaExterna.removeIf(p -> p.getId() == ID_DO_TESTE);

        // ASSERT: Verifica se a lista interna (Gerenciador) permanece inalterada (tamanho 1).
        assertEquals(1, gerenciador.listarTodos().size(), 
                     "A lista interna do Gerenciador não deve ser alterada (o produto deve permanecer).");
    }
}