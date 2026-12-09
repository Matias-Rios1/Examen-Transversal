package cl.duoc.eft.verdeurbano.app;

import cl.duoc.eft.verdeurbano.controller.MainController;
import cl.duoc.eft.verdeurbano.dao.MySqlDao;
import cl.duoc.eft.verdeurbano.repository.OrdenJardineriaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        OrdenJardineriaRepository repository = new OrdenJardineriaRepository(new MySqlDao());

        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/eft/verdeurbano/view/Main-view.fxml"));
        loader.setControllerFactory(clase -> new MainController(repository));

        Scene scene = new Scene(loader.load());
        stage.setScene(scene);
        stage.setTitle("Verde Urbano");
        stage.show();
    }

    public static void main(String[] args) {launch(args);}
}
