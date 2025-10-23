package com.example.selenium;

import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.example.GerenciadorDeProdutos; // Importação NECESSÁRIA

import io.github.bonigarcia.wdm.WebDriverManager;

// Requisito 3: Integração com JUnit e POM
public class ProdutoWebTest {

    private static WebDriver driver;
    private GerenciadorDeProdutos service; // O service DEVE ser inicializado no @BeforeEach
    private ListaPage listaPage;
    private CadastroPage cadastroPage;
    private EdicaoPage edicaoPage;

    // O ID 1 será o ID do produto criado no início de CADA teste
    private static final int PRODUTO_TESTE_ID = 1; 

    @BeforeAll
    static void setUpAll() {
        WebDriverManager.chromedriver().setup(); 
        driver = new ChromeDriver();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
    }

    @BeforeEach
    void setUp() {
        // 1. Instanciar o Service (RESET de dados para cada teste)
        service = new GerenciadorDeProdutos(); 

        // Aumentar a espera implícita para 5 segundos
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5)); 
        
        listaPage = new ListaPage(driver);
        cadastroPage = new CadastroPage(driver);
        edicaoPage = new EdicaoPage(driver);
    }
    
    @Test
    void testFluxoCompletoDeCadastro() { // Requisito 2: Fluxo completo (Cadastro)
        listaPage.navegar();
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        listaPage.clicarNovoProduto();
        cadastroPage.cadastrarProduto("Teclado Sem Fio (Novo)", "850.50");
        
        // PAUSA FIXA: 2000ms após o POST/Redirecionamento
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        // Verifica o aumento da lista
        assertEquals(produtosIniciais + 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido adicionado.");
    }
    
    @Test
    void testCadastroComDadosInvalidos() { // Requisito 4: Testes negativos
        listaPage.navegar();
        listaPage.clicarNovoProduto();
    
        cadastroPage.cadastrarProduto("", "100.00"); 
        
        // PAUSA FIXA: 500ms para renderizar a página de erro
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
    
        String mensagem = edicaoPage.getMensagemDeErro(); 
        assertTrue(mensagem.contains("Nome do produto não pode ser vazio."), 
                   "Deve exibir a mensagem de erro do Model.");
    }
    
    @Test
    void testFluxoCompletoDeEdicao() { // Requisito 2: Fluxo completo (Edição)
        
        // *** ARRANGE (CRÍTICO): Cria o produto no Service (ID 1) ***
        service.adicionar("Produto Temp Editavel", new java.math.BigDecimal("100.00")); 
        
        listaPage.navegar(); // ABRIMOS A PÁGINA DE LISTA PARA VER O PRODUTO!
        
        // PAUSA CRÍTICA: 2000ms - Garante que o DOM carregue o produto #produto-row-1
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 

        // 1. Ação: Clica no botão de Edição para o produto inicial (ID 1)
        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID); 
        
        // 2. Preenche e Atualiza
        edicaoPage.atualizarProduto("Mouse Sem Fio 2.0 (Editado)", "99.99"); 
        
        // PAUSA FIXA: Dá tempo para o redirecionamento
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        // 3. Asserção
        listaPage.navegar(); // Volta para a lista
        String nomeAtualizado = listaPage.getNomeDoProdutoNaLinha(PRODUTO_TESTE_ID);
        String precoAtualizado = listaPage.getPrecoDoProdutoNaLinha(PRODUTO_TESTE_ID);
    
        assertEquals("Mouse Sem Fio 2.0 (Editado)", nomeAtualizado, "O nome deve ser atualizado.");
        assertEquals("99,99", precoAtualizado, "O preço deve ser atualizado e formatado.");
    }
    
    @Test
    void testEdicaoComPrecoInvalido() { // Requisito 4: Testes negativos
        
        // *** ARRANGE (CRÍTICO): Cria o produto a ser editado (ID 1) ***
        service.adicionar("Produto Base para Erro", new java.math.BigDecimal("10.00"));
        listaPage.navegar(); 
        
        // PAUSA CRÍTICA: 2000ms - Garante que a linha ID 1 está no DOM antes de procurar
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        // 1. Navega e clica em editar
        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID);
        
        // 2. Tenta atualizar com preço negativo (USA EdicaoPage)
        edicaoPage.atualizarProduto("Produto Negativo", "-50.00"); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        // 3. Asserção (Testa a mensagem no corpo do erro)
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Preço não pode ser nulo, negativo ou zero."), 
                   "Deve exibir a mensagem de erro de validação.");
    }

    @Test
    void testZ_RemocaoDeProduto() { // Requisito 2: Fluxo completo (Exclusão)
        
        // *** ARRANGE (CRÍTICO): Cria o produto a ser removido (ID 1) ***
        service.adicionar("Produto a Remover", new java.math.BigDecimal("1.00"));
        listaPage.navegar(); 
        
        // PAUSA CRÍTICA: 2000ms - Garante que a linha ID 1 está no DOM antes de procurar
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        // Tenta remover o produto com ID 1
        listaPage.removerProduto(PRODUTO_TESTE_ID); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        // Asserção
        assertEquals(produtosIniciais - 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido removido.");
    }
    
    @AfterAll
    static void tearDownAll() {
        if (driver != null) {
            driver.quit(); 
        }
    }
}