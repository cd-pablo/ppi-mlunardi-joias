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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;

class TelaVendas {

    private DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private VendaDAO vendaDAO = new VendaDAO();
    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();

    void mostrarMenu(Stage palco, Scene cenaMenu) {

        Label titulo = new Label("Vendas");
        Button botaoRegistrar = new Button("Registrar venda");
        Button botaoRemover = new Button("Remover venda");
        Button botaoAlterar = new Button("Alterar venda");
        Button botaoBuscar = new Button("Buscar venda");
        Button botaoListar = new Button("Listar vendas");
        Button botaoVoltar = new Button("Voltar");

        botaoRegistrar.setPrefWidth(220);
        botaoRemover.setPrefWidth(220);
        botaoAlterar.setPrefWidth(220);
        botaoBuscar.setPrefWidth(220);
        botaoListar.setPrefWidth(220);
        botaoVoltar.setPrefWidth(220);

        VBox layout = new VBox(10, titulo, botaoRegistrar, botaoRemover, botaoAlterar,
                botaoBuscar, botaoListar, botaoVoltar);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        Scene cenaVendas = new Scene(layout, 400, 380, javafx.scene.paint.Color.web("#eaf4ff"));

        botaoRegistrar.setOnAction(e -> mostrarRegistro(palco, cenaVendas));
        botaoRemover.setOnAction(e -> mostrarRemover(palco, cenaVendas));
        botaoAlterar.setOnAction(e -> mostrarAlterar(palco, cenaVendas, null));
        botaoBuscar.setOnAction(e -> mostrarBuscar(palco, cenaVendas));
        botaoListar.setOnAction(e -> mostrarListar(palco, cenaVendas));
        botaoVoltar.setOnAction(e -> palco.setScene(cenaMenu));

        palco.setScene(cenaVendas);
    }

    private void mostrarRegistro(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Registrar venda");
        TextField campoDocumento = campo("CPF ou CNPJ do cliente");
        TextField campoProduto = campo("Código do produto");
        TextField campoQuantidade = campo("Quantidade");
        TextField campoParcelas = campo("Parcelas (0 = à vista)");
        TextField campoData = campo("Data (dd/mm/aaaa) - vazio = hoje");
        Button botaoRegistrar = new Button("Registrar venda");
        Button botaoVoltar = new Button("Voltar");

        botaoRegistrar.setOnAction(evento -> {
            try {
                String documento = soNumeros(campoDocumento.getText().trim());
                long codigoProduto = Long.parseLong(campoProduto.getText().trim());
                int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
                int parcelas = Integer.parseInt(campoParcelas.getText().trim());

                LocalDate data = LocalDate.now();
                if (!campoData.getText().trim().isEmpty()) {
                    data = LocalDate.parse(campoData.getText().trim(), formatoData);
                }

                if (quantidade <= 0 || parcelas < 0) {
                    alerta(Alert.AlertType.WARNING, "A quantidade deve ser maior que zero e as parcelas não podem ser negativas!");
                    return;
                }

                Cliente cliente = clienteDAO.buscarPorDocumento(documento);

                if (cliente == null) {
                    alerta(Alert.AlertType.WARNING, "Cliente não encontrado!");
                    return;
                }

                Produto produto = produtoDAO.buscarPorCodigo(codigoProduto);

                if (produto == null) {
                    alerta(Alert.AlertType.WARNING, "Produto não encontrado!");
                    return;
                }

                if (produto.getQuantidade() < quantidade) {
                    alerta(Alert.AlertType.WARNING, "Estoque insuficiente! Disponível: " + produto.getQuantidade());
                    return;
                }

                double valorTotal = Math.round(produto.getValorFinal() * quantidade * 100) / 100.0;

                int idCliente = (int) cliente.getCodigo();
                int idProduto = produtoDAO.buscarIdProduto(codigoProduto);

                if (vendaDAO.cadastrar(idProduto, idCliente, valorTotal, parcelas, data)) {

                    produtoDAO.atualizarQuantidade(codigoProduto, produto.getQuantidade() - quantidade);

                    alerta(Alert.AlertType.INFORMATION, "Venda registrada com sucesso!\nValor total: R$ "
                            + String.format("%.2f", valorTotal));

                    campoDocumento.clear();
                    campoProduto.clear();
                    campoQuantidade.clear();
                    campoParcelas.clear();
                    campoData.clear();
                } else {
                    alerta(Alert.AlertType.ERROR, "Não foi possível registrar a venda!");
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código do produto, quantidade e parcelas devem ser números inteiros!");
            } catch (DateTimeParseException e) {
                alerta(Alert.AlertType.ERROR, "Data inválida! Use o formato dd/mm/aaaa.");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoRegistrar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoDocumento, campoProduto, campoQuantidade,
                campoParcelas, campoData, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 430, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarRemover(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Remover venda");
        TextField campoId = campo("Código da venda");
        Button botaoRemover = new Button("Remover");
        Button botaoVoltar = new Button("Voltar");

        botaoRemover.setOnAction(evento -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());

                if (vendaDAO.buscarPorId(id) == null) {
                    alerta(Alert.AlertType.WARNING, "Venda não encontrada!");
                    return;
                }

                if (excluirVenda(id)) {
                    campoId.clear();
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código da venda inválido!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoRemover, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoId, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarAlterar(Stage palco, Scene cenaVoltar, Venda vendaEscolhida) {

        Label titulo = new Label("Alterar venda");
        TextField campoId = campo("Código da venda a alterar");
        TextField campoValor = campo("Novo valor total (R$)");
        TextField campoParcelas = campo("Novas parcelas");
        TextField campoData = campo("Nova data (dd/mm/aaaa)");
        Button botaoAlterar = new Button("Alterar");
        Button botaoVoltar = new Button("Voltar");

        if (vendaEscolhida != null) {
            campoId.setText(String.valueOf(vendaEscolhida.getId()));
            campoId.setEditable(false);
            campoValor.setText(String.format("%.2f", vendaEscolhida.getValor()));
            campoParcelas.setText(String.valueOf(vendaEscolhida.getParcelas()));
            campoData.setText(vendaEscolhida.getData().format(formatoData));
        }

        botaoAlterar.setOnAction(evento -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());
                double valor = Double.parseDouble(campoValor.getText().trim().replace(",", "."));
                int parcelas = Integer.parseInt(campoParcelas.getText().trim());
                LocalDate data = LocalDate.parse(campoData.getText().trim(), formatoData);

                if (valor < 0 || parcelas < 0) {
                    alerta(Alert.AlertType.WARNING, "O valor e as parcelas não podem ser negativos!");
                    return;
                }

                if (vendaDAO.editar(id, valor, parcelas, data)) {
                    alerta(Alert.AlertType.INFORMATION, "Venda alterada com sucesso!");
                } else {
                    alerta(Alert.AlertType.WARNING, "Venda não encontrada!");
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código, valor e parcelas devem ser números!");
            } catch (DateTimeParseException e) {
                alerta(Alert.AlertType.ERROR, "Data inválida! Use o formato dd/mm/aaaa.");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoAlterar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoId, campoValor, campoParcelas, campoData, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 380, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarBuscar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Buscar venda");
        TextField campoId = campo("Código da venda");
        Button botaoBuscar = new Button("Buscar");
        Button botaoVoltar = new Button("Voltar");

        botaoBuscar.setOnAction(evento -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());
                mostrarResultadoBusca(palco, cenaVoltar, id);

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código da venda inválido!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoBuscar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoId, botoes);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarResultadoBusca(Stage palco, Scene cenaVoltar, int id) {

        Label titulo = new Label("Resultado da busca");
        Button botaoVoltar = new Button("Voltar");

        Venda venda = vendaDAO.buscarPorId(id);

        VBox layout;

        if (venda == null) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Venda não encontrada!"));
        } else {
            HBox cabecalho = new HBox(10, coluna("Venda", 50), coluna("Produto", 150), coluna("Cliente", 130),
                    coluna("Valor", 90), coluna("Parcelas", 60), coluna("Data", 90),
                    coluna("Ações", 130));

            layout = new VBox(10, titulo, botaoVoltar, cabecalho, linhaVenda(venda, palco, cenaVoltar));
        }

        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 900, 400, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarListar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Lista de vendas");
        Button botaoVoltar = new Button("Voltar");

        ArrayList<Venda> vendas = vendaDAO.listar();

        VBox layout;

        if (vendas.isEmpty()) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Nenhuma venda registrada!"));
        } else {
            HBox[] linhas = new HBox[vendas.size()];

            for (int i = 0; i < vendas.size(); i++) {
                linhas[i] = linhaVenda(vendas.get(i), palco, cenaVoltar);
            }

            HBox cabecalho = new HBox(10, coluna("Venda", 50), coluna("Produto", 150), coluna("Cliente", 130),
                    coluna("Valor", 90), coluna("Parcelas", 60), coluna("Data", 90),
                    coluna("Ações", 130));

            layout = new VBox(10, titulo, botaoVoltar, cabecalho, new VBox(10, linhas));
        }

        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);");

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 900, 500, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private HBox linhaVenda(Venda v, Stage palco, Scene cenaVoltar) {

        Button botaoEditar = new Button("Editar");
        Button botaoExcluir = new Button("Excluir");

        botaoEditar.setOnAction(e -> mostrarAlterar(palco, cenaVoltar, v));

        botaoExcluir.setOnAction(e -> {
            if (excluirVenda(v.getId())) {
                palco.setScene(cenaVoltar);
            }
        });

        return new HBox(10,
                coluna(String.valueOf(v.getId()), 50),
                coluna(v.getProduto(), 150),
                coluna(v.getCliente(), 130),
                coluna("R$ " + String.format("%.2f", v.getValor()), 90),
                coluna(String.valueOf(v.getParcelas()), 60),
                coluna(v.getData().format(formatoData), 90),
                new HBox(5, botaoEditar, botaoExcluir));
    }

    private boolean excluirVenda(int id) {

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Tem certeza que deseja excluir a venda " + id + "?");
        confirmacao.setHeaderText(null);

        if (confirmacao.showAndWait().get() != ButtonType.OK) {
            return false;
        }

        if (vendaDAO.deletar(id)) {
            alerta(Alert.AlertType.INFORMATION, "Venda removida com sucesso!");
            return true;
        }

        alerta(Alert.AlertType.ERROR, "Não foi possível remover a venda!");
        return false;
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
