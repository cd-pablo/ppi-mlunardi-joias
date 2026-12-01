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

class TelaProdutos {

    private ProdutoDAO dao = new ProdutoDAO();

    void mostrarMenu(Stage palco, Scene cenaMenu) {

        Label titulo = new Label("Produtos");
        Button botaoCadastrar = new Button("Cadastrar produto");
        Button botaoRemover = new Button("Remover produto");
        Button botaoAlterar = new Button("Alterar produto");
        Button botaoBuscar = new Button("Buscar produto");
        Button botaoListar = new Button("Listar produtos");
        Button botaoBanho = new Button("Atualizar valor do banho");
        Button botaoCalculadora = new Button("Calcular preço do produto");
        Button botaoVoltar = new Button("Voltar");

        botaoCadastrar.setPrefWidth(220);
        botaoRemover.setPrefWidth(220);
        botaoAlterar.setPrefWidth(220);
        botaoBuscar.setPrefWidth(220);
        botaoListar.setPrefWidth(220);
        botaoBanho.setPrefWidth(220);
        botaoCalculadora.setPrefWidth(220);
        botaoVoltar.setPrefWidth(220);

        VBox layout = new VBox(10, titulo, botaoCadastrar, botaoRemover, botaoAlterar,
                botaoBuscar, botaoListar, botaoBanho, botaoCalculadora, botaoVoltar);
        layout.setStyle(estiloTela());

        Scene cenaProdutos = new Scene(layout, 400, 400, javafx.scene.paint.Color.web("#eaf4ff"));

        botaoCadastrar.setOnAction(e -> mostrarCadastro(palco, cenaProdutos));
        botaoRemover.setOnAction(e -> mostrarRemover(palco, cenaProdutos));
        botaoAlterar.setOnAction(e -> mostrarAlterar(palco, cenaProdutos, null));
        botaoBuscar.setOnAction(e -> mostrarBuscar(palco, cenaProdutos));
        botaoListar.setOnAction(e -> mostrarListar(palco, cenaProdutos));
        botaoBanho.setOnAction(e -> mostrarBanho(palco, cenaProdutos));
        botaoCalculadora.setOnAction(e -> mostrarCalculadora(palco, cenaProdutos));
        botaoVoltar.setOnAction(e -> palco.setScene(cenaMenu));

        palco.setScene(cenaProdutos);
    }

    private void mostrarCadastro(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Cadastrar produto");
        TextField campoNome = campo("Nome do produto");
        TextField campoFornecedor = campo("Fornecedor");
        TextField campoCodigo = campo("Código");
        TextField campoPeso = campo("Peso (g)");
        TextField campoQuantidade = campo("Quantidade");
        TextField campoBruto = campo("Custo dos materiais por peça (R$)");
        TextField campoGasolina = campo("Gasolina rateada por peça (R$)");
        TextField campoEnergia = campo("Energia rateada por peça (R$)");
        TextField campoOutrosCustos = campo("Outros custos de produção por peça (R$)");
        TextField campoLucro = campo("Porcentagem de lucro (%)");
        TextField campoBanho = campo("Banho (P5, O3 ou O7)");
        Button botaoCadastrar = new Button("Cadastrar");
        Button botaoVoltar = new Button("Voltar");

        botaoCadastrar.setOnAction(evento -> {
            try {
                String nome = campoNome.getText().trim();
                double peso = numero(campoPeso);
                int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
                double materiais = numero(campoBruto);
                double custoGasolina = numeroOpcional(campoGasolina);
                double custoEnergia = numeroOpcional(campoEnergia);
                double outrosCustos = numeroOpcional(campoOutrosCustos);
                double bruto = materiais + custoGasolina + custoEnergia + outrosCustos;
                double lucro = numero(campoLucro);

                if (nome.isEmpty()) {
                    alerta(Alert.AlertType.WARNING, "Digite o nome do produto!");
                    return;
                }

                if (peso <= 0 || quantidade < 0 || materiais < 0 || custoGasolina < 0 || custoEnergia < 0 || outrosCustos < 0 || lucro < 0) {
                    alerta(Alert.AlertType.WARNING, "Peso deve ser maior que zero e custos e lucro não podem ser negativos!");
                    return;
                }

                Produto produto = new Produto(nome, campoFornecedor.getText().trim(),
                        Long.parseLong(campoCodigo.getText().trim()), campoBanho.getText().trim(),
                        peso, quantidade, bruto, 0, 0, lucro);

                if (dao.cadastrar(produto)) {
                    alerta(Alert.AlertType.INFORMATION, "Produto cadastrado com sucesso!");

                    campoNome.clear();
                    campoFornecedor.clear();
                    campoCodigo.clear();
                    campoPeso.clear();
                    campoQuantidade.clear();
                    campoBruto.clear();
                    campoGasolina.clear();
                    campoEnergia.clear();
                    campoOutrosCustos.clear();
                    campoLucro.clear();
                    campoBanho.clear();
                } else {
                    alerta(Alert.AlertType.ERROR, "Não foi possível cadastrar!\nVerifique se o código já existe e se o banho é P5, O3 ou O7.");
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código, peso, quantidade, valor bruto e lucro devem ser números!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoCadastrar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        Label dicaCustos = new Label("Informe gasolina, energia e demais despesas rateadas para uma peça. Esses valores entram no custo salvo do produto.");
        dicaCustos.setWrapText(true);
        VBox layout = new VBox(10, titulo, campoNome, campoFornecedor, campoCodigo, campoPeso,
                campoQuantidade, campoBruto, campoGasolina, campoEnergia, campoOutrosCustos, campoLucro, campoBanho, dicaCustos, botoes);
        layout.setStyle(estiloTela());
        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 440, 650, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarRemover(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Remover produto");
        TextField campoCodigo = campo("Código do produto");
        Button botaoRemover = new Button("Remover");
        Button botaoVoltar = new Button("Voltar");

        botaoRemover.setOnAction(evento -> {
            try {
                long codigo = Long.parseLong(campoCodigo.getText().trim());

                Produto produto = dao.buscarPorCodigo(codigo);

                if (produto == null) {
                    alerta(Alert.AlertType.WARNING, "Produto não encontrado!");
                    return;
                }

                if (excluirProduto(produto)) {
                    campoCodigo.clear();
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código inválido!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoRemover, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoCodigo, botoes);
        layout.setStyle(estiloTela());

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarAlterar(Stage palco, Scene cenaVoltar, Produto produtoEscolhido) {

        Label titulo = new Label("Alterar produto");
        TextField campoCodigo = campo("Código do produto a alterar");
        TextField campoNome = campo("Novo nome");
        TextField campoFornecedor = campo("Novo fornecedor");
        TextField campoPeso = campo("Novo peso (g)");
        TextField campoQuantidade = campo("Nova quantidade");
        TextField campoBruto = campo("Custo dos materiais por peça (R$)");
        TextField campoGasolina = campo("Gasolina rateada por peça (R$), se houver");
        TextField campoEnergia = campo("Energia rateada por peça (R$), se houver");
        TextField campoOutrosCustos = campo("Outros custos por peça (R$), se houver");
        TextField campoLucro = campo("Nova porcentagem de lucro (%)");
        TextField campoBanho = campo("Novo banho (P5, O3 ou O7)");
        Button botaoAlterar = new Button("Alterar");
        Button botaoVoltar = new Button("Voltar");

        if (produtoEscolhido != null) {
            campoCodigo.setText(String.valueOf(produtoEscolhido.getCodigo()));
            campoCodigo.setEditable(false);
            campoNome.setText(produtoEscolhido.getNome());
            campoFornecedor.setText(produtoEscolhido.getNomeFornecedor());
            campoPeso.setText(String.valueOf(produtoEscolhido.getPeso()));
            campoQuantidade.setText(String.valueOf(produtoEscolhido.getQuantidade()));
            campoBruto.setText(String.valueOf(produtoEscolhido.getValorBruto()));
            campoLucro.setText(String.valueOf(produtoEscolhido.getPorcentagemLucro()));
            campoBanho.setText(produtoEscolhido.getTipo());
        }

        botaoAlterar.setOnAction(evento -> {
            try {
                String nome = campoNome.getText().trim();
                double peso = numero(campoPeso);
                int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
                double materiais = numero(campoBruto);
                double custoGasolina = numeroOpcional(campoGasolina);
                double custoEnergia = numeroOpcional(campoEnergia);
                double outrosCustos = numeroOpcional(campoOutrosCustos);
                double bruto = materiais + custoGasolina + custoEnergia + outrosCustos;
                double lucro = numero(campoLucro);

                if (nome.isEmpty()) {
                    alerta(Alert.AlertType.WARNING, "Digite o nome do produto!");
                    return;
                }

                if (peso <= 0 || quantidade < 0 || materiais < 0 || custoGasolina < 0 || custoEnergia < 0 || outrosCustos < 0 || lucro < 0) {
                    alerta(Alert.AlertType.WARNING, "Peso deve ser maior que zero e os outros valores não podem ser negativos!");
                    return;
                }

                Produto produto = new Produto(nome, campoFornecedor.getText().trim(),
                        Long.parseLong(campoCodigo.getText().trim()), campoBanho.getText().trim(),
                        peso, quantidade, bruto, 0, 0, lucro);

                if (dao.editar(produto)) {
                    alerta(Alert.AlertType.INFORMATION, "Produto alterado com sucesso!");
                } else {
                    alerta(Alert.AlertType.ERROR, "Não foi possível alterar!\nVerifique se o código existe e se o banho é P5, O3 ou O7.");
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Código, peso, quantidade, valor bruto e lucro devem ser números!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoAlterar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        Label dicaCustos = new Label("O valor bruto informado deve ser o custo dos materiais; despesas adicionais são rateadas por peça.");
        dicaCustos.setWrapText(true);
        VBox layout = new VBox(10, titulo, campoCodigo, campoNome, campoFornecedor, campoPeso,
                campoQuantidade, campoBruto, campoGasolina, campoEnergia, campoOutrosCustos, campoLucro, campoBanho, dicaCustos, botoes);
        layout.setStyle(estiloTela());
        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 440, 650, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarBuscar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Buscar produto");
        TextField campoBusca = campo("Nome ou código do produto");
        Button botaoBuscar = new Button("Buscar");
        Button botaoVoltar = new Button("Voltar");

        botaoBuscar.setOnAction(evento -> mostrarResultadoBusca(palco, cenaVoltar, campoBusca.getText().trim()));

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoBuscar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoBusca, botoes);
        layout.setStyle(estiloTela());

        palco.setScene(new Scene(layout, 400, 250, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private ArrayList<Produto> buscarProdutos(String consulta) {
        ArrayList<Produto> encontrados = dao.buscarPorNome(consulta);

        long codigo;
        try {
            codigo = Long.parseLong(consulta);
        } catch (NumberFormatException e) {
            return encontrados;
        }

        Produto produto = dao.buscarPorCodigo(codigo);
        if (produto != null) {
            encontrados.removeIf(p -> p.getCodigo() == codigo);
            encontrados.add(0, produto);
        }

        return encontrados;
    }

    private void mostrarResultadoBusca(Stage palco, Scene cenaVoltar, String consulta) {

        Label titulo = new Label("Resultado da busca");
        Button botaoVoltar = new Button("Voltar");

        ArrayList<Produto> encontrados = buscarProdutos(consulta);

        VBox layout;

        if (encontrados.isEmpty()) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Nenhum produto encontrado!"));
        } else {
            HBox[] linhas = new HBox[encontrados.size()];

            for (int i = 0; i < encontrados.size(); i++) {
                linhas[i] = linhaProduto(encontrados.get(i), palco, cenaVoltar);
            }

            HBox cabecalho = new HBox(10, coluna("Código", 60), coluna("Produto", 130), coluna("Fornecedor", 110),
                    coluna("Banho", 50), coluna("Peso (g)", 60), coluna("Qtd", 40),
                    coluna("Base + despesas", 100), coluna("Custo Total", 80), coluna("Valor Final", 80),
                    coluna("Ações", 130));

            layout = new VBox(10, titulo, botaoVoltar, cabecalho, new VBox(10, linhas));
        }

        layout.setStyle(estiloTela());

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 1000, 500, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarListar(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Lista de produtos");
        Button botaoVoltar = new Button("Voltar");

        ArrayList<Produto> produtos = dao.listar();

        VBox layout;

        if (produtos.isEmpty()) {
            layout = new VBox(10, titulo, botaoVoltar, new Label("Nenhum produto cadastrado!"));
        } else {
            HBox[] linhas = new HBox[produtos.size()];

            for (int i = 0; i < produtos.size(); i++) {
                linhas[i] = linhaProduto(produtos.get(i), palco, cenaVoltar);
            }

            HBox cabecalho = new HBox(10, coluna("Código", 60), coluna("Produto", 130), coluna("Fornecedor", 110),
                    coluna("Banho", 50), coluna("Peso (g)", 60), coluna("Qtd", 40),
                    coluna("Base + despesas", 100), coluna("Custo Total", 80), coluna("Valor Final", 80),
                    coluna("Ações", 130));

            layout = new VBox(10, titulo, botaoVoltar, cabecalho, new VBox(10, linhas));
        }

        layout.setStyle(estiloTela());

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        ScrollPane rolagem = new ScrollPane(layout);
        rolagem.setFitToWidth(true);
        rolagem.setFitToHeight(true);
        palco.setScene(new Scene(rolagem, 1000, 500, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarBanho(Stage palco, Scene cenaVoltar) {

        Label titulo = new Label("Atualizar valor do banho");
        TextField campoBanho = campo("Banho (P5, O3 ou O7)");
        TextField campoValor = campo("Novo valor por grama (R$)");
        Button botaoAtualizar = new Button("Atualizar");
        Button botaoVoltar = new Button("Voltar");

        botaoAtualizar.setOnAction(evento -> {
            try {
                double valor = numero(campoValor);

                if (valor < 0) {
                    alerta(Alert.AlertType.WARNING, "O valor não pode ser negativo!");
                    return;
                }

                if (dao.atualizarBanho(campoBanho.getText().trim(), valor)) {
                    alerta(Alert.AlertType.INFORMATION, "Banho atualizado com sucesso!");
                    campoBanho.clear();
                    campoValor.clear();
                } else {
                    alerta(Alert.AlertType.WARNING, "Banho não encontrado!");
                }

            } catch (NumberFormatException e) {
                alerta(Alert.AlertType.ERROR, "Valor inválido!");
            }
        });

        botaoVoltar.setOnAction(e -> palco.setScene(cenaVoltar));

        HBox botoes = new HBox(10, botaoAtualizar, botaoVoltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(10, titulo, campoBanho, campoValor, botoes);
        layout.setStyle(estiloTela());

        palco.setScene(new Scene(layout, 400, 300, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private void mostrarCalculadora(Stage palco, Scene cenaVoltar) {
        Label titulo = new Label("Simulador de preço de venda");
        Label explicacao = new Label("Informe as despesas adicionais (se houver), o peso da peça, o banho e o lucro desejado.");
        explicacao.setWrapText(true);
        TextField outros = campo("Outras despesas por peça (R$)");
        TextField peso = campo("Peso da peça (g)");
        TextField banho = campo("Banho (P5, O3 ou O7)");
        TextField lucro = campo("Lucro desejado sobre o custo (%)");
        Label resultado = new Label("Preencha os campos e clique em Calcular.");
        resultado.setWrapText(true);
        Button calcular = new Button("Calcular preço sugerido");
        Button voltar = new Button("Voltar");
        calcular.setOnAction(e -> {
            try {
                double custoOutros = numeroOpcional(outros);
                double pesoGramas = numero(peso);
                double margem = numero(lucro);
                String codigoBanho = banho.getText().trim().toUpperCase();
                if (custoOutros < 0 || pesoGramas <= 0 || margem < 0) {
                    alerta(Alert.AlertType.WARNING, "Despesas e lucro não podem ser negativos; o peso deve ser maior que zero.");
                    return;
                }
                Double valorGrama = dao.buscarValorBanho(codigoBanho);
                if (valorGrama == null) {
                    alerta(Alert.AlertType.WARNING, "Banho não encontrado. Use um código cadastrado como P5, O3 ou O7.");
                    return;
                }
                double custoBanho = pesoGramas * valorGrama;
                double custoTotal = custoOutros + custoBanho;
                double preco = Math.round(custoTotal * (1 + margem / 100) * 100) / 100.0;
                double ganho = preco - custoTotal;
                resultado.setText(String.format("Outras despesas: R$ %.2f%nBanho: R$ %.2f%nCusto total por peça: R$ %.2f%nLucro estimado: R$ %.2f%nPreço sugerido: R$ %.2f",
                        custoOutros, custoBanho, custoTotal, ganho, preco));
            } catch (NumberFormatException ex) {
                alerta(Alert.AlertType.ERROR, "Confira os valores: use números e vírgula ou ponto para os centavos.");
            }
        });
        voltar.setOnAction(e -> palco.setScene(cenaVoltar));
        HBox botoes = new HBox(10, calcular, voltar);
        botoes.setAlignment(Pos.CENTER);
        VBox layout = new VBox(12, titulo, explicacao, outros, peso, banho, lucro, botoes, resultado);
        layout.setStyle(estiloTela());
        palco.setScene(new Scene(layout, 440, 440, javafx.scene.paint.Color.web("#eaf4ff")));
    }

    private HBox linhaProduto(Produto p, Stage palco, Scene cenaVoltar) {

        Button botaoEditar = new Button("Editar");
        Button botaoExcluir = new Button("Excluir");

        botaoEditar.setOnAction(e -> mostrarAlterar(palco, cenaVoltar, p));

        botaoExcluir.setOnAction(e -> {
            if (excluirProduto(p)) {
                palco.setScene(cenaVoltar);
            }
        });

        return new HBox(10,
                coluna(String.valueOf(p.getCodigo()), 60),
                coluna(p.getNome(), 130),
                coluna(p.getNomeFornecedor(), 110),
                coluna(p.getTipo(), 50),
                coluna(String.valueOf(p.getPeso()), 60),
                coluna(String.valueOf(p.getQuantidade()), 40),
                coluna("R$ " + String.format("%.2f", p.getValorBruto()), 100),
                coluna("R$ " + String.format("%.2f", p.getCustoTotal()), 80),
                coluna("R$ " + String.format("%.2f", p.getValorFinal()), 80),
                new HBox(5, botaoEditar, botaoExcluir));
    }

    private boolean excluirProduto(Produto produto) {

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Tem certeza que deseja excluir o produto " + produto.getNome() + "?");
        confirmacao.setHeaderText(null);

        if (confirmacao.showAndWait().get() != ButtonType.OK) {
            return false;
        }

        if (dao.deletar(produto.getCodigo())) {
            alerta(Alert.AlertType.INFORMATION, "Produto removido com sucesso!");
            return true;
        }

        alerta(Alert.AlertType.ERROR, "Não foi possível remover!\nO produto pode ter vendas registradas.");
        return false;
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

    private double numero(TextField campo) {
        return Double.parseDouble(campo.getText().trim().replace(",", "."));
    }

    private double numeroOpcional(TextField campo) {
        return campo.getText().trim().isEmpty() ? 0 : numero(campo);
    }

    private String estiloTela() {
        return "-fx-padding: 22; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #eaf4ff, #cfe3ff);";
    }

    private void alerta(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
