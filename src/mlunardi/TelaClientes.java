package mlunardi;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

class TelaClientes {

    private ClienteDAO dao = new ClienteDAO();

    void mostrarMenu(Stage palco, Scene cenaMenu) {

        Label titulo = new Label("Clientes");
        Button botaoCadastrar = new Button("Cadastrar cliente");
        Button botaoRemover = new Button("Remover cliente");
        Button botaoAlterar = new Button("Alterar cliente");
        Button botaoBuscar = new Button("Buscar cliente");
        Button botaoListar = new Button("Listar clientes");
        Button botaoVoltar = new Button("Voltar");

        botaoCadastrar.setPrefWidth(220);
        botaoRemover.setPrefWidth(220);
        botaoAlterar.setPrefWidth(220);
        botaoBuscar.setPrefWidth(220);
        botaoListar.setPrefWidth(220);
        botaoVoltar.setPrefWidth(220);

        VBox layout = new VBox(10, titulo, botaoCadastrar, botaoRemover, botaoAlterar,
                botaoBuscar, botaoListar, botaoVoltar);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        Scene cenaClientes = new Scene(layout, 400, 380, javafx.scene.paint.Color.web("#eaf4ff"));

        botaoCadastrar.setOnAction(e -> mostrarCadastro(palco, cenaClientes));
        botaoRemover.setOnAction(e -> mostrarRemover(palco, cenaClientes));
        botaoAlterar.setOnAction(e -> mostrarAlterar(palco, cenaClientes, null));
        botaoBuscar.setOnAction(e -> mostrarBuscar(palco, cenaClientes));
        botaoListar.setOnAction(e -> mostrarListar(palco, cenaClientes));
        botaoVoltar.setOnAction(e -> palco.setScene(cenaMenu));

        palco.setScene(cenaClientes);
    }

    private void mostrarCadastro(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Cadastrar cliente");
        TextField campoNome = campo("Nome");
        TextField campoDocumento = campo("CPF (11 dígitos) ou CNPJ (14 dígitos)");
        TextField campoEmpresa = campo("Nome da empresa (só para CNPJ)");
        TextField campoTelefone = campo("Telefone");
        TextField campoEmail = campo("E-mail");
        Button botaoCadastrar = new Button("Cadastrar");
        Button botaoVoltar = new Button("Voltar");

        botaoCadastrar.setOnAction(evento -> {

            Cliente cliente = montarCliente(campoNome, campoDocumento, campoEmpresa, campoTelefone, campoEmail);

            if (cliente == null) {
                return;
            }

            if (dao.cadastrar(cliente)) {
                alerta(Alert.AlertType.INFORMATION, "Cliente cadastrado com sucesso!");

                campoNome.clear();
                campoDocumento.clear();
                campoEmpresa.clear();
                campoTelefone.clear();
                campoEmail.clear();
            } else {
                alerta(Alert.AlertType.ERROR, "Não foi possível cadastrar!\nVerifique se o CPF/CNPJ já está cadastrado.");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoCadastrar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoNome, campoDocumento, campoEmpresa,
                campoTelefone, campoEmail, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 430, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarRemover(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Remover cliente");
        TextField campoDocumento = campo("CPF ou CNPJ do cliente");
        Button botaoRemover = new Button("Remover");
        Button botaoVoltar = new Button("Voltar");

        botaoRemover.setOnAction(evento -> {

            Cliente cliente = dao.buscarPorDocumento(soNumeros(campoDocumento.getText().trim()));

            if (cliente == null) {
                alerta(Alert.AlertType.WARNING, "Cliente não encontrado!");
                return;
            }

            if (excluirCliente(cliente)) {
                campoDocumento.clear();
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoRemover, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoDocumento, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarAlterar(Stage palco, Scene cenaVoltar, Cliente clienteEscolhido) {

        Label titulo = new Label("Alterar cliente");
        TextField campoDocumento = campo("CPF ou CNPJ do cliente a alterar");
        TextField campoNome = campo("Novo nome");
        TextField campoEmpresa = campo("Nova empresa (só para CNPJ)");
        TextField campoTelefone = campo("Novo telefone");
        TextField campoEmail = campo("Novo e-mail");
        Button botaoAlterar = new Button("Alterar");
        Button botaoVoltar = new Button("Voltar");

        if (clienteEscolhido != null) {
            campoNome.setText(clienteEscolhido.getNome());
            campoTelefone.setText(clienteEscolhido.getContato());
            campoEmail.setText(clienteEscolhido.getEmail());

            if (clienteEscolhido instanceof ClienteJuridico cj) {
                campoDocumento.setText(cj.getCnpj());
                campoEmpresa.setText(cj.getNomeEmpresa());
            } else if (clienteEscolhido instanceof ClienteComum cc) {
                campoDocumento.setText(cc.getCpf());
            }

            campoDocumento.setEditable(false);
        }

        botaoAlterar.setOnAction(evento -> {

            Cliente cliente = montarCliente(campoNome, campoDocumento, campoEmpresa, campoTelefone, campoEmail);

            if (cliente == null) {
                return;
            }

            if (dao.editar(cliente)) {
                alerta(Alert.AlertType.INFORMATION, "Cliente alterado com sucesso!");
            } else {
                alerta(Alert.AlertType.WARNING, "Cliente não encontrado!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoAlterar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoDocumento, campoNome, campoEmpresa,
                campoTelefone, campoEmail, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 430, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarBuscar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Buscar cliente");
        TextField campoDocumento = campo("CPF ou CNPJ do cliente");
        Button botaoBuscar = new Button("Buscar");
        Button botaoVoltar = new Button("Voltar");

        botaoBuscar.setOnAction(evento -> mostrarResultadoBusca(palco, cenaVoltar, soNumeros(campoDocumento.getText().trim())));

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoBuscar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoDocumento, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarResultadoBusca(Stage palco, Scene cenaVoltar, String documento) {

        Label titulo = new Label("Resultado da busca");
        Button botaoVoltar = new Button("Voltar");

        Cliente cliente = dao.buscarPorDocumento(documento);

        VBox layout;

        if (cliente == null) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Cliente não encontrado!"));
        } else {
            layout = new VBox(10, titulo, botaoVoltar, cabecalho(), linhaCliente(cliente, palco, cenaVoltar));
        }

        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 1000, 400, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarListar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Lista de clientes");
        Button botaoVoltar = new Button("Voltar");

        ArrayList<Cliente> clientes = dao.listar();

        VBox layout;

        if (clientes.isEmpty()) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Nenhum cliente cadastrado!"));
        } else {
            HBox[] linhas = new HBox[clientes.size()];

            for (int i = 0; i < clientes.size(); i++) {
                linhas[i] = linhaCliente(clientes.get(i), palco, cenaVoltar);
            }

            layout = new VBox(10, titulo, botaoVoltar, cabecalho(), new VBox(10, linhas));
        }

        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 1000, 500, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private HBox cabecalho() {
        return new HBox(10, coluna("Tipo", 70), coluna("Nome", 130), coluna("CPF / CNPJ", 120),
                coluna("Empresa", 120), coluna("Contato", 100), coluna("E-mail", 160),
                coluna("Ações", 130));
    }

    private HBox linhaCliente(Cliente c, Stage palco, Scene cenaVoltar) {

        String tipo = "";
        String documento = "";
        String empresa = "";

        if (c instanceof ClienteJuridico cj) {
            tipo = "Jurídico";
            documento = cj.getCnpj();
            empresa = cj.getNomeEmpresa();
        } else if (c instanceof ClienteComum cc) {
            tipo = "Comum";
            documento = cc.getCpf();
        }

        Button botaoEditar = new Button("Editar");
        Button botaoExcluir = new Button("Excluir");

        botaoEditar.setOnAction(e -> mostrarAlterar(palco, cenaVoltar, c));

        botaoExcluir.setOnAction(e -> {
            if (excluirCliente(c)) {
                palco.setScene(cenaVoltar);
            }
        });

        return new HBox(10,
                coluna(tipo, 70),
                coluna(c.getNome(), 130),
                coluna(documento, 120),
                coluna(empresa, 120),
                coluna(c.getContato(), 100),
                coluna(c.getEmail(), 160),
                new HBox(5, botaoEditar, botaoExcluir));
    }

    private boolean excluirCliente(Cliente cliente) {

        String documento = "";

        if (cliente instanceof ClienteJuridico cj) {
            documento = cj.getCnpj();
        } else if (cliente instanceof ClienteComum cc) {
            documento = cc.getCpf();
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Tem certeza que deseja excluir o cliente " + cliente.getNome() + "?");
        confirmacao.setHeaderText(null);

        if (confirmacao.showAndWait().get() != ButtonType.OK) {
            return false;
        }

        if (dao.deletar(documento)) {
            alerta(Alert.AlertType.INFORMATION, "Cliente removido com sucesso!");
            return true;
        }

        alerta(Alert.AlertType.ERROR, "Não foi possível remover!\nO cliente pode ter vendas registradas.");
        return false;
    }

    private Cliente montarCliente(TextField campoNome, TextField campoDocumento, TextField campoEmpresa,
                                  TextField campoTelefone, TextField campoEmail) {

        String nome = campoNome.getText().trim();
        String documento = soNumeros(campoDocumento.getText().trim());
        String empresa = campoEmpresa.getText().trim();
        String telefone = campoTelefone.getText().trim();
        String email = campoEmail.getText().trim();

        if (nome.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Digite o nome do cliente!");
            return null;
        }

        if (!email.isEmpty() && !email.contains("@")) {
            alerta(Alert.AlertType.WARNING, "E-mail inválido!");
            return null;
        }

        if (documento.length() == 14) {
            if (empresa.isEmpty()) {
                alerta(Alert.AlertType.WARNING, "Para CNPJ, digite o nome da empresa!");
                return null;
            }
            return new ClienteJuridico(nome, 0, telefone, email, empresa, documento);
        }

        if (documento.length() == 11) {
            return new ClienteComum(nome, 0, telefone, email, documento);
        }

        alerta(Alert.AlertType.WARNING, "Digite um CPF (11 dígitos) ou um CNPJ (14 dígitos)!");
        return null;
    }

    private String soNumeros(String documento) {
        return documento.replace(".", "").replace("-", "").replace("/", "").replace(" ", "");
    }

    private Label coluna(String conteudo, int largura) {
        Label label = new Label(conteudo);
        label.setMinWidth(largura);
        label.setPrefWidth(largura);
        label.setMaxWidth(largura);
        return label;
    }

    private TextField campo(String dica) {
        TextField campo = new TextField();
        campo.setPromptText(dica);
        return campo;
    }

    private void alerta(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
