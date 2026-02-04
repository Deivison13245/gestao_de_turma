package br.amparo.gestaoturma.view;

import br.amparo.gestaoturma.dao.UsuarioDAO;
import br.amparo.gestaoturma.model.Usuario;
import br.amparo.gestaoturma.model.TipoUsuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Tela para cadastro de novos usuários no sistema
 * Permite criar alunos, professores e coordenadores
 */
public class CadastroUsuarioView extends Stage {
    
    private UsuarioDAO usuarioDAO;
    
    public CadastroUsuarioView() {
        this.usuarioDAO = new UsuarioDAO();
        inicializarUI();
    }
    
    private void inicializarUI() {
        setTitle("Cadastro de Usuários");
        setWidth(700);
        setHeight(500);
        setResizable(true);
        
        VBox raiz = new VBox(15);
        raiz.setPadding(new Insets(20));
        raiz.setStyle("-fx-background-color: #f5f5f5;");
        
        // Cabeçalho
        VBox cabecalho = criarCabecalho();
        
        // Formulário de cadastro
        VBox formulario = criarFormularioCadastro();
        
        raiz.getChildren().addAll(
            cabecalho,
            new Separator(),
            formulario
        );
        
        ScrollPane scrollPane = new ScrollPane(raiz);
        scrollPane.setFitToWidth(true);
        
        Scene scene = new Scene(scrollPane);
        setScene(scene);
    }
    
    private VBox criarCabecalho() {
        VBox vbox = new VBox(10);
        vbox.setStyle("-fx-background-color: linear-gradient(to right, #1976D2, #1565C0); -fx-padding: 20; -fx-border-radius: 8;");
        
        Label titulo = new Label("Cadastro de Usuários");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.WHITE);
        
        Label subtitulo = new Label("Crie uma nova conta no sistema");
        subtitulo.setFont(Font.font("Segoe UI", 14));
        subtitulo.setTextFill(Color.web("#BBDEFB"));
        
        vbox.getChildren().addAll(titulo, subtitulo);
        return vbox;
    }
    
    private VBox criarFormularioCadastro() {
        VBox formulario = new VBox(15);
        formulario.setPadding(new Insets(15));
        formulario.setStyle("-fx-background-color: #ffffff; -fx-border-color: #ddd; -fx-border-radius: 5;");
        
        Label labelForm = new Label("Cadastrar Novo Usuário");
        labelForm.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        
        // Campo nome
        Label labelNome = new Label("Nome Completo:");
        TextField campoNome = new TextField();
        campoNome.setPromptText("Digite o nome completo");
        campoNome.setPrefHeight(40);
        
        // Campo email
        Label labelEmail = new Label("Email:");
        TextField campoEmail = new TextField();
        campoEmail.setPromptText("Digite o email");
        campoEmail.setPrefHeight(40);
        
        // Campo senha
        Label labelSenha = new Label("Senha:");
        PasswordField campoSenha = new PasswordField();
        campoSenha.setPromptText("Digite a senha");
        campoSenha.setPrefHeight(40);
        
        // Campo confirmação de senha
        Label labelConfirmaSenha = new Label("Confirmar Senha:");
        PasswordField campoConfirmaSenha = new PasswordField();
        campoConfirmaSenha.setPromptText("Confirme a senha");
        campoConfirmaSenha.setPrefHeight(40);
        
        // Campo tipo de usuário
        Label labelTipo = new Label("Tipo de Usuário:");
        ComboBox<String> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll("Aluno", "Professor", "Coordenador");
        comboTipo.setPromptText("Selecione o tipo");
        comboTipo.setPrefHeight(40);
        
        // Botões de ação
        HBox botoesAcao = new HBox(15);
        botoesAcao.setAlignment(Pos.CENTER);
        
        Button btnSalvar = new Button("Cadastrar Usuário");
        btnSalvar.setPrefSize(150, 40);
        btnSalvar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        btnSalvar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> {
            String nome = campoNome.getText().trim();
            String email = campoEmail.getText().trim();
            String senha = campoSenha.getText();
            String confirmaSenha = campoConfirmaSenha.getText();
            String tipo = comboTipo.getValue();
            
            if (validarFormulario(nome, email, senha, confirmaSenha, tipo)) {
                if (salvarUsuario(nome, email, senha, tipo)) {
                    mostrarSucesso("Usuário cadastrado com sucesso!");
                    limparCampos(campoNome, campoEmail, campoSenha, campoConfirmaSenha, comboTipo);
                    // Fecha a tela de cadastro após 1 segundo
                    javafx.application.Platform.runLater(() -> {
                        try {
                            Thread.sleep(1000);
                            this.close();
                        } catch (InterruptedException ex) {
                            this.close();
                        }
                    });
                }
            }
        });
        
        Button btnLimpar = new Button("Limpar");
        btnLimpar.setPrefSize(150, 40);
        btnLimpar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        btnLimpar.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");
        btnLimpar.setOnAction(e -> 
            limparCampos(campoNome, campoEmail, campoSenha, campoConfirmaSenha, comboTipo)
        );
        
        botoesAcao.getChildren().addAll(btnSalvar, btnLimpar);
        
        formulario.getChildren().addAll(
            labelForm,
            labelNome, campoNome,
            labelEmail, campoEmail,
            labelSenha, campoSenha,
            labelConfirmaSenha, campoConfirmaSenha,
            labelTipo, comboTipo,
            botoesAcao
        );
        
        return formulario;
    }
    
    private boolean validarFormulario(String nome, String email, String senha, 
                                      String confirmaSenha, String tipo) {
        if (nome.isEmpty()) {
            mostrarErro("Nome não pode estar vazio!");
            return false;
        }
        
        if (email.isEmpty() || !email.contains("@")) {
            mostrarErro("Email inválido!");
            return false;
        }
        
        if (usuarioDAO.emailExiste(email)) {
            mostrarErro("Email já cadastrado!");
            return false;
        }
        
        if (senha.isEmpty() || senha.length() < 5) {
            mostrarErro("Senha deve ter pelo menos 5 caracteres!");
            return false;
        }
        
        if (!senha.equals(confirmaSenha)) {
            mostrarErro("As senhas não correspondem!");
            return false;
        }
        
        if (tipo == null || tipo.isEmpty()) {
            mostrarErro("Tipo de usuário não selecionado!");
            return false;
        }
        
        return true;
    }
    
    private boolean salvarUsuario(String nome, String email, String senha, String tipoStr) {
        try {
            TipoUsuario tipo = switch (tipoStr) {
                case "Aluno" -> TipoUsuario.ALUNO;
                case "Professor" -> TipoUsuario.PROFESSOR;
                case "Coordenador" -> TipoUsuario.COORDENACAO;
                default -> null;
            };
            
            if (tipo == null) {
                mostrarErro("Tipo inválido!");
                return false;
            }
            
            Usuario usuario = new Usuario(nome, email, senha, tipo);
            usuarioDAO.criar(usuario);
            return true;
        } catch (Exception e) {
            mostrarErro("Erro ao salvar: " + e.getMessage());
            return false;
        }
    }
    
    private void limparCampos(TextField campoNome, TextField campoEmail, 
                             PasswordField campoSenha, PasswordField campoConfirmaSenha,
                             ComboBox<String> comboTipo) {
        campoNome.clear();
        campoEmail.clear();
        campoSenha.clear();
        campoConfirmaSenha.clear();
        comboTipo.setValue(null);
    }
    
    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText("Erro no Cadastro");
        alert.setContentText(mensagem);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.showAndWait();
    }
    
    private void mostrarSucesso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sucesso");
        alert.setHeaderText("Operação Realizada");
        alert.setContentText(mensagem);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.showAndWait();
    }
}
