package br.amparo.gestaoturma.view;

import br.amparo.gestaoturma.model.Turma;
import br.amparo.gestaoturma.service.TurmaService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Tela para gerenciar turmas (criar, editar, deletar, listar)
 */
public class GerenciamentoTurma extends Stage {
    private final TurmaService turmaService;
    private ListView<String> listaTurmas;
    private Label labelInfo;
    
    public GerenciamentoTurma() {
        this.turmaService = new TurmaService();
        inicializarUI();
        carregarTurmas();
    }
    
    private void inicializarUI() {
        setTitle("Gerenciar Turmas");
        setWidth(600);
        setHeight(500);
        
        VBox raiz = new VBox(10);
        raiz.setPadding(new Insets(15));
        
        // Título
        Label titulo = new Label("Gerenciar Turmas");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Informações
        labelInfo = new Label("Total de turmas: 0");
        labelInfo.setStyle("-fx-text-fill: #666;");
        
        // Lista de turmas
        listaTurmas = new ListView<>();
        listaTurmas.setPrefHeight(250);
        listaTurmas.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        // Botões de ação
        HBox botoesAcao = criaBotoesAcao();
        
        // Formulário para criar/editar turma
        VBox formulario = criaFormulario();
        
        raiz.getChildren().addAll(
            titulo,
            labelInfo,
            new Label("Turmas Cadastradas:"),
            listaTurmas,
            botoesAcao,
            new Separator(),
            formulario
        );
        
        Scene scene = new Scene(raiz);
        setScene(scene);
    }
    
    private HBox criaBotoesAcao() {
        HBox hbox = new HBox(10);
        hbox.setPadding(new Insets(10));
        hbox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-color: #f5f5f5;");
        
        Button btnEditar = new Button("Editar Selecionada");
        btnEditar.setOnAction(e -> editarTurmaSelecionada());
        
        Button btnDeletar = new Button("Deletar Selecionada");
        btnDeletar.setStyle("-fx-text-fill: white; -fx-background-color: #d9534f;");
        btnDeletar.setOnAction(e -> deletarTurmaSelecionada());
        
        Button btnAtualizar = new Button("Atualizar Lista");
        btnAtualizar.setOnAction(e -> carregarTurmas());
        
        hbox.getChildren().addAll(btnEditar, btnDeletar, btnAtualizar);
        return hbox;
    }
    
    private VBox criaFormulario() {
        VBox formulario = new VBox(10);
        formulario.setPadding(new Insets(10));
        formulario.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");
        
        Label labelForm = new Label("Criar/Editar Turma");
        labelForm.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        TextField nomeTurma = new TextField();
        nomeTurma.setPromptText("Nome da turma (ex: Turma A)");
        
        TextField serie = new TextField();
        serie.setPromptText("Série (ex: 6º ano)");
        
        ComboBox<String> turno = new ComboBox<>();
        turno.getItems().addAll("Manhã", "Tarde", "Noite", "Integral");
        turno.setPromptText("Selecione o turno");
        
        TextField ano = new TextField();
        ano.setPromptText("Ano (ex: 2024)");
        
        HBox botoesForm = new HBox(10);
        Button btnSalvar = new Button("Salvar Turma");
        btnSalvar.setStyle("-fx-font-size: 12px;");
        btnSalvar.setOnAction(e -> {
            String nomeT = nomeTurma.getText().trim();
            String serieT = serie.getText().trim();
            String turnoT = turno.getValue();
            String anoT = ano.getText().trim();
            
            if (nomeT.isEmpty() || serieT.isEmpty() || turnoT == null || anoT.isEmpty()) {
                mostrarAlerta("Erro", "Preencha todos os campos!");
                return;
            }
            
            try {
                int id = turmaService.criarTurma(nomeT, serieT, turnoT, anoT);
                mostrarAlerta("Sucesso", "Turma criada com ID: " + id);
                nomeTurma.clear();
                serie.clear();
                turno.setValue(null);
                ano.clear();
                carregarTurmas();
            } catch (Exception ex) {
                mostrarAlerta("Erro", "Erro ao criar turma: " + ex.getMessage());
            }
        });
        
        Button btnLimpar = new Button("Limpar");
        btnLimpar.setOnAction(e -> {
            nomeTurma.clear();
            serie.clear();
            turno.setValue(null);
            ano.clear();
        });
        
        botoesForm.getChildren().addAll(btnSalvar, btnLimpar);
        
        formulario.getChildren().addAll(
            labelForm,
            nomeTurma,
            serie,
            turno,
            ano,
            botoesForm
        );
        
        return formulario;
    }
    
    private void carregarTurmas() {
        Thread thread = new Thread(() -> {
            try {
                List<Turma> turmas = turmaService.obterTodasAsTurmas();
                Platform.runLater(() -> {
                    listaTurmas.getItems().clear();
                    for (Turma turma : turmas) {
                        String descricao = String.format("%d - %s (%s - %s)", 
                            turma.id(), turma.nome(), turma.serie(), turma.ano());
                        listaTurmas.getItems().add(descricao);
                    }
                    labelInfo.setText("Total de turmas: " + turmas.size());
                });
            } catch (Exception e) {
                Platform.runLater(() -> mostrarAlerta("Erro", "Erro ao carregar turmas: " + e.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void editarTurmaSelecionada() {
        int selecionada = listaTurmas.getSelectionModel().getSelectedIndex();
        if (selecionada < 0) {
            mostrarAlerta("Aviso", "Selecione uma turma para editar!");
            return;
        }
        mostrarAlerta("Info", "Edição não implementada nesta versão. Use deletar e criar nova turma.");
    }
    
    private void deletarTurmaSelecionada() {
        int selecionada = listaTurmas.getSelectionModel().getSelectedIndex();
        if (selecionada < 0) {
            mostrarAlerta("Aviso", "Selecione uma turma para deletar!");
            return;
        }
        
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação");
        confirmacao.setHeaderText("Deletar Turma?");
        confirmacao.setContentText("Tem certeza? Todos os alunos desta turma também serão deletados!");
        
        if (confirmacao.showAndWait().get() == ButtonType.OK) {
            Thread thread = new Thread(() -> {
                try {
                    List<Turma> turmas = turmaService.obterTodasAsTurmas();
                    if (selecionada < turmas.size()) {
                        turmaService.deletarTurma(turmas.get(selecionada).id());
                        Platform.runLater(() -> {
                            mostrarAlerta("Sucesso", "Turma deletada com sucesso!");
                            carregarTurmas();
                        });
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> mostrarAlerta("Erro", "Erro ao deletar: " + e.getMessage()));
                }
            });
            thread.setDaemon(true);
            thread.start();
        }
    }
    
    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
