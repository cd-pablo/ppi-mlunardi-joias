package mlunardi;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

public class TelaPrincipal extends Application {

    private Administrador admin = new Administrador("admin", "1234");
    private int tentativas = 3;
    private Image logo;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage palcoPrincipal) throws Exception {

        palcoPrincipal.setTitle("MLunardi Jóias | Gestão");
        palcoPrincipal.setMinWidth(460);
        palcoPrincipal.setMinHeight(360);
        logo = new Image(TelaPrincipal.class.getResourceAsStream("logo.png"));
        palcoPrincipal.getIcons().add(logo);
        mostrarLogin(palcoPrincipal);
        palcoPrincipal.show();
    }

    private void mostrarLogin(Stage palco) {

        ImageView marca = marca();
        Label titulo = new Label("Acesso ao sistema");
        TextField campoLogin = new TextField();
        campoLogin.setPromptText("Login");
        PasswordField campoSenha = new PasswordField();
        campoSenha.setPromptText("Senha");
        Button botaoEntrar = new Button("Entrar");

        botaoEntrar.setOnAction(evento -> {

            try {
                new ConexaoBanco().conectar().close();
            } catch (Exception e) {
                alerta(Alert.AlertType.ERROR, "Não foi possível conectar ao banco de dados!");
                return;
            }

            if (admin.autenticar(campoLogin.getText(), campoSenha.getText())) {
                mostrarMenu(palco);
            } else {
                tentativas--;
                campoSenha.clear();

                if (tentativas > 0) {
                    alerta(Alert.AlertType.WARNING, "Login ou senha incorretos! Tentativas restantes: " + tentativas);
                } else {
                    alerta(Alert.AlertType.ERROR, "Número máximo de tentativas excedido!");
                    Platform.exit();
                }
            }
        });

        VBox layout = new VBox(14, marca, titulo, campoLogin, campoSenha, botaoEntrar);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(estiloTela());

        palco.setScene(new Scene(layout, 460, 360, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarMenu(Stage palco) {

        ImageView marca = marca();
        Label titulo = new Label("Gestão da loja");
        Button botaoProdutos = new Button("Produtos");
        Button botaoClientes = new Button("Clientes");
        Button botaoVendas = new Button("Vendas");
        Button botaoSair = new Button("Sair");

        botaoProdutos.setPrefWidth(150);
        botaoClientes.setPrefWidth(150);
        botaoVendas.setPrefWidth(150);
        botaoSair.setPrefWidth(150);

        VBox layout = new VBox(14, marca, titulo, botaoProdutos, botaoClientes, botaoVendas, botaoSair);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(estiloTela());

        Scene cenaMenu = new Scene(layout, 480, 420, javafx.scene.paint.Color.web("#eaf4ff"));

        botaoProdutos.setOnAction(e -> new TelaProdutos().mostrarMenu(palco, cenaMenu));
        botaoClientes.setOnAction(e -> new TelaClientes().mostrarMenu(palco, cenaMenu));
        botaoVendas.setOnAction(e -> new TelaVendas().mostrarMenu(palco, cenaMenu));
        botaoSair.setOnAction(e -> palco.close());

        palco.setScene(cenaMenu);
    }

    private void alerta(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private ImageView marca() {
        ImageView marca = new ImageView(logo);
        marca.setFitWidth(110);
        marca.setFitHeight(110);
        marca.setPreserveRatio(true);
        return marca;
    }

    private String estiloTela() {
        return "-fx-padding: 28; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);";
    }
}
