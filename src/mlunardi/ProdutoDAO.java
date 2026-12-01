package mlunardi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

class ProdutoDAO {

    private ConexaoBanco conexao = new ConexaoBanco();

    private String selectProdutos = "SELECT p.codigo, p.fornecedor, p.nome, b.codigo AS banho, p.peso, "
            + "p.quantidade, p.valor_bruto, p.porcentagem_lucro, "
            + "(p.valor_bruto + p.peso * b.valor_por_grama) AS custo_total, "
            + "(p.valor_bruto + p.peso * b.valor_por_grama) * (1 + p.porcentagem_lucro / 100) AS valor_final "
            + "FROM produto p JOIN banho b ON p.id_banho = b.id_banho ";

    public boolean cadastrar(Produto p) {

        int idBanho = buscarIdBanho(p.getTipo());

        if (idBanho == 0) {
            return false;
        }

        String sql = "INSERT INTO produto (codigo, fornecedor, nome, peso, quantidade, valor_bruto, "
                + "porcentagem_lucro, id_banho) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setLong(1, p.getCodigo());
            ps.setString(2, p.getNomeFornecedor());
            ps.setString(3, p.getNome());
            ps.setDouble(4, p.getPeso());
            ps.setInt(5, p.getQuantidade());
            ps.setDouble(6, p.getValorBruto());
            ps.setDouble(7, p.getPorcentagemLucro());
            ps.setInt(8, idBanho);
            ps.execute();

            return true;

        } catch (Exception e) {
            System.out.println("Cadastro de produto falhou: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Produto> listar() {

        ArrayList<Produto> produtos = new ArrayList<>();
        String sql = selectProdutos + "ORDER BY p.codigo";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet resultado = ps.executeQuery();

            while (resultado.next()) {
                produtos.add(criarProduto(resultado));
            }

        } catch (Exception e) {
            System.out.println("Falha ao listar produtos: " + e.getMessage());
        }

        return produtos;
    }

    public ArrayList<Produto> buscarPorNome(String nome) {

        ArrayList<Produto> produtos = new ArrayList<>();
        String sql = selectProdutos + "WHERE p.nome LIKE ? ORDER BY p.codigo";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + nome + "%");
            ResultSet resultado = ps.executeQuery();

            while (resultado.next()) {
                produtos.add(criarProduto(resultado));
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar produtos: " + e.getMessage());
        }

        return produtos;
    }

    public Produto buscarPorCodigo(long codigo) {

        String sql = selectProdutos + "WHERE p.codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, codigo);
            ResultSet resultado = ps.executeQuery();

            if (resultado.next()) {
                return criarProduto(resultado);
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar produto: " + e.getMessage());
        }

        return null;
    }

    public boolean editar(Produto p) {

        int idBanho = buscarIdBanho(p.getTipo());

        if (idBanho == 0) {
            return false;
        }

        String sql = "UPDATE produto SET fornecedor = ?, nome = ?, peso = ?, quantidade = ?, "
                + "valor_bruto = ?, porcentagem_lucro = ?, id_banho = ? WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, p.getNomeFornecedor());
            ps.setString(2, p.getNome());
            ps.setDouble(3, p.getPeso());
            ps.setInt(4, p.getQuantidade());
            ps.setDouble(5, p.getValorBruto());
            ps.setDouble(6, p.getPorcentagemLucro());
            ps.setInt(7, idBanho);
            ps.setLong(8, p.getCodigo());
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao editar produto: " + e.getMessage());
            return false;
        }
    }

    public boolean deletar(long codigo) {

        String sql = "DELETE FROM produto WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, codigo);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao deletar produto: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarQuantidade(long codigo, int novaQuantidade) {

        String sql = "UPDATE produto SET quantidade = ? WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, novaQuantidade);
            ps.setLong(2, codigo);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao atualizar quantidade: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarBanho(String codigoBanho, double novoValor) {

        String sql = "UPDATE banho SET valor_por_grama = ? WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, novoValor);
            ps.setString(2, codigoBanho);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao atualizar banho: " + e.getMessage());
            return false;
        }
    }

    public Double buscarValorBanho(String codigoBanho) {
        String sql = "SELECT valor_por_grama FROM banho WHERE codigo = ?";
        try (Connection con = conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoBanho.trim().toUpperCase());
            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) return resultado.getDouble("valor_por_grama");
            }
        } catch (Exception e) {
            System.out.println("Falha ao consultar valor do banho: " + e.getMessage());
        }
        return null;
    }

    public int buscarIdBanho(String codigoBanho) {

        String sql = "SELECT id_banho FROM banho WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, codigoBanho);
            ResultSet resultado = ps.executeQuery();

            if (resultado.next()) {
                return resultado.getInt("id_banho");
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar banho: " + e.getMessage());
        }

        return 0;
    }

    public int buscarIdProduto(long codigo) {

        String sql = "SELECT id_produto FROM produto WHERE codigo = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, codigo);
            ResultSet resultado = ps.executeQuery();

            if (resultado.next()) {
                return resultado.getInt("id_produto");
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar produto: " + e.getMessage());
        }

        return 0;
    }

    private Produto criarProduto(ResultSet resultado) throws SQLException {

        String fornecedor = resultado.getString("fornecedor");

        if (fornecedor == null) {
            fornecedor = "";
        }

        return new Produto(
                resultado.getString("nome"),
                fornecedor,
                resultado.getLong("codigo"),
                resultado.getString("banho"),
                resultado.getDouble("peso"),
                resultado.getInt("quantidade"),
                resultado.getDouble("valor_bruto"),
                resultado.getDouble("custo_total"),
                resultado.getDouble("valor_final"),
                resultado.getDouble("porcentagem_lucro"));
    }
}
