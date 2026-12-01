package mlunardi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

class ClienteDAO {

    private ConexaoBanco conexao = new ConexaoBanco();

    public boolean cadastrar(Cliente c) {

        String documento;
        String empresa = null;

        if (c instanceof ClienteJuridico cj) {
            documento = cj.getCnpj();
            empresa = cj.getNomeEmpresa();
        } else {
            documento = ((ClienteComum) c).getCpf();
        }

        String sql = "INSERT INTO cliente (nome, contato, email, empresa, cpf) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, c.getNome());
            ps.setString(2, c.getContato());
            ps.setString(3, c.getEmail());
            ps.setString(4, empresa);
            ps.setString(5, documento);
            ps.execute();

            return true;

        } catch (Exception e) {
            System.out.println("Cadastro de cliente falhou: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Cliente> listar() {

        ArrayList<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nome, contato, email, empresa, cpf FROM cliente ORDER BY nome";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet resultado = ps.executeQuery();

            while (resultado.next()) {
                clientes.add(criarCliente(resultado));
            }

        } catch (Exception e) {
            System.out.println("Falha ao listar clientes: " + e.getMessage());
        }

        return clientes;
    }

    public Cliente buscarPorDocumento(String documento) {

        String sql = "SELECT id_cliente, nome, contato, email, empresa, cpf FROM cliente WHERE cpf = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, documento);
            ResultSet resultado = ps.executeQuery();

            if (resultado.next()) {
                return criarCliente(resultado);
            }

        } catch (Exception e) {
            System.out.println("Falha ao buscar cliente: " + e.getMessage());
        }

        return null;
    }

    public boolean editar(Cliente c) {

        String documento;
        String empresa = null;

        if (c instanceof ClienteJuridico cj) {
            documento = cj.getCnpj();
            empresa = cj.getNomeEmpresa();
        } else {
            documento = ((ClienteComum) c).getCpf();
        }

        String sql = "UPDATE cliente SET nome = ?, contato = ?, email = ?, empresa = COALESCE(?, empresa) "
                + "WHERE cpf = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, c.getNome());
            ps.setString(2, c.getContato());
            ps.setString(3, c.getEmail());
            ps.setString(4, empresa);
            ps.setString(5, documento);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao editar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean deletar(String documento) {

        String sql = "DELETE FROM cliente WHERE cpf = ?";

        try (Connection con = conexao.conectar()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, documento);
            int linhasAfetadas = ps.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            System.out.println("Falha ao deletar cliente: " + e.getMessage());
            return false;
        }
    }

    private Cliente criarCliente(ResultSet resultado) throws Exception {

        long id = resultado.getLong("id_cliente");
        String nome = resultado.getString("nome");
        String contato = resultado.getString("contato");
        String email = resultado.getString("email");
        String empresa = resultado.getString("empresa");
        String documento = resultado.getString("cpf");

        if (contato == null) {
            contato = "";
        }
        if (email == null) {
            email = "";
        }
        if (empresa == null) {
            empresa = "";
        }

        if (documento.length() == 14) {
            return new ClienteJuridico(nome, id, contato, email, empresa, documento);
        }

        return new ClienteComum(nome, id, contato, email, documento);
    }
}
