package mlunardi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;

class VendaDAO {

    private ConexaoBanco conexao = new ConexaoBanco();

    private String selectVendas = "SELECT v.id_venda, p.nome AS produto, c.nome AS cliente, "
            + "v.valor_venda, v.parcelas, v.data_venda "
            + "FROM venda v "
            + "JOIN produto p ON v.id_produto = p.id_produto "
            + "JOIN cliente c ON v.id_cliente = c.id_cliente ";

    public boolean cadastrar(int idProduto, int idCliente, double valor, int parcelas, LocalDate data) {

        String sql = "INSERT INTO venda (id_produto, id_cliente, valor_venda, parcelas, data_venda) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, idProduto);
            ps.setInt(2, idCliente);
            ps.setDouble(3, valor);
            ps.setInt(4, parcelas);
            ps.setDate(5, Date.valueOf(data));
            ps.execute();

            return true;

        } catch (Exception e) {
            System.out.println("Cadastro de venda falhou: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Venda> listar() {

        ArrayList<Venda> vendas = new ArrayList<>();
        String sql = selectVendas + "ORDER BY v.id_venda";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet resultado = ps.executeQuery();

            while (resultado.next()) {
                vendas.add(criarVenda(resultado));
            }

        } catch (Exception e) {
            System.out.println("Falha ao listar vendas: " + e.getMessage());
        }

        return vendas;
    }

    public Venda buscarPorId(int id) {

        String sql = selectVendas + "WHERE v.id_venda = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet resultado = ps.executeQuery();

            if (resultado.next()) {
                return criarVenda(resultado);
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar venda: " + e.getMessage());
        }

        return null;
    }

    public boolean editar(int id, double valor, int parcelas, LocalDate data) {

        String sql = "UPDATE venda SET valor_venda = ?, parcelas = ?, data_venda = ? WHERE id_venda = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setDouble(1, valor);
            ps.setInt(2, parcelas);
            ps.setDate(3, Date.valueOf(data));
            ps.setInt(4, id);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao editar venda: " + e.getMessage());
            return false;
        }
    }

    public boolean deletar(int id) {

        String sql = "DELETE FROM venda WHERE id_venda = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao deletar venda: " + e.getMessage());
            return false;
        }
    }

    private Venda criarVenda(ResultSet resultado) throws Exception {

        return new Venda(
                resultado.getInt("id_venda"),
                resultado.getString("produto"),
                resultado.getString("cliente"),
                resultado.getDouble("valor_venda"),
                resultado.getInt("parcelas"),
                resultado.getDate("data_venda").toLocalDate());
    }
}
