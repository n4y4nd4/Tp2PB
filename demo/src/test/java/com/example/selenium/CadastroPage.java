package com.example.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CadastroPage {
    private final WebDriver driver;

    // Mapeamento dos elementos
    private final By inputNome = By.id("nome");
    private final By inputPreco = By.id("preco");
    private final By btnSalvar = By.id("btn-salvar");

    public CadastroPage(WebDriver driver) {
        this.driver = driver;
    }
    
    // Método para preencher e cadastrar (Requisito 2: Interação com formulário)
    public void cadastrarProduto(String nome, String preco) {
        driver.findElement(inputNome).sendKeys(nome);
        driver.findElement(inputPreco).sendKeys(preco);
        driver.findElement(btnSalvar).click();
    }
    
    public String getMensagemDeErro() {
        // Tenta buscar a mensagem de erro do corpo, caso o cadastro falhe
        return driver.findElement(By.tagName("body")).getText();
    }
}
