package br.amparo.gestaoturma.view.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Componente de teclado numérico para entrada de números
 * Usado para idade e notas na aplicação
 */
public class NumericKeypad {
    private StringBuilder valor = new StringBuilder();
    private final double limite;
    private final int casasDecimais;
    private Runnable aoConfirmar;
    private Stage stage;
    private Label displayLabel;
    
    /**
     * Cria um teclado numérico
     * @param limite Valor máximo permitido
     * @param casasDecimais Número de casas decimais (0 para inteiros)
     */
    public NumericKeypad(double limite, int casasDecimais) {
        this.limite = limite;
        this.casasDecimais = casasDecimais;
    }
    
    /**
     * Define a ação executada quando confirmado
     */
    public void setAoConfirmar(Runnable acao) {
        this.aoConfirmar = acao;
    }
    
    /**
     * Retorna o valor digitado
     */
    public double getValor() {
        if (valor.length() == 0) {
            return 0;
        }
        return Double.parseDouble(valor.toString());
    }
    
    /**
     * Retorna o valor como String
     */
    public String getValorString() {
        return valor.toString();
    }
    
    /**
     * Define um valor inicial
     */
    public void setValor(double valor) {
        this.valor = new StringBuilder(String.valueOf(valor));
        atualizarDisplay();
    }
    
    /**
     * Mostra o teclado em uma janela modal
     */
    public void mostrar(Stage proprietario) {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(proprietario);
        stage.setTitle("Teclado Numérico");
        stage.setResizable(false);
        
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");
        root.setAlignment(Pos.TOP_CENTER);
        
        // Display
        displayLabel = new Label(valor.toString().isEmpty() ? "0" : valor.toString());
        displayLabel.setFont(Font.font("Segoe UI", 28));
        displayLabel.setStyle("-fx-background-color: #ffffff; -fx-padding: 15; -fx-border-color: #ccc; -fx-border-radius: 5;");
        displayLabel.setMinWidth(250);
        displayLabel.setAlignment(Pos.CENTER_RIGHT);
        
        // Teclado
        GridPane teclado = criarTeclado();
        
        root.getChildren().addAll(displayLabel, teclado);
        
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.showAndWait();
    }
    
    /**
     * Cria o grid do teclado
     */
    private GridPane criarTeclado() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        
        // Botões de números
        int botaoWidth = 60;
        for (int i = 1; i <= 9; i++) {
            Button btn = criarBotaoNumero(i, botaoWidth);
            int row = (9 - i) / 3;
            int col = (9 - i) % 3;
            grid.add(btn, col, row);
        }
        
        // Botão 0
        Button btn0 = criarBotaoNumero(0, botaoWidth);
        grid.add(btn0, 1, 3);
        
        // Botão ponto decimal
        Button btnPonto = new Button(".");
        btnPonto.setPrefSize(botaoWidth, botaoWidth);
        btnPonto.setFont(Font.font("Segoe UI", 16));
        btnPonto.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        btnPonto.setOnAction(e -> adicionarDecimal());
        grid.add(btnPonto, 0, 3);
        
        // Botão deletar
        Button btnDel = new Button("⌫");
        btnDel.setPrefSize(botaoWidth, botaoWidth);
        btnDel.setFont(Font.font("Segoe UI", 16));
        btnDel.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnDel.setOnAction(e -> deletarUltimo());
        grid.add(btnDel, 2, 3);
        
        // Botão Limpar
        Button btnLimpar = new Button("Limpar");
        btnLimpar.setPrefWidth(botaoWidth * 3 + 20);
        btnLimpar.setFont(Font.font("Segoe UI", 12));
        btnLimpar.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLimpar.setOnAction(e -> limpar());
        grid.add(btnLimpar, 0, 4);
        GridPane.setColumnSpan(btnLimpar, 3);
        
        // Botão Confirmar
        Button btnConfirmar = new Button("Confirmar");
        btnConfirmar.setPrefWidth(botaoWidth * 3 + 20);
        btnConfirmar.setFont(Font.font("Segoe UI", 12));
        btnConfirmar.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        btnConfirmar.setOnAction(e -> confirmar());
        grid.add(btnConfirmar, 0, 5);
        GridPane.setColumnSpan(btnConfirmar, 3);
        
        // Botão Cancelar
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(botaoWidth * 3 + 20);
        btnCancelar.setFont(Font.font("Segoe UI", 12));
        btnCancelar.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setOnAction(e -> cancelar());
        grid.add(btnCancelar, 0, 6);
        GridPane.setColumnSpan(btnCancelar, 3);
        
        return grid;
    }
    
    /**
     * Cria um botão de número
     */
    private Button criarBotaoNumero(int numero, int tamanho) {
        Button btn = new Button(String.valueOf(numero));
        btn.setPrefSize(tamanho, tamanho);
        btn.setFont(Font.font("Segoe UI", 16));
        btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        btn.setOnAction(e -> adicionarNumero(numero));
        return btn;
    }
    
    /**
     * Adiciona um número ao valor
     */
    private void adicionarNumero(int numero) {
        String atual = valor.toString();
        
        // Verifica se há ponto decimal
        boolean temPonto = atual.contains(".");
        int indiceDecimal = temPonto ? atual.indexOf(".") : -1;
        
        // Se tem ponto, verifica casas decimais
        if (temPonto) {
            int casasAtuais = atual.length() - indiceDecimal - 1;
            if (casasAtuais >= casasDecimais) {
                return; // Já atingiu o limite de casas decimais
            }
        }
        
        String novo = atual + numero;
        double novoValor = Double.parseDouble(novo);
        
        if (novoValor <= limite) {
            valor.append(numero);
            atualizarDisplay();
        }
    }
    
    /**
     * Adiciona ponto decimal
     */
    private void adicionarDecimal() {
        if (casasDecimais == 0) {
            return; // Não permite decimais
        }
        
        String atual = valor.toString();
        if (!atual.contains(".") && !atual.isEmpty()) {
            valor.append(".");
            atualizarDisplay();
        }
    }
    
    /**
     * Deleta o último caractere
     */
    private void deletarUltimo() {
        if (valor.length() > 0) {
            valor.deleteCharAt(valor.length() - 1);
            atualizarDisplay();
        }
    }
    
    /**
     * Limpa o valor
     */
    private void limpar() {
        valor = new StringBuilder();
        atualizarDisplay();
    }
    
    /**
     * Confirma a entrada
     */
    private void confirmar() {
        if (valor.length() == 0 || (valor.toString().endsWith(".") && casasDecimais > 0)) {
            return;
        }
        
        if (aoConfirmar != null) {
            aoConfirmar.run();
        }
        stage.close();
    }
    
    /**
     * Cancela a entrada
     */
    private void cancelar() {
        valor = new StringBuilder();
        stage.close();
    }
    
    /**
     * Atualiza o display
     */
    private void atualizarDisplay() {
        displayLabel.setText(valor.toString().isEmpty() ? "0" : valor.toString());
    }
}
