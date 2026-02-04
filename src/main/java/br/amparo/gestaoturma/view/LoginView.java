package br.amparo.gestaoturma.view;

import br.amparo.gestaoturma.service.AutenticacaoService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Tela de login com design moderno e didático
 */
public class LoginView extends Application {
    
    private AutenticacaoService autenticacao;
    private Label labelErro;
    
    @Override
    public void start(Stage primaryStage) {
        autenticacao = new AutenticacaoService();
        
        // Cena principal com gradiente
        Scene scene = new Scene(criarTelaLogin(), 900, 600);
        
        primaryStage.setTitle("Gestão de Turma - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }
    
    private BorderPane criarTelaLogin() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Painel esquerdo com informações
        VBox painelEsquerdo = criarPainelEsquerdo();
        
        // Painel direito com formulário de login
        VBox painelDireito = criarPainelLogin();
        
        // HBox para organizar lado a lado
        HBox container = new HBox();
        container.setSpacing(0);
        container.setPrefWidth(900);
        
        painelEsquerdo.setPrefWidth(450);
        painelDireito.setPrefWidth(450);
        
        container.getChildren().addAll(painelEsquerdo, painelDireito);
        root.setCenter(container);
        
        return root;
    }
    
    private VBox criarPainelEsquerdo() {
        VBox painel = new VBox(30);
        painel.setPadding(new Insets(60, 40, 40, 40));
        painel.setStyle("-fx-background-color: linear-gradient(to bottom, #1976D2, #1565C0);");
        painel.setAlignment(Pos.TOP_CENTER);
        
        // Título
        Label titulo = new Label("Gestão de Turma");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titulo.setTextFill(Color.WHITE);
        
        Label subtitulo = new Label("Sala de Aula Digital");
        subtitulo.setFont(Font.font("Segoe UI", 14));
        subtitulo.setTextFill(Color.web("#BBDEFB"));
        
        VBox infoTitulo = new VBox(5);
        infoTitulo.getChildren().addAll(titulo, subtitulo);
        infoTitulo.setAlignment(Pos.CENTER);
        
        // Informações de tipos de usuário
        VBox tiposUsuario = criarInfoTiposUsuario();
        
        // Dicas
        VBox dicas = criarDicasLogin();
        
        painel.getChildren().addAll(infoTitulo, tiposUsuario, dicas);
        
        return painel;
    }
    
    private VBox criarInfoTiposUsuario() {
        VBox container = new VBox(15);
        container.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-border-radius: 8; -fx-padding: 20;");
        
        Label titulo = new Label("Níveis de Acesso");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titulo.setTextFill(Color.WHITE);
        
        // Aluno
        HBox alunoBox = criarInfoUsuario("👨‍🎓", "Aluno", "Visualiza suas notas e desempenho");
        
        // Professor
        HBox professorBox = criarInfoUsuario("👨‍🏫", "Professor", "Gerencia alunos e notas da turma");
        
        // Coordenação
        HBox coordBox = criarInfoUsuario("👔", "Coordenação", "Acesso total e relatórios gerenciais");
        
        container.getChildren().addAll(titulo, alunoBox, professorBox, coordBox);
        return container;
    }
    
    private HBox criarInfoUsuario(String emoji, String tipo, String desc) {
        HBox box = new HBox(15);
        box.setStyle("-fx-padding: 10;");
        
        Label iconLabel = new Label(emoji);
        iconLabel.setFont(Font.font(24));
        
        VBox textoBox = new VBox(2);
        Label tipoLabel = new Label(tipo);
        tipoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        tipoLabel.setTextFill(Color.WHITE);
        
        Label descLabel = new Label(desc);
        descLabel.setFont(Font.font("Segoe UI", 11));
        descLabel.setTextFill(Color.web("#BBDEFB"));
        descLabel.setWrapText(true);
        
        textoBox.getChildren().addAll(tipoLabel, descLabel);
        box.getChildren().addAll(iconLabel, textoBox);
        
        return box;
    }
    
    private VBox criarDicasLogin() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: rgba(76, 175, 80, 0.2); -fx-border-radius: 8; -fx-padding: 15;");
        
        Label titulo = new Label("💡 Dica de Teste");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        titulo.setTextFill(Color.web("#C8E6C9"));
        
        Label dica = new Label("Clique em 'Demo' para ver credenciais\ne teste com qualquer perfil!");
        dica.setFont(Font.font("Segoe UI", 11));
        dica.setTextFill(Color.web("#A5D6A7"));
        dica.setWrapText(true);
        
        container.getChildren().addAll(titulo, dica);
        return container;
    }
    
    private VBox criarPainelLogin() {
        VBox painel = new VBox(20);
        painel.setPadding(new Insets(80, 40, 40, 40));
        painel.setAlignment(Pos.TOP_CENTER);
        painel.setStyle("-fx-background-color: #ffffff;");
        
        // Logo/ícone
        Label icone = new Label("🔐");
        icone.setFont(Font.font(48));
        
        Label titulo = new Label("Fazer Login");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        titulo.setTextFill(Color.web("#1976D2"));
        
        VBox tituloBox = new VBox(10);
        tituloBox.setAlignment(Pos.CENTER);
        tituloBox.getChildren().addAll(icone, titulo);
        
        // Campos de entrada
        TextField emailField = new TextField();
        emailField.setPromptText("Email ou Nome de Usuário");
        emailField.setStyle(getCampoEstilo());
        emailField.setPrefHeight(45);
        
        PasswordField senhaField = new PasswordField();
        senhaField.setPromptText("Senha");
        senhaField.setStyle(getCampoEstilo());
        senhaField.setPrefHeight(45);
        
        // Label de erro
        labelErro = new Label();
        labelErro.setTextFill(Color.web("#D32F2F"));
        labelErro.setFont(Font.font("Segoe UI", 11));
        labelErro.setWrapText(true);
        
        // Botões
        Button btnLogin = new Button("Entrar");
        btnLogin.setStyle(getBotaoLoginEstilo());
        btnLogin.setPrefHeight(45);
        btnLogin.setPrefWidth(200);
        btnLogin.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        btnLogin.setCursor(javafx.scene.Cursor.HAND);
        btnLogin.setOnAction(e -> fazerLogin(emailField.getText(), senhaField.getText()));
        
        Button btnCadastro = new Button("Cadastro");
        btnCadastro.setStyle(getBotaoCadastroEstilo());
        btnCadastro.setPrefHeight(45);
        btnCadastro.setPrefWidth(200);
        btnCadastro.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        btnCadastro.setCursor(javafx.scene.Cursor.HAND);
        btnCadastro.setOnAction(e -> abrirCadastroUsuarios());
        
        Button btnDemo = new Button("Ver Credenciais de Teste");
        btnDemo.setStyle(getBotaoDemoEstilo());
        btnDemo.setPrefHeight(40);
        btnDemo.setPrefWidth(200);
        btnDemo.setFont(Font.font("Segoe UI", 11));
        btnDemo.setCursor(javafx.scene.Cursor.HAND);
        btnDemo.setOnAction(e -> mostrarCredenciais());
        
        // Enter para fazer login
        senhaField.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                fazerLogin(emailField.getText(), senhaField.getText());
            }
        });
        
        // Organizar botões
        HBox botoesBox = new HBox(10);
        botoesBox.setAlignment(Pos.CENTER);
        botoesBox.getChildren().addAll(btnLogin, btnCadastro, btnDemo);
        
        // Footer
        Label footerLabel = new Label("Sistema educacional offline para sala de aula");
        footerLabel.setFont(Font.font("Segoe UI", 10));
        footerLabel.setTextFill(Color.web("#999999"));
        
        painel.getChildren().addAll(
            tituloBox,
            new Separator(),
            emailField,
            senhaField,
            labelErro,
            botoesBox,
            new Region(),
            footerLabel
        );
        
        VBox.setVgrow(painel.getChildren().get(painel.getChildren().size() - 2), Priority.ALWAYS);
        
        return painel;
    }
    
    private void fazerLogin(String email, String senha) {
        labelErro.setText("");
        
        if (email.isEmpty() || senha.isEmpty()) {
            labelErro.setText("❌ Por favor, preencha email e senha!");
            return;
        }
        
        if (autenticacao.autenticar(email, senha)) {
            // Fechar janela de login
            Stage stage = (Stage) labelErro.getScene().getWindow();
            stage.close();
            
            // Abrir aplicação principal
            try {
                AppPrincipal appPrincipal = new AppPrincipal(autenticacao.getUsuarioLogado());
                appPrincipal.start(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            labelErro.setText("❌ Email ou senha inválidos!\nTente: professor@escola.com / prof123");
        }
    }
    
    private void mostrarCredenciais() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Credenciais de Teste");
        alert.setHeaderText("Use qualquer uma dessas contas:");
        alert.setContentText(AutenticacaoService.getInfoCredenciais());
        alert.showAndWait();
    }
    
    private void abrirCadastroUsuarios() {
        try {
            CadastroUsuarioView cadastro = new CadastroUsuarioView();
            cadastro.show();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Erro ao Abrir Cadastro");
            alert.setContentText("Erro ao abrir tela de cadastro: " + e.getMessage());
            alert.showAndWait();
        }
    }
    
    private String getCampoEstilo() {
        return "-fx-border-color: #E0E0E0; " +
               "-fx-border-radius: 5; " +
               "-fx-padding: 10; " +
               "-fx-font-size: 12; " +
               "-fx-font-family: 'Segoe UI';";
    }
    
    private String getBotaoLoginEstilo() {
        return "-fx-background-color: #1976D2; " +
               "-fx-text-fill: white; " +
               "-fx-border-radius: 5; " +
               "-fx-font-weight: bold; " +
               "-fx-cursor: hand;";
    }
    
    private String getBotaoCadastroEstilo() {
        return "-fx-background-color: #4CAF50; " +
               "-fx-text-fill: white; " +
               "-fx-border-radius: 5; " +
               "-fx-font-weight: bold; " +
               "-fx-cursor: hand;";
    }
    
    private String getBotaoDemoEstilo() {
        return "-fx-background-color: #757575; " +
               "-fx-text-fill: white; " +
               "-fx-border-radius: 5; " +
               "-fx-cursor: hand;";
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
