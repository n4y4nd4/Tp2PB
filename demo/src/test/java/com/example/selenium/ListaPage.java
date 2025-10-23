package com.example.selenium;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait; // Importação NECESSÁRIA

public class ListaPage {
    private final WebDriver driver;
    private final String url = "http://localhost:7000/produtos";

    // Mapeamento dos elementos (apenas para referência)
    private final By btnNovoProduto = By.id("btn-novo-produto");
    private final By produtoRowSelector = By.xpath("//tr[contains(@id, 'produto-row-')]");
    
    public ListaPage(WebDriver driver) {
        this.driver = driver;
    }

    public void navegar() {
        driver.get(url);
    }

    public void clicarNovoProduto() {
        driver.findElement(btnNovoProduto).click();
    }

    public int contarProdutosNaTabela() {
        return driver.findElements(produtoRowSelector).size();
    }

    // MÉTODO AJUSTADO: Espera Explícita de 15 segundos para o elemento aparecer
    private WebElement esperarLinhaDoProduto(int id) {
        // AUMENTADO PARA 15 SEGUNDOS: Último recurso de sincronização
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15)); 
        By locator = By.id("produto-row-" + id);
        
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            // Se o elemento não aparecer após 15 segundos, lança um erro claro
            throw new RuntimeException("Falha de Sincronização: Produto com id " + id + " não encontrado após espera explícita.");
        }
    }

    // Os métodos abaixo usam o esperarLinhaDoProduto(id)
    public void removerProduto(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        linha.findElement(By.className("btn-remover")).click();
        driver.switchTo().alert().accept();
    }

    public void clicarBotaoEditar(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        linha.findElement(By.className("btn-editar")).click();
    }

    public String getNomeDoProdutoNaLinha(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        return linha.findElement(By.className("produto-nome")).getText();
    }

    public String getPrecoDoProdutoNaLinha(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        return linha.findElement(By.className("produto-preco")).getText();
    }
}