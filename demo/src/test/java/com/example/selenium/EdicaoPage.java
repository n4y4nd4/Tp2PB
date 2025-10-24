package com.example.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EdicaoPage {
    private final WebDriver driver;
    
    private final By inputNome = By.id("nome");
    private final By inputPreco = By.id("preco");
    private final By btnAtualizar = By.id("btn-atualizar"); 

    public EdicaoPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void atualizarProduto(String nome, String preco) {
        driver.findElement(inputNome).clear(); 
        driver.findElement(inputPreco).clear(); 
        
        driver.findElement(inputNome).sendKeys(nome);
        driver.findElement(inputPreco).sendKeys(preco);
        
        driver.findElement(btnAtualizar).click();
    }
    
    public String getMensagemDeErro() {
        return driver.findElement(By.tagName("body")).getText();
    }
}