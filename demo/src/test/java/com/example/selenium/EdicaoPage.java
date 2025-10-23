package com.example.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Classe Page Object Model específica para a tela de Edição
public class EdicaoPage {
    private final WebDriver driver;
    
    // Mapeamento dos IDs da página edicao.html
    private final By inputNome = By.id("nome");
    private final By inputPreco = By.id("preco");
    // ID CORRETO para a edição (do seu edicao.html)
    private final By btnAtualizar = By.id("btn-atualizar"); 

    public EdicaoPage(WebDriver driver) {
        this.driver = driver;
    }
    
    // Método para preencher e atualizar
    public void atualizarProduto(String nome, String preco) {
        // Limpar o campo antes de digitar é essencial
        driver.findElement(inputNome).clear(); 
        driver.findElement(inputPreco).clear(); 
        
        driver.findElement(inputNome).sendKeys(nome);
        driver.findElement(inputPreco).sendKeys(preco);
        
        // Clica no botão de ATUALIZAR
        driver.findElement(btnAtualizar).click();
    }
    
    public String getMensagemDeErro() {
        // Assume que a mensagem de erro está no body da página erro.html
        return driver.findElement(By.tagName("body")).getText();
    }
}