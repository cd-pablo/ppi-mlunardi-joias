package mlunardi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

class Administrador {

    private String login;
    private String senha;

    public Administrador(String login, String senha) {
        this.login = login;
        this.senha = senha;
    }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public void setSenha(String senha) { this.senha = senha; }

    public boolean autenticar(String login, String senha) {
        return this.login.equalsIgnoreCase(login) && this.senha.equals(senha);
    }

    public void adicionarProduto(
            List<Produto> produtos,
            String fornecedor,
            String nome,
            int codigo,
            double pesoJoia,
            int quant,
            double bruto,
            double lucro,
            int banho,
            List<String> codigosBanho,
            List<Double> valorBanho) {

        double valorBanhoTotal = valorBanho.get(banho) * pesoJoia;
        double custoTotal = valorBanhoTotal + bruto;
        double valorFinal = custoTotal + (custoTotal * (lucro / 100));

        Produto novo = new Produto(
                nome,
                fornecedor,
                codigo,
                codigosBanho.get(banho),
                pesoJoia,
                quant,
                bruto,
                custoTotal,
                valorFinal,
                lucro);

        produtos.add(novo);

        System.out.println("Produto cadastrado com sucesso!");
    }

    public void ListarProduto(List<Produto> produtos) {

        if (produtos.isEmpty()) {
            System.out.println("Produtos não cadastrados.");
            return;
        }

        for (Produto p : produtos) {
            System.out.println("--------------------------------");
            System.out.println("Código: " + p.getCodigo());
            System.out.println("Produto: " + p.getNome());
            System.out.println("Fornecedor: " + p.getNomeFornecedor());
            System.out.println("Peso: " + p.getPeso() + " g");
            System.out.println("Quantidade: " + p.getQuantidade());
            System.out.println("Valor Bruto: R$ " + p.getValorBruto());
            System.out.println("Custo Total: R$ " + p.getCustoTotal());
            System.out.println("Valor Final: R$ " + p.getValorFinal());
            System.out.println("Banho: " + p.getTipo());
            System.out.println("--------------------------------");
        }
    }

    public void excluirProduto(int codigo, List<Produto> produtos) {

        for (int i = 0; i < produtos.size(); i++) {

            if (produtos.get(i).getCodigo() == codigo) {
                produtos.remove(i);
                System.out.println("Produto excluído!");
                return;
            }
        }

        System.out.println("Produto não encontrado!");
    }

    public void editarProduto(
            int codigo,
            List<Produto> produtos,
            List<String> codigosBanho,
            List<Double> valorBanho,
            int opcaoEditar,
            String novoTexto,
            double novoValorNumerico,
            int novaQuantidade,
            int novoBanho) {

        for (Produto p : produtos) {

            if (p.getCodigo() == codigo) {

                if (opcaoEditar == 1) {
                    p.setNomeFornecedor(novoTexto);
                } else if (opcaoEditar == 2) {
                    p.setNome(novoTexto);
                } else if (opcaoEditar == 3) {
                    p.setPeso(novoValorNumerico);
                } else if (opcaoEditar == 4) {
                    p.setQuantidade(novaQuantidade);
                } else if (opcaoEditar == 5) {
                    p.setValorBruto(novoValorNumerico);
                } else if (opcaoEditar == 6) {
                    p.setPorcentagemLucro(novoValorNumerico);
                } else if (opcaoEditar == 7) {
                    p.setTipo(codigosBanho.get(novoBanho));
                } else {
                    System.out.println("Opção inválida.");
                    return;
                }

                int indiceBanho = codigosBanho.indexOf(p.getTipo());
                double valorBanhoTotal = valorBanho.get(indiceBanho) * p.getPeso();
                double custoTotal = valorBanhoTotal + p.getValorBruto();
                double valorFinal = custoTotal + (custoTotal * (p.getPorcentagemLucro() / 100));

                p.setCustoTotal(custoTotal);
                p.setValorFinal(valorFinal);

                System.out.println("Produto atualizado com sucesso!");
                return;
            }
        }

        System.out.println("Produto não encontrado!");
    }

    public void buscarProduto(int codigo, List<Produto> produtos) {

        for (Produto p : produtos) {

            if (p.getCodigo() == codigo) {

                System.out.println("----------------------------");
                System.out.println("Código: " + p.getCodigo());
                System.out.println("Produto: " + p.getNome());
                System.out.println("Fornecedor: " + p.getNomeFornecedor());
                System.out.println("Banho: " + p.getTipo());
                System.out.println("Peso: " + p.getPeso() + " g");
                System.out.println("Quantidade: " + p.getQuantidade());
                System.out.println("Valor Bruto: R$ " + p.getValorBruto());
                System.out.println("Custo Total: R$ " + p.getCustoTotal());
                System.out.println("Valor Final: R$ " + p.getValorFinal());
                System.out.println("----------------------------");
                return;
            }
        }

        System.out.println("Produto não encontrado!");
    }

    public void atualizarBanho(
            int banho,
            double novoValor,
            List<Double> valorBanho,
            List<String> codigosBanho,
            List<Produto> produtos) {

        valorBanho.set(banho, novoValor);

        for (Produto p : produtos) {

            if (p.getTipo().equalsIgnoreCase(codigosBanho.get(banho))) {

                double valorBanhoTotal = novoValor * p.getPeso();
                double custoTotal = valorBanhoTotal + p.getValorBruto();
                double valorFinal = custoTotal + (custoTotal * (p.getPorcentagemLucro() / 100));

                p.setCustoTotal(custoTotal);
                p.setValorFinal(valorFinal);
            }
        }

        System.out.println("Banho atualizado com sucesso!");
    }

    public void adicionarCliente(
            List<Cliente> clientes,
            String nome,
            boolean juridico,
            String documento,
            String telefoneCliente,
            String emailCliente,
            String nomeEmpresa) {

        Cliente novo;

        if (juridico) {
            novo = new ClienteJuridico(nome, clientes.size(), telefoneCliente, emailCliente, nomeEmpresa, documento);
        } else {
            novo = new ClienteComum(nome, clientes.size(), telefoneCliente, emailCliente, documento);
        }

        clientes.add(novo);

        System.out.println("Cliente cadastrado com sucesso!");
    }

    public void editarCliente(
            boolean juridico,
            String documento,
            List<Cliente> clientes,
            int opcaoEditar,
            String novoTexto) {

        for (Cliente c : clientes) {

            if (juridico && c instanceof ClienteJuridico cj && cj.getCnpj().equals(documento)) {

                if (opcaoEditar == 1) {
                    cj.setNome(novoTexto);
                } else if (opcaoEditar == 2) {
                    cj.setNomeEmpresa(novoTexto);
                } else if (opcaoEditar == 3) {
                    cj.setContato(novoTexto);
                } else if (opcaoEditar == 4) {
                    cj.setEmail(novoTexto);
                } else {
                    System.out.println("Opção inválida.");
                    return;
                }

                System.out.println("Cliente atualizado com sucesso!");
                return;

            } else if (!juridico && c instanceof ClienteComum cc && cc.getCpf().equals(documento)) {

                if (opcaoEditar == 1) {
                    cc.setNome(novoTexto);
                } else if (opcaoEditar == 3) {
                    cc.setContato(novoTexto);
                } else if (opcaoEditar == 4) {
                    cc.setEmail(novoTexto);
                } else {
                    System.out.println("Opção inválida para cliente comum.");
                    return;
                }

                System.out.println("Cliente atualizado com sucesso!");
                return;
            }
        }

        System.out.println("Cliente não encontrado!");
    }

    public void excluirCliente(boolean juridico, String documento, List<Cliente> clientes) {

        for (int i = 0; i < clientes.size(); i++) {

            Cliente c = clientes.get(i);

            if (juridico && c instanceof ClienteJuridico cj && cj.getCnpj().equals(documento)) {
                clientes.remove(i);
                System.out.println("Cliente excluído!");
                return;
            }

            if (!juridico && c instanceof ClienteComum cc && cc.getCpf().equals(documento)) {
                clientes.remove(i);
                System.out.println("Cliente excluído!");
                return;
            }
        }

        System.out.println("Cliente não encontrado!");
    }

    public void listarCliente(List<Cliente> clientes) {

        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }

        for (Cliente c : clientes) {

            System.out.println("----------------------------");
            System.out.println("Nome: " + c.getNome());
            System.out.println("Contato: " + c.getContato());
            System.out.println("E-mail: " + c.getEmail());

            if (c instanceof ClienteJuridico cj) {
                System.out.println("Tipo: Cliente Jurídico");
                System.out.println("Empresa: " + cj.getNomeEmpresa());
                System.out.println("CNPJ: " + cj.getCnpj());
            } else if (c instanceof ClienteComum cc) {
                System.out.println("Tipo: Cliente Comum");
                System.out.println("CPF: " + cc.getCpf());
            }

            System.out.println("----------------------------");
        }
    }

    public void buscarCliente(boolean juridico, String documento, List<Cliente> clientes) {

        for (Cliente c : clientes) {

            if (juridico && c instanceof ClienteJuridico cj && cj.getCnpj().equals(documento)) {

                System.out.println("----------------------------");
                System.out.println("Tipo: Cliente Jurídico");
                System.out.println("Nome: " + cj.getNome());
                System.out.println("Empresa: " + cj.getNomeEmpresa());
                System.out.println("CNPJ: " + cj.getCnpj());
                System.out.println("Contato: " + cj.getContato());
                System.out.println("E-mail: " + cj.getEmail());
                System.out.println("----------------------------");
                return;
            }

            if (!juridico && c instanceof ClienteComum cc && cc.getCpf().equals(documento)) {

                System.out.println("----------------------------");
                System.out.println("Tipo: Cliente Comum");
                System.out.println("Nome: " + cc.getNome());
                System.out.println("CPF: " + cc.getCpf());
                System.out.println("Contato: " + cc.getContato());
                System.out.println("E-mail: " + cc.getEmail());
                System.out.println("----------------------------");
                return;
            }
        }

        System.out.println("Cliente não encontrado.");
    }

    public void registrarVenda(
            int codigoVenda,
            int codigoProduto,
            int quantidadeVendida,
            String documentoCliente,
            boolean juridico,
            String dataVendaDigitada,
            List<Cliente> clientes,
            List<Produto> produtos,
            List<Integer> codVenda,
            List<String> vendaCliente,
            List<String> vendaContato,
            List<String> vendaProduto,
            List<Integer> vendaQuantidade,
            List<Double> vendaValor,
            List<String> dataVenda) {

        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            LocalDate.parse(dataVendaDigitada, formatoData);
        } catch (Exception e) {
            System.out.println("Data inválida! Use o formato dd/MM/yyyy.");
            return;
        }

        String nomeCliente = null;
        String contatoCliente = null;

        for (Cliente c : clientes) {

            if (juridico && c instanceof ClienteJuridico cj && cj.getCnpj().equals(documentoCliente)) {
                nomeCliente = cj.getNome();
                contatoCliente = cj.getContato();
                break;
            }

            if (!juridico && c instanceof ClienteComum cc && cc.getCpf().equals(documentoCliente)) {
                nomeCliente = cc.getNome();
                contatoCliente = cc.getContato();
                break;
            }
        }

        if (nomeCliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        for (Produto p : produtos) {

            if (p.getCodigo() == codigoProduto) {

                if (p.getQuantidade() < quantidadeVendida) {
                    System.out.println("Estoque insuficiente.");
                    return;
                }

                p.setQuantidade(p.getQuantidade() - quantidadeVendida);

                codVenda.add(codigoVenda);
                vendaCliente.add(nomeCliente);
                vendaContato.add(contatoCliente);
                vendaProduto.add(p.getNome());
                vendaQuantidade.add(quantidadeVendida);
                vendaValor.add(p.getValorFinal() * quantidadeVendida);
                dataVenda.add(dataVendaDigitada);

                System.out.println("Venda registrada com sucesso!");
                return;
            }
        }

        System.out.println("Produto não encontrado.");
    }

    public void listarVendas(
            List<Integer> codVenda,
            List<String> vendaCliente,
            List<String> vendaContato,
            List<String> vendaProduto,
            List<Integer> vendaQuantidade,
            List<Double> vendaValor,
            List<String> dataVenda) {

        if (vendaCliente.isEmpty()) {
            System.out.println("Nenhuma venda cadastrada.");
            return;
        }

        for (int i = 0; i < vendaCliente.size(); i++) {

            System.out.println("----------------------------");
            System.out.println("Código da Venda: " + codVenda.get(i));
            System.out.println("Cliente: " + vendaCliente.get(i));
            System.out.println("Contato: " + vendaContato.get(i));
            System.out.println("Produto: " + vendaProduto.get(i));
            System.out.println("Quantidade: " + vendaQuantidade.get(i));
            System.out.println("Valor Total: R$ " + vendaValor.get(i));
            System.out.println("Data: " + dataVenda.get(i));
            System.out.println("----------------------------");
        }
    }

    public void editarVenda(
            int codigoVenda,
            List<Integer> codVenda,
            List<String> vendaCliente,
            List<String> vendaProduto,
            List<Integer> vendaQuantidade,
            List<Double> vendaValor,
            List<String> dataVenda,
            int opcaoEditar,
            String novoTexto,
            int novaQuantidade,
            double novoValor) {

        for (int i = 0; i < codVenda.size(); i++) {

            if (codVenda.get(i) == codigoVenda) {

                if (opcaoEditar == 1) {
                    vendaCliente.set(i, novoTexto);
                } else if (opcaoEditar == 2) {
                    vendaProduto.set(i, novoTexto);
                } else if (opcaoEditar == 3) {
                    vendaQuantidade.set(i, novaQuantidade);
                } else if (opcaoEditar == 4) {
                    vendaValor.set(i, novoValor);
                } else if (opcaoEditar == 5) {

                    DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    try {
                        LocalDate.parse(novoTexto, formatoData);
                    } catch (Exception e) {
                        System.out.println("Data inválida! Use o formato dd/MM/yyyy.");
                        return;
                    }

                    dataVenda.set(i, novoTexto);

                } else {
                    System.out.println("Opção inválida.");
                    return;
                }

                System.out.println("Venda editada com sucesso!");
                return;
            }
        }

        System.out.println("Venda não encontrada.");
    }

    public void buscarVenda(
            int codigoVenda,
            List<Integer> codVenda,
            List<String> vendaCliente,
            List<String> vendaContato,
            List<String> vendaProduto,
            List<Integer> vendaQuantidade,
            List<Double> vendaValor,
            List<String> dataVenda) {

        for (int i = 0; i < codVenda.size(); i++) {

            if (codVenda.get(i) == codigoVenda) {

                System.out.println("----------------------------");
                System.out.println("Código da Venda: " + codVenda.get(i));
                System.out.println("Cliente: " + vendaCliente.get(i));
                System.out.println("Contato: " + vendaContato.get(i));
                System.out.println("Produto: " + vendaProduto.get(i));
                System.out.println("Quantidade: " + vendaQuantidade.get(i));
                System.out.println("Valor: R$ " + vendaValor.get(i));
                System.out.println("Data: " + dataVenda.get(i));
                System.out.println("----------------------------");
                return;
            }
        }

        System.out.println("Venda não encontrada.");
    }

    public void excluirVenda(
            int codigoVenda,
            List<Integer> codVenda,
            List<String> vendaCliente,
            List<String> vendaContato,
            List<String> vendaProduto,
            List<Integer> vendaQuantidade,
            List<Double> vendaValor,
            List<String> dataVenda) {

        for (int i = 0; i < codVenda.size(); i++) {

            if (codVenda.get(i) == codigoVenda) {

                codVenda.remove(i);
                vendaCliente.remove(i);
                vendaContato.remove(i);
                vendaProduto.remove(i);
                vendaQuantidade.remove(i);
                vendaValor.remove(i);
                dataVenda.remove(i);

                System.out.println("Venda excluída com sucesso!");
                return;
            }
        }

        System.out.println("Venda não encontrada.");
    }
}
