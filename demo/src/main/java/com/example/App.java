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
        // Inicializa o Service e o Controller
        GerenciadorDeProdutos service = new GerenciadorDeProdutos();
        ProdutoController controller = new ProdutoController(service);

        // Inicializa o Thymeleaf
        JavalinThymeleaf.init(getTemplateEngine());

        // Cria e configura o servidor Javalin
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            
            // LINHA REMOVIDA/COMENTADA: Não é necessária e causava a falha de inicialização
            // config.staticFiles.enableWebjars(); 
            
            config.showJavalinBanner = false;
        }).start(7000);

        // ===================================
        // 🚀 Mapeamento de Rotas (CRUD)
        // ===================================
        
        // Rota Raiz
        app.get("/", ctx -> ctx.redirect("/produtos")); 

        // Rotas de Leitura e Visualização (READ & FORMS)
        app.get("/produtos", controller::listar); // Lista todos os produtos
        app.get("/produtos/novo", controller::exibirFormularioCadastro); // Exibe formulário CREATE
        app.get("/produtos/editar/{id}", controller::exibirFormularioEdicao); // Exibe formulário UPDATE
        
        // Rotas de Ação (POST)
        app.post("/produtos", controller::cadastrar); // Ação de CREATE
        app.post("/produtos/atualizar", controller::atualizar); // Ação de UPDATE
        app.post("/produtos/deletar", controller::deletar); // Ação de DELETE

        System.out.println("Servidor iniciado em http://localhost:7000");
    }

    private static TemplateEngine getTemplateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/"); // Pasta onde estão os .html
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        return templateEngine;
    }
}