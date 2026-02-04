package br.amparo.gestaoturma.view;

import br.amparo.gestaoturma.dao.AlunoDAO;
import br.amparo.gestaoturma.model.Aluno;
import br.amparo.gestaoturma.model.Usuario;
import br.amparo.gestaoturma.service.EstatisticaService;
import br.amparo.gestaoturma.service.RelatorioExportService;
import br.amparo.gestaoturma.service.AutenticacaoService;
import br.amparo.gestaoturma.service.TurmaService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.Optional;
import java.util.List;

/**
 * Classe para criar tooltips explicativos das métricas
 */
class TooltipMetrica extends Tooltip {
    TooltipMetrica(String texto) {
        super(texto);
        this.setStyle("-fx-font-size: 11px; -fx-text-fill: #333; -fx-background-color: #fffacd; -fx-padding: 8;");
    }
}

/**
 * Aplicação principal com interface JavaFX para Gestão de Turma
 * Suporta diferentes níveis de acesso: Aluno, Professor, Coordenação
 */
public class AppPrincipal extends Application {
    
    private final Usuario usuarioLogado;
    private AlunoDAO alunoDAO;
    private EstatisticaService estatisticaService;
    private RelatorioExportService relatorioService;
    
    private TableView<AlunoTableView> tabela;
    private ComboBox<String> comboTurmaFiltro;
    private int turmaIdSelecionada = -1; // -1 significa "todas as turmas"
    private Label labelMediaGeral;
    private Label labelMaiorNota;
    private Label labelMenorNota;
    private Label labelAprovados;
    private Label labelReprovados;
    private Label labelTaxaAprovacao;
    
    public AppPrincipal(Usuario usuario) {
        this.usuarioLogado = usuario;
    }
    
    @Override
    public void start(Stage primaryStage) {
        inicializarServicos();
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #f5f5f5;");
        
        // Barra superior com informações do usuário
        root.setTop(criarBarraSuperior());
        
        // Menu
        root.setTop(new VBox(criarBarraSuperior(), criarMenuBar()));
        
        // Centro: Tabela de alunos
        root.setCenter(criarCentro());
        
        // Direita: Painel de estatísticas
        root.setRight(criarPainelEstatisticas());
        
        // Inferior: Botões de ação
        root.setBottom(criarPainelBotoes());
        
        Scene scene = new Scene(root, 1200, 750);
        
        primaryStage.setTitle("Gestão de Turma - " + usuarioLogado.nome() + " (" + usuarioLogado.tipo().getDescricao() + ")");
        primaryStage.setScene(scene);
        
        // Adicionar ícone da aplicação
        try {
            primaryStage.getIcons().add(new javafx.scene.image.Image(
                getClass().getResourceAsStream("/icon/app.ico")
            ));
        } catch (Exception e) {
            System.out.println("Aviso: Não foi possível carregar o ícone da aplicação");
        }
        primaryStage.show();
        
        alunoDAO.fazerBackup();
        
        // Se for aluno, atualizar alunos órfãos (que não têm email preenchido)
        if (usuarioLogado.isAluno()) {
            atualizarAlunosOrfaos();
        }
        
        atualizarTabela();
    }
    
    private VBox criarBarraSuperior() {
        HBox barra = new HBox(20);
        barra.setPadding(new Insets(15));
        barra.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;");
        barra.setAlignment(Pos.CENTER_LEFT);
        
        Label iconUsuario = new Label(getIconeUsuario() + " " + usuarioLogado.nome());
        iconUsuario.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        iconUsuario.setTextFill(Color.WHITE);
        
        Label tipoAcesso = new Label("→ " + usuarioLogado.tipo().getDescricao());
        tipoAcesso.setFont(Font.font("Segoe UI", 12));
        tipoAcesso.setTextFill(Color.web("#BBDEFB"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnLogout = new Button("🚪 Sair");
        btnLogout.setStyle("-fx-padding: 8 15; -fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogout.setOnAction(e -> fazerLogout());
        
        barra.getChildren().addAll(iconUsuario, tipoAcesso, spacer, btnLogout);
        
        VBox container = new VBox(barra);
        container.setStyle("-fx-background-color: #1976D2;");
        return container;
    }
    
    private String getIconeUsuario() {
        return switch (usuarioLogado.tipo()) {
            case ALUNO -> "👨‍🎓";
            case PROFESSOR -> "👨‍🏫";
            case COORDENACAO -> "👔";
        };
    }
    
    private void inicializarServicos() {
        alunoDAO = new AlunoDAO();
        estatisticaService = new EstatisticaService(alunoDAO);
        relatorioService = new RelatorioExportService(alunoDAO, estatisticaService);
    }
    
    
    private MenuBar criarMenuBar() {
        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #ddd;");
        
        Menu menuArquivo = new Menu("📁 Arquivo");
        MenuItem exportarCSV = new MenuItem("📊 Exportar como CSV");
        MenuItem exportarTXT = new MenuItem("📄 Exportar como TXT");
        MenuItem backup = new MenuItem("💾 Fazer Backup");
        MenuItem sair = new MenuItem("🚪 Sair");
        
        // Habilitar/desabilitar conforme permissões
        exportarCSV.setDisable(!usuarioLogado.temPermissaoRelatorios());
        exportarTXT.setDisable(!usuarioLogado.temPermissaoRelatorios());
        backup.setDisable(!usuarioLogado.temPermissaoBackup());
        
        exportarCSV.setOnAction(e -> exportarRelatorio("csv"));
        exportarTXT.setOnAction(e -> exportarRelatorio("txt"));
        backup.setOnAction(e -> fazerBackup());
        sair.setOnAction(e -> System.exit(0));
        
        menuArquivo.getItems().addAll(
            exportarCSV, exportarTXT, 
            new SeparatorMenuItem(), 
            backup, 
            new SeparatorMenuItem(), 
            sair
        );
        
        Menu menuGerenciamento = new Menu("⚙️ Gerenciamento");
        MenuItem turmas = new MenuItem("📚 Gerenciar Turmas");
        turmas.setDisable(!usuarioLogado.temPermissaoGerenciarTurmas());
        turmas.setOnAction(e -> abrirGerenciamentoTurmas());
        
        MenuItem usuarios = new MenuItem("👥 Gerenciar Usuários");
        usuarios.setDisable(!usuarioLogado.temPermissaoGerenciarTurmas());
        usuarios.setOnAction(e -> abrirCadastroUsuarios());
        
        menuGerenciamento.getItems().addAll(turmas, usuarios);
        
        Menu menuSobre = new Menu("ℹ️ Ajuda");
        MenuItem sobre = new MenuItem("ℹ️ Sobre esta aplicação");
        MenuItem credenciais = new MenuItem("🔑 Ver Credenciais");
        MenuItem legendas = new MenuItem("📊 Legenda de Métricas");
        sobre.setOnAction(e -> mostraDialogoSobre());
        credenciais.setOnAction(e -> mostraCredenciais());
        legendas.setOnAction(e -> abrirLegendasAjuda());
        menuSobre.getItems().addAll(sobre, credenciais, new SeparatorMenuItem(), legendas);
        
        menuBar.getMenus().addAll(menuArquivo, menuGerenciamento, menuSobre);
        return menuBar;
    }
    
    private VBox criarCentro() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        container.setStyle("-fx-background-color: #ffffff;");
        
        Label titulo = new Label("📋 Lista de Alunos");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titulo.setTextFill(Color.web("#1976D2"));
        
        // Painel de filtro de turma
        HBox painelFiltro = criarPainelFiltroTurma();
        
        // Criar tabela
        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setStyle("-fx-font-size: 11;");
        
        TableColumn<AlunoTableView, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);
        
        TableColumn<AlunoTableView, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(150);
        
        TableColumn<AlunoTableView, Integer> colIdade = new TableColumn<>("Idade");
        colIdade.setCellValueFactory(new PropertyValueFactory<>("idade"));
        colIdade.setPrefWidth(60);
        
        TableColumn<AlunoTableView, Double> colNota = new TableColumn<>("Nota");
        colNota.setCellValueFactory(new PropertyValueFactory<>("nota"));
        colNota.setPrefWidth(60);
        colNota.setStyle("-fx-alignment: CENTER;");
        
        TableColumn<AlunoTableView, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(80);
        colStatus.setStyle("-fx-alignment: CENTER;");
        
        TableColumn<AlunoTableView, String> colDesempenho = new TableColumn<>("Desempenho");
        colDesempenho.setCellValueFactory(new PropertyValueFactory<>("desempenho"));
        colDesempenho.setPrefWidth(100);
        
        tabela.getColumns().addAll(colId, colNome, colIdade, colNota, colStatus, colDesempenho);
        
        VBox.setVgrow(tabela, Priority.ALWAYS);
        container.getChildren().addAll(titulo, painelFiltro, tabela);
        
        return container;
    }
    
    private VBox criarPainelEstatisticas() {
        VBox painel = new VBox(15);
        painel.setPadding(new Insets(15));
        painel.setStyle("-fx-border-left: 1 solid #ddd; -fx-background-color: #ffffff;");
        painel.setPrefWidth(320);
        
        Label titulo = new Label("📊 Estatísticas");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titulo.setTextFill(Color.web("#1976D2"));
        
        // Seção 1: Notas
        VBox secaoNotas = criarSecaoEstatisticas("📈 DESEMPENHO DE NOTAS");
        
        labelMediaGeral = criarLabelEstatisticaComTooltip(
            "Média Geral",
            "0.00",
            "Média aritmética de todas as notas dos alunos cadastrados"
        );
        labelMaiorNota = criarLabelEstatisticaComTooltip(
            "Maior Nota",
            "0.00",
            "Nota máxima alcançada entre todos os alunos"
        );
        labelMenorNota = criarLabelEstatisticaComTooltip(
            "Menor Nota",
            "0.00",
            "Nota mínima entre todos os alunos"
        );
        
        secaoNotas.getChildren().addAll(
            (VBox) labelMediaGeral.getUserData(),
            (VBox) labelMaiorNota.getUserData(),
            (VBox) labelMenorNota.getUserData()
        );
        
        // Seção 2: Aprovação
        VBox secaoAprovacao = criarSecaoEstatisticas("✅ APROVAÇÃO");
        
        labelAprovados = criarLabelEstatisticaComTooltip(
            "Aprovados",
            "0",
            "Quantidade de alunos com nota >= 7.0 (aprovados)"
        );
        labelReprovados = criarLabelEstatisticaComTooltip(
            "Reprovados",
            "0",
            "Quantidade de alunos com nota < 7.0 (reprovados)"
        );
        
        secaoAprovacao.getChildren().addAll(
            (VBox) labelAprovados.getUserData(),
            (VBox) labelReprovados.getUserData()
        );
        
        // Seção 3: Taxa
        VBox secaoTaxa = criarSecaoEstatisticas("📊 TAXA DE APROVAÇÃO");
        
        labelTaxaAprovacao = criarLabelEstatisticaComTooltip(
            "Aprovação (%)",
            "0.00%",
            "Percentual de alunos aprovados em relação ao total"
        );
        
        secaoTaxa.getChildren().add((VBox) labelTaxaAprovacao.getUserData());
        
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-border: none;");
        
        VBox conteudo = new VBox(10);
        conteudo.getChildren().addAll(
            titulo,
            new Separator(),
            secaoNotas,
            new Separator(),
            secaoAprovacao,
            new Separator(),
            secaoTaxa
        );
        
        scroll.setContent(conteudo);
        painel.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        
        return painel;
    }
    
    private VBox criarSecaoEstatisticas(String titulo) {
        VBox secao = new VBox(8);
        secao.setStyle("-fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-radius: 5; -fx-border-color: #e0e0e0;");
        
        Label tituloSecao = new Label(titulo);
        tituloSecao.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        tituloSecao.setTextFill(Color.web("#1976D2"));
        
        secao.getChildren().add(tituloSecao);
        return secao;
    }
    
    private HBox criarPainelFiltroTurma() {
        HBox painel = new HBox(10);
        painel.setPadding(new Insets(10));
        painel.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-radius: 5;");
        painel.setAlignment(Pos.CENTER_LEFT);
        
        Label labelFiltro = new Label("🎓 Filtrar por Turma:");
        labelFiltro.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        labelFiltro.setTextFill(Color.web("#1976D2"));
        
        comboTurmaFiltro = new ComboBox<>();
        comboTurmaFiltro.setPromptText("Selecione uma turma");
        comboTurmaFiltro.setPrefWidth(200);
        
        // Carregar turmas do banco de dados
        carregarTurmasNoFiltro();
        
        // Evento de mudança de turma
        comboTurmaFiltro.setOnAction(e -> {
            String selecionada = comboTurmaFiltro.getValue();
            if (selecionada != null && selecionada.equals("Todas as Turmas")) {
                turmaIdSelecionada = -1;
            } else if (selecionada != null) {
                try {
                    turmaIdSelecionada = Integer.parseInt(selecionada.split(" - ")[0]);
                } catch (NumberFormatException ex) {
                    turmaIdSelecionada = -1;
                }
            }
            atualizarTabela();
        });
        
        painel.getChildren().addAll(labelFiltro, comboTurmaFiltro);
        return painel;
    }
    
    private void carregarTurmasNoFiltro() {
        comboTurmaFiltro.getItems().clear();
        comboTurmaFiltro.getItems().add("Todas as Turmas");
        
        try {
            TurmaService turmaService = new TurmaService();
            var turmas = turmaService.obterTodasAsTurmas();
            for (var turma : turmas) {
                comboTurmaFiltro.getItems().add(turma.id() + " - " + turma.nome());
            }
            comboTurmaFiltro.getSelectionModel().selectFirst();
        } catch (Exception e) {
            System.err.println("Erro ao carregar turmas para filtro: " + e.getMessage());
        }
    }
    
    private Label criarLabelEstatisticaComTooltip(String titulo, String valor, String descricao) {
        VBox container = new VBox(3);
        container.setStyle("-fx-padding: 10; -fx-background-color: #ffffff; -fx-border-radius: 4; -fx-border-color: #e8e8e8;");
        container.setCursor(javafx.scene.Cursor.HAND);
        
        Label tituloBold = new Label(titulo);
        tituloBold.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        tituloBold.setTextFill(Color.web("#1976D2"));
        
        Label valorLabel = new Label(valor);
        valorLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valorLabel.setTextFill(Color.web("#1565C0"));
        
        // Adicionar tooltip ao container
        Tooltip tooltip = new Tooltip(descricao);
        tooltip.setStyle("-fx-font-size: 11px; -fx-text-fill: #333; -fx-background-color: #fffacd; -fx-padding: 8;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        Tooltip.install(container, tooltip);
        
        // Adicionar efeito hover
        container.setOnMouseEntered(e -> container.setStyle("-fx-padding: 10; -fx-background-color: #f5f5f5; -fx-border-radius: 4; -fx-border-color: #1976D2; -fx-border-width: 1.5;"));
        container.setOnMouseExited(e -> container.setStyle("-fx-padding: 10; -fx-background-color: #ffffff; -fx-border-radius: 4; -fx-border-color: #e8e8e8;"));
        
        container.getChildren().addAll(tituloBold, valorLabel);
        
        // Armazenar o container no label para poder atualizá-lo depois
        valorLabel.setUserData(container);
        return valorLabel;
    }
    
    private HBox criarPainelBotoes() {
        HBox painel = new HBox(10);
        painel.setPadding(new Insets(15));
        painel.setStyle("-fx-border-top: 1 solid #ddd; -fx-background-color: #fafafa;");
        painel.setAlignment(Pos.CENTER_LEFT);
        
        Button btnNovo = criarBotao("➕ Novo Aluno", "#4CAF50", e -> abrirDialogoNovoAluno());
        btnNovo.setDisable(!usuarioLogado.temPermissaoEditar());
        
        Button btnEditar = criarBotao("✏️ Editar", "#2196F3", e -> editarAlunoSelecionado());
        btnEditar.setDisable(!usuarioLogado.temPermissaoEditar());
        
        Button btnDeletar = criarBotao("🗑️ Deletar", "#f44336", e -> deletarAlunoSelecionado());
        btnDeletar.setDisable(!usuarioLogado.temPermissaoEditar());
        
        Button btnAtualizar = criarBotao("🔄 Atualizar", "#FF9800", e -> atualizarTabela());
        
        painel.getChildren().addAll(btnNovo, btnEditar, btnDeletar, btnAtualizar);
        
        // Se for aluno, mostrar mensagem de apenas leitura
        if (usuarioLogado.isAluno()) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label avisoAluno = new Label("👁️ Modo Visualização (Você é aluno - permissão de leitura apenas)");
            avisoAluno.setFont(Font.font("Segoe UI", 11));
            avisoAluno.setTextFill(Color.web("#FF9800"));
            painel.getChildren().addAll(spacer, avisoAluno);
        }
        
        return painel;
    }
    
    private Button criarBotao(String texto, String cor, javafx.event.EventHandler<javafx.event.ActionEvent> acao) {
        Button btn = new Button(texto);
        btn.setStyle("-fx-padding: 8 15; -fx-background-color: " + cor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setOnAction(acao);
        return btn;
    }
    
    private void fazerLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Logout");
        alert.setHeaderText("Deseja sair do sistema?");
        alert.setContentText("Você será redirecionado para a tela de login.");
        
        Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            Stage stage = (Stage) tabela.getScene().getWindow();
            stage.close();
            
            try {
                LoginView loginView = new LoginView();
                loginView.start(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private void abrirGerenciamentoTurmas() {
        try {
            GerenciamentoTurma gerenciamento = new GerenciamentoTurma();
            gerenciamento.show();
        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao abrir gerenciamento de turmas: " + e.getMessage());
        }
    }
    
    private void abrirCadastroUsuarios() {
        try {
            CadastroUsuarioView cadastro = new CadastroUsuarioView();
            cadastro.show();
        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao abrir cadastro de usuários: " + e.getMessage());
        }
    }
    
    private void mostraCredenciais() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Credenciais de Teste");
        alert.setHeaderText("Use qualquer uma dessas contas:");
        alert.setContentText(AutenticacaoService.getInfoCredenciais());
        alert.showAndWait();
    }
    
    private void abrirDialogoNovoAluno() {
        Dialog<Aluno> dialog = new Dialog<>();
        dialog.setTitle("Novo Aluno");
        dialog.setHeaderText("Cadastre um novo aluno");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nome = new TextField();
        nome.setPromptText("Nome do aluno");
        
        TextField campoIdade = new TextField();
        campoIdade.setPromptText("Digite a idade (1-120)");
        
        TextField campoNota = new TextField();
        campoNota.setPromptText("Digite a nota (0-10)");
        
        TextField campoEmailAluno = new TextField();
        campoEmailAluno.setPromptText("Email do aluno (para visualizar notas)");
        
        // ComboBox para selecionar turma
        ComboBox<String> turmaCombo = new ComboBox<>();
        turmaCombo.setPromptText("Selecione uma turma");
        
        // Carrega as turmas no ComboBox
        try {
            TurmaService turmaService = new TurmaService();
            var turmas = turmaService.obterTodasAsTurmas();
            if (turmas.isEmpty()) {
                turmaCombo.getItems().add("Nenhuma turma cadastrada");
                turmaCombo.setDisable(true);
            } else {
                turmas.forEach(turma -> 
                    turmaCombo.getItems().add(turma.id() + " - " + turma.nome())
                );
                turmaCombo.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            turmaCombo.getItems().add("Erro ao carregar turmas");
            turmaCombo.setDisable(true);
        }
        
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(nome, 1, 0);
        grid.add(new Label("Idade:"), 0, 1);
        grid.add(campoIdade, 1, 1);
        grid.add(new Label("Nota (0-10):"), 0, 2);
        grid.add(campoNota, 1, 2);
        grid.add(new Label("Email do Aluno:"), 0, 3);
        grid.add(campoEmailAluno, 1, 3);
        grid.add(new Label("Turma:"), 0, 4);
        grid.add(turmaCombo, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String nomeTurma = turmaCombo.getValue();
                int turmaId = 0;
                if (nomeTurma != null && !nomeTurma.contains("Nenhuma") && !nomeTurma.contains("Erro")) {
                    try {
                        turmaId = Integer.parseInt(nomeTurma.split(" - ")[0]);
                    } catch (NumberFormatException e) {
                        turmaId = 0;
                    }
                }
                
                int idadeValue = 15;
                double notaValue = 5.0;
                String emailAluno = campoEmailAluno.getText().trim();
                
                try {
                    if (!campoIdade.getText().isEmpty()) {
                        idadeValue = Integer.parseInt(campoIdade.getText());
                    }
                    if (!campoNota.getText().isEmpty()) {
                        notaValue = Double.parseDouble(campoNota.getText());
                    }
                } catch (NumberFormatException ex) {
                    // Mantém valores padrão
                }
                
                return new Aluno(0, nome.getText(), idadeValue, notaValue, turmaId, emailAluno);
            }
            return null;
        });
        
        Optional<Aluno> result = dialog.showAndWait();
        result.ifPresent(aluno -> {
            if (aluno.nome().isEmpty()) {
                mostrarAlerta("Erro", "Nome não pode estar vazio!");
                return;
            }
            if (aluno.turmaId() == 0) {
                mostrarAlerta("Aviso", "Nenhuma turma selecionada. Atribua uma turma ao aluno!");
                return;
            }
            alunoDAO.criar(aluno);
            atualizarTabela();
            mostrarInfo("Sucesso", "Aluno cadastrado com sucesso!");
        });
    }
    
    private void editarAlunoSelecionado() {
        AlunoTableView selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Atenção", "Selecione um aluno para editar!");
            return;
        }
        
        Dialog<Aluno> dialog = new Dialog<>();
        dialog.setTitle("Editar Aluno");
        dialog.setHeaderText("Edite os dados do aluno");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nome = new TextField(selecionado.getNome());
        
        TextField campoIdade = new TextField(String.valueOf(selecionado.getIdade()));
        
        TextField campoNota = new TextField(String.valueOf(selecionado.getNota()));
        
        TextField campoEmailAluno = new TextField(selecionado.getEmailAluno());
        campoEmailAluno.setPromptText("Email do aluno");
        
        // ComboBox para selecionar turma
        ComboBox<String> turmaCombo = new ComboBox<>();
        turmaCombo.setPromptText("Selecione uma turma");
        
        // Carrega as turmas no ComboBox
        try {
            TurmaService turmaService = new TurmaService();
            var turmas = turmaService.obterTodasAsTurmas();
            if (turmas.isEmpty()) {
                turmaCombo.getItems().add("Nenhuma turma cadastrada");
                turmaCombo.setDisable(true);
            } else {
                turmas.forEach(turma -> 
                    turmaCombo.getItems().add(turma.id() + " - " + turma.nome())
                );
                turmaCombo.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            turmaCombo.getItems().add("Erro ao carregar turmas");
            turmaCombo.setDisable(true);
        }
        
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(nome, 1, 0);
        grid.add(new Label("Idade:"), 0, 1);
        grid.add(campoIdade, 1, 1);
        grid.add(new Label("Nota (0-10):"), 0, 2);
        grid.add(campoNota, 1, 2);
        grid.add(new Label("Email do Aluno:"), 0, 3);
        grid.add(campoEmailAluno, 1, 3);
        grid.add(new Label("Turma:"), 0, 4);
        grid.add(turmaCombo, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String nomeTurma = turmaCombo.getValue();
                int turmaId = 0;
                if (nomeTurma != null && !nomeTurma.contains("Nenhuma") && !nomeTurma.contains("Erro")) {
                    try {
                        turmaId = Integer.parseInt(nomeTurma.split(" - ")[0]);
                    } catch (NumberFormatException e) {
                        turmaId = 0;
                    }
                }
                
                int idadeValue = selecionado.getIdade();
                double notaValue = selecionado.getNota();
                String emailAluno = campoEmailAluno.getText().trim();
                
                try {
                    if (!campoIdade.getText().isEmpty()) {
                        idadeValue = Integer.parseInt(campoIdade.getText());
                    }
                    if (!campoNota.getText().isEmpty()) {
                        notaValue = Double.parseDouble(campoNota.getText());
                    }
                } catch (NumberFormatException ex) {
                    // Mantém valores atuais
                }
                
                return new Aluno(selecionado.getId(), nome.getText(), idadeValue, notaValue, turmaId, emailAluno);
            }
            return null;
        });
        
        Optional<Aluno> result = dialog.showAndWait();
        result.ifPresent(aluno -> {
            alunoDAO.atualizar(aluno);
            atualizarTabela();
            mostrarInfo("Sucesso", "Aluno atualizado com sucesso!");
        });
    }
    
    private void deletarAlunoSelecionado() {
        AlunoTableView selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Atenção", "Selecione um aluno para deletar!");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Deleção");
        alert.setHeaderText("Tem certeza que deseja deletar este aluno?");
        alert.setContentText("Aluno: " + selecionado.getNome());
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            alunoDAO.deletar(selecionado.getId());
            atualizarTabela();
            mostrarInfo("Sucesso", "Aluno deletado com sucesso!");
        }
    }
    
    private void atualizarTabela() {
        tabela.getItems().clear();
        
        // Se o usuário logado é aluno, mostra apenas seus próprios dados
        if (usuarioLogado.isAluno()) {
            var alunosDoBanco = alunoDAO.lerPorEmailAluno(usuarioLogado.email());
            for (Aluno aluno : alunosDoBanco) {
                tabela.getItems().add(new AlunoTableView(aluno));
            }
        } else {
            // Se é professor ou coordenador, mostra alunos conforme filtro de turma
            if (turmaIdSelecionada == -1) {
                // Mostrar todos os alunos
                for (Aluno aluno : alunoDAO.lerTodos()) {
                    tabela.getItems().add(new AlunoTableView(aluno));
                }
            } else {
                // Mostrar apenas alunos da turma selecionada
                for (Aluno aluno : alunoDAO.lerPorTurma(turmaIdSelecionada)) {
                    tabela.getItems().add(new AlunoTableView(aluno));
                }
            }
        }
        atualizarEstatisticas();
    }
    
    private void atualizarEstatisticas() {
        // Obter a lista de alunos visíveis na tabela
        List<Aluno> alunosVisiveis = new java.util.ArrayList<>();
        for (AlunoTableView alunoView : tabela.getItems()) {
            alunosVisiveis.add(new Aluno(
                alunoView.getId(),
                alunoView.getNome(),
                alunoView.getIdade(),
                alunoView.getNota(),
                0,
                ""
            ));
        }
        
        // Atualizar estatísticas baseado nos alunos visíveis
        labelMediaGeral.setText(String.format("%.2f", estatisticaService.getMediaGeral(alunosVisiveis)));
        labelMaiorNota.setText(String.format("%.2f", estatisticaService.getMaiorNota(alunosVisiveis)));
        labelMenorNota.setText(String.format("%.2f", estatisticaService.getMenorNota(alunosVisiveis)));
        labelAprovados.setText(String.valueOf(estatisticaService.getAlunosAprovados(alunosVisiveis)));
        labelReprovados.setText(String.valueOf(estatisticaService.getAlunosReprovados(alunosVisiveis)));
        labelTaxaAprovacao.setText(String.format("%.2f%%", estatisticaService.getPorcentagemAprovacao(alunosVisiveis)));
    }
    
    private void exportarRelatorio(String tipo) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Relatório");
        
        if (tipo.equals("csv")) {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            fileChooser.setInitialFileName("relatorio_alunos.csv");
        } else {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            fileChooser.setInitialFileName("relatorio_alunos.txt");
        }
        
        File file = fileChooser.showSaveDialog(tabela.getScene().getWindow());
        if (file != null) {
            try {
                if (tipo.equals("csv")) {
                    relatorioService.exportarCSV(file.getAbsolutePath());
                } else {
                    relatorioService.exportarTXT(file.getAbsolutePath());
                }
                mostrarInfo("Sucesso", "Relatório exportado para: " + file.getName());
            } catch (Exception e) {
                mostrarAlerta("Erro", "Erro ao exportar relatório: " + e.getMessage());
            }
        }
    }
    
    private void fazerBackup() {
        try {
            alunoDAO.fazerBackup();
            mostrarInfo("Sucesso", "Backup realizado com sucesso!");
        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao fazer backup: " + e.getMessage());
        }
    }
    
    private void mostraDialogoSobre() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sobre");
        alert.setHeaderText("Gestão de Turma - Sala de Aula Digital");
        alert.setContentText("Versão 1.0\nSistema de Gerenciamento de Alunos e Notas\n\n" +
            "Stack: JavaFX 21 | SQLite | Maven | Java 21\n" +
            "Desenvolvido para uso offline em salas de aula");
        alert.showAndWait();
    }
    
    private void abrirLegendasAjuda() {
        try {
            LegendasAjuda legendas = new LegendasAjuda();
            legendas.show();
        } catch (Exception e) {
            mostrarAlerta("Erro", "Erro ao abrir legendas: " + e.getMessage());
        }
    }
    
    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
    
    private void mostrarInfo(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * Classe auxiliar para representar Aluno na TableView
     */
    public static class AlunoTableView {
        private final int id;
        private final String nome;
        private final int idade;
        private final double nota;
        private final String status;
        private final String desempenho;
        private final String emailAluno;
        
        public AlunoTableView(Aluno aluno) {
            this.id = aluno.id();
            this.nome = aluno.nome();
            this.idade = aluno.idade();
            this.nota = aluno.nota();
            this.status = aluno.isAprovado() ? "Aprovado" : "Reprovado";
            this.desempenho = aluno.getFaixaDesempenho();
            this.emailAluno = aluno.emailAluno();
        }
        
        public int getId() { return id; }
        public String getNome() { return nome; }
        public int getIdade() { return idade; }
        public double getNota() { return nota; }
        public String getStatus() { return status; }
        public String getDesempenho() { return desempenho; }
        public String getEmailAluno() { return emailAluno; }
    }
    
    /**
     * Atualiza alunos órfãos (sem email preenchido) associando-os ao usuário logado
     * Isso resolve o problema de alunos criados antes da funcionalidade de email existir
     */
    private void atualizarAlunosOrfaos() {
        try {
            // Buscar todos os alunos e atualizar aqueles sem email
            List<Aluno> todoAlunos = alunoDAO.lerTodos();
            for (Aluno aluno : todoAlunos) {
                if (aluno.emailAluno() == null || aluno.emailAluno().isEmpty() || aluno.emailAluno().equals("")) {
                    // Atualizar o aluno com o email do usuário logado
                    Aluno alunoAtualizado = new Aluno(
                        aluno.id(),
                        aluno.nome(),
                        aluno.idade(),
                        aluno.nota(),
                        aluno.turmaId(),
                        usuarioLogado.email()
                    );
                    alunoDAO.atualizar(alunoAtualizado);
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao atualizar alunos órfãos: " + e.getMessage());
        }
    }
}

