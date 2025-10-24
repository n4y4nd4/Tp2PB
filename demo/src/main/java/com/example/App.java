package com.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.example.controller.ProdutoController;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinThymeleaf;

public class App {

    public static void main(String[] args) {
        GerenciadorDeProdutos service = new GerenciadorDeProdutos();
        ProdutoController controller = new ProdutoController(service);

        JavalinThymeleaf.init(getTemplateEngine());

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            
           
            
            config.showJavalinBanner = false;
        }).start(7000);

        app.get("/", ctx -> ctx.redirect("/produtos")); 

        
        app.get("/produtos", controller::listar); 
        app.get("/produtos/novo", controller::exibirFormularioCadastro); 
        app.get("/produtos/editar/{id}", controller::exibirFormularioEdicao); 
        
        app.post("/produtos", controller::cadastrar); 
        app.post("/produtos/atualizar", controller::atualizar); 
        app.post("/produtos/deletar", controller::deletar); 

        System.out.println("Servidor iniciado em http://localhost:7000");
    }

    private static TemplateEngine getTemplateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/"); 
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        return templateEngine;
    }
}