package cl.cinelab;

import cl.cinelab.controller.PrincipalController;
import cl.cinelab.dao.impl.ClienteDAOImpl;
import cl.cinelab.dao.impl.EquipoDAOImpl;
import cl.cinelab.repository.InventarioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/principal.fxml"));
        Parent raiz = loader.load();

        InventarioRepository repositorio = new InventarioRepository(new EquipoDAOImpl(), new ClienteDAOImpl());
        PrincipalController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        Scene escena = new Scene(raiz, 1150, 680);
        escena.getStylesheets().add(getClass().getResource("/css/cinelab.css").toExternalForm());
        stage.setTitle("CineLab Rental - Inventario audiovisual");
        stage.setMinWidth(900);
        stage.setMinHeight(520);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
