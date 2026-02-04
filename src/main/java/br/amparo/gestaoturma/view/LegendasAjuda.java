package br.amparo.gestaoturma.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Tela de ajuda e legendas explicando cada métrica e funcionalidade
 */
public class LegendasAjuda extends Stage {
    
    public LegendasAjuda() {
        inicializarUI();
    }
    
    private void inicializarUI() {
        setTitle("ℹ️ Ajuda - Legendas e Explicações");
        setWidth(900);
        setHeight(700);
        
        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Aba 1: Métricas
        abas.getTabs().add(criarAbaMetricas());
        
        // Aba 2: Status e Desempenho
        abas.getTabs().add(criarAbaStatusDesempenho());
        
        // Aba 3: Sobre o Sistema
        abas.getTabs().add(criarAbaSobre());
        
        Scene scene = new Scene(abas);
        setScene(scene);
    }
    
    private Tab criarAbaMetricas() {
        Tab tab = new Tab("📊 MÉTRICAS E ESTATÍSTICAS", criaMenoAbaMetricas());
        tab.setClosable(false);
        return tab;
    }
    
    private VBox criaMenoAbaMetricas() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #ffffff;");
        
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        
        VBox conteudo = new VBox(15);
        conteudo.setPadding(new Insets(10));
        
        // Seção: Desempenho de Notas
        conteudo.getChildren().add(criarSecaoMetrica(
            "📈 MÉDIA GERAL",
            "Soma de todas as notas dos alunos dividida pela quantidade total de alunos",
            "Fórmula: (Nota₁ + Nota₂ + ... + Notaₙ) / n",
            "Intervalo: 0.0 até 10.0",
            "#1976D2"
        ));
        
        conteudo.getChildren().add(criarSecaoMetrica(
            "⬆️ MAIOR NOTA",
            "A nota máxima alcançada entre todos os alunos cadastrados",
            "Valor mais alto da coluna 'Nota'",
            "Intervalo: 0.0 até 10.0",
            "#4CAF50"
        ));
        
        conteudo.getChildren().add(criarSecaoMetrica(
            "⬇️ MENOR NOTA",
            "A nota mínima entre todos os alunos cadastrados",
            "Valor mais baixo da coluna 'Nota'",
            "Intervalo: 0.0 até 10.0",
            "#FF9800"
        ));
        
        // Seção: Aprovação
        conteudo.getChildren().add(criarSecaoMetrica(
            "✅ ALUNOS APROVADOS",
            "Contagem de alunos que atingiram a nota mínima de aprovação",
            "Critério: Nota >= 7.0",
            "Valor: Número inteiro (quantidade)",
            "#4CAF50"
        ));
        
        conteudo.getChildren().add(criarSecaoMetrica(
            "❌ ALUNOS REPROVADOS",
            "Contagem de alunos que não atingiram a nota mínima de aprovação",
            "Critério: Nota < 7.0",
            "Valor: Número inteiro (quantidade)",
            "#f44336"
        ));
        
        // Seção: Taxa
        conteudo.getChildren().add(criarSecaoMetrica(
            "📊 TAXA DE APROVAÇÃO (%)",
            "Percentual de alunos aprovados em relação ao total",
            "Fórmula: (Alunos Aprovados / Total Alunos) × 100",
            "Intervalo: 0% até 100%",
            "#1976D2"
        ));
        
        scroll.setContent(conteudo);
        container.getChildren().add(scroll);
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        
        return container;
    }
    
    private Tab criarAbaStatusDesempenho() {
        Tab tab = new Tab("🎯 STATUS E DESEMPENHO", criaAbaaStatusDesempenho());
        tab.setClosable(false);
        return tab;
    }
    
    private VBox criaAbaaStatusDesempenho() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #ffffff;");
        
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        
        VBox conteudo = new VBox(15);
        conteudo.setPadding(new Insets(10));
        
        // Status de Aprovação
        Label titulo1 = new Label("STATUS DE APROVAÇÃO");
        titulo1.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1976D2;");
        conteudo.getChildren().add(titulo1);
        
        conteudo.getChildren().add(criarItemLegenda(
            "✅ APROVADO",
            "O aluno obteve nota >= 7.0 e foi aprovado",
            "#4CAF50"
        ));
        
        conteudo.getChildren().add(criarItemLegenda(
            "❌ REPROVADO",
            "O aluno obteve nota < 7.0 e foi reprovado",
            "#f44336"
        ));
        
        conteudo.getChildren().add(new Separator());
        
        // Faixas de Desempenho
        Label titulo2 = new Label("FAIXAS DE DESEMPENHO");
        titulo2.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1976D2;");
        conteudo.getChildren().add(titulo2);
        
        conteudo.getChildren().add(criarItemLegenda(
            "⭐ EXCELENTE",
            "Nota entre 8.0 e 10.0 - Desempenho excepcional",
            "#4CAF50"
        ));
        
        conteudo.getChildren().add(criarItemLegenda(
            "👍 BOM",
            "Nota entre 7.0 e 7.9 - Desempenho satisfatório",
            "#FF9800"
        ));
        
        conteudo.getChildren().add(criarItemLegenda(
            "⚠️ INSUFICIENTE",
            "Nota entre 0.0 e 6.9 - Desempenho abaixo do esperado",
            "#f44336"
        ));
        
        scroll.setContent(conteudo);
        container.getChildren().add(scroll);
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        
        return container;
    }
    
    private Tab criarAbaSobre() {
        Tab tab = new Tab("ℹ️ SOBRE", criaAbaSobre());
        tab.setClosable(false);
        return tab;
    }
    
    private VBox criaAbaSobre() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color: #f5f5f5;");
        container.setAlignment(Pos.TOP_CENTER);
        
        Label titulo = new Label("Gestão de Turma");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        titulo.setTextFill(Color.web("#1976D2"));
        
        Label versao = new Label("Versão 1.0");
        versao.setFont(Font.font("Segoe UI", 12));
        versao.setTextFill(Color.web("#666"));
        
        Label descricao = new Label("Sistema de Gerenciamento de Alunos e Notas");
        descricao.setFont(Font.font("Segoe UI", 13));
        descricao.setTextFill(Color.web("#333"));
        
        VBox info = new VBox(10);
        info.setStyle("-fx-padding: 20; -fx-background-color: #ffffff; -fx-border-radius: 5; -fx-border-color: #ddd;");
        info.setPrefWidth(600);
        
        Label stack = new Label("Stack Tecnológico:");
        stack.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        Label stackDesc = new Label("• JavaFX 21 - Interface Gráfica\n" +
                                   "• SQLite - Banco de Dados\n" +
                                   "• Maven 3.9 - Build Tool\n" +
                                   "• Java 21 (LTS) - Linguagem de Programação");
        stackDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #555;");
        
        Label recursos = new Label("\nRecursos Principais:");
        recursos.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        Label recursosDesc = new Label("✓ Gerenciamento de Alunos (CRUD)\n" +
                                      "✓ Cálculo automático de estatísticas\n" +
                                      "✓ Exportação de relatórios (TXT/CSV)\n" +
                                      "✓ Backup automático do banco de dados\n" +
                                      "✓ Sistema de permissões por usuário\n" +
                                      "✓ Suporte a múltiplas turmas");
        recursosDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #555;");
        
        info.getChildren().addAll(stack, stackDesc, recursos, recursosDesc);
        
        container.getChildren().addAll(titulo, versao, descricao, info);
        
        return container;
    }
    
    private VBox criarSecaoMetrica(String titulo, String descricao, String detalhes, String intervalo, String cor) {
        VBox secao = new VBox(8);
        secao.setStyle("-fx-padding: 15; -fx-background-color: " + cor + "20; -fx-border-radius: 5; -fx-border-color: " + cor + "50; -fx-border-width: 1;");
        
        Label titleLabel = new Label(titulo);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        titleLabel.setTextFill(Color.web(cor));
        
        Label descLabel = new Label(descricao);
        descLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #333; -fx-wrap-text: true;");
        
        Label detLabel = new Label(detalhes);
        detLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666; -fx-font-family: 'Courier New';");
        
        Label intLabel = new Label(intervalo);
        intLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #888; -fx-font-style: italic;");
        
        secao.getChildren().addAll(titleLabel, new Separator(), descLabel, detLabel, intLabel);
        return secao;
    }
    
    private HBox criarItemLegenda(String titulo, String descricao, String cor) {
        HBox item = new HBox(15);
        item.setStyle("-fx-padding: 12; -fx-background-color: #f9f9f9; -fx-border-radius: 4; -fx-border-color: #e0e0e0;");
        item.setAlignment(Pos.CENTER_LEFT);
        
        VBox quadroColor = new VBox();
        quadroColor.setStyle("-fx-padding: 8; -fx-background-color: " + cor + "; -fx-border-radius: 3;");
        quadroColor.setPrefWidth(40);
        quadroColor.setPrefHeight(40);
        
        VBox textoBox = new VBox(3);
        Label titleLabel = new Label(titulo);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11));
        titleLabel.setTextFill(Color.web("#333"));
        
        Label descLabel = new Label(descricao);
        descLabel.setFont(Font.font("Segoe UI", 10));
        descLabel.setTextFill(Color.web("#666"));
        
        textoBox.getChildren().addAll(titleLabel, descLabel);
        
        item.getChildren().addAll(quadroColor, textoBox);
        return item;
    }
}
