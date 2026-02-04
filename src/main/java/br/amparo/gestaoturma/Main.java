package br.amparo.gestaoturma;

import br.amparo.gestaoturma.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe principal que inicia a aplicação
 * Abre a tela de login
 */
public class Main extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        LoginView loginView = new LoginView();
        loginView.start(stage);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
