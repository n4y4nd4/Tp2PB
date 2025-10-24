package com.example.selenium;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import com.example.GerenciadorDeProdutos;

import io.github.bonigarcia.wdm.WebDriverManager;


public class ProdutoWebTest {

    private static WebDriver driver;
    private GerenciadorDeProdutos service;
    private ListaPage listaPage;
    private CadastroPage cadastroPage;
    private EdicaoPage edicaoPage;

    private static final int PRODUTO_TESTE_ID = 1; 

    @BeforeAll
    static void setUpAll() {
        WebDriverManager.chromedriver().setup(); 
        driver = new ChromeDriver();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
    }

    @BeforeEach
    void setUp() {
        service = new GerenciadorDeProdutos(); 

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5)); 
        
        listaPage = new ListaPage(driver);
        cadastroPage = new CadastroPage(driver);
        edicaoPage = new EdicaoPage(driver);
    }
    
    @Test
    void testFluxoCompletoDeCadastro() { 
        listaPage.navegar();
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        listaPage.clicarNovoProduto();
        cadastroPage.cadastrarProduto("Teclado Sem Fio (Novo)", "850.50");
        
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
        
        assertEquals(produtosIniciais + 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido adicionado.");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"-10.00", "0.00", "-0.01"}) 
    void testC_CadastroComPrecosInvalidosParametrizado(String precoInvalido) { 
        listaPage.navegar();
        listaPage.clicarNovoProduto();
        
        cadastroPage.cadastrarProduto("Produto Param", precoInvalido); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Preço não pode ser nulo, negativo ou zero."), 
                   "Falha ao validar preço '" + precoInvalido + "': Não exibiu a mensagem de erro esperada.");
    }
    
    @Test
    void testCadastroComDadosInvalidos() { 
        listaPage.navegar();
        listaPage.clicarNovoProduto();
    
        cadastroPage.cadastrarProduto("", "100.00"); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
    
        String mensagem = edicaoPage.getMensagemDeErro(); 
        assertTrue(mensagem.contains("Nome do produto não pode ser vazio."), 
                   "Deve exibir a mensagem de erro do Model.");
    }
    
    @Test
    void testFluxoCompletoDeEdicao() {
        
        service.adicionar("Produto Temp Editavel", new java.math.BigDecimal("100.00")); 
        
        listaPage.navegar(); 
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 

        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID); 
        
        edicaoPage.atualizarProduto("Mouse Sem Fio 2.0 (Editado)", "99.99"); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        listaPage.navegar(); 
        String nomeAtualizado = listaPage.getNomeDoProdutoNaLinha(PRODUTO_TESTE_ID);
        String precoAtualizado = listaPage.getPrecoDoProdutoNaLinha(PRODUTO_TESTE_ID);
    
        assertEquals("Mouse Sem Fio 2.0 (Editado)", nomeAtualizado, "O nome deve ser atualizado.");
        assertEquals("99,99", precoAtualizado, "O preço deve ser atualizado e formatado.");
    }
    
    @Test
    void testEdicaoComPrecoInvalido() { 
        
        service.adicionar("Produto Base para Erro", new java.math.BigDecimal("10.00"));
        listaPage.navegar(); 
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID);
        
        edicaoPage.atualizarProduto("Produto Negativo", "-50.00"); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Preço não pode ser nulo, negativo ou zero."), 
                   "Deve exibir a mensagem de erro de validação.");
    }

    @Test
    void testZ_RemocaoDeProduto() {

        service.adicionar("Produto a Remover", new java.math.BigDecimal("1.00"));
        listaPage.navegar(); 
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        listaPage.removerProduto(PRODUTO_TESTE_ID); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        assertEquals(produtosIniciais - 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido removido.");
    }
    
    @AfterAll
    static void tearDownAll() {
        if (driver != null) {
            driver.quit(); 
        }
    }
}