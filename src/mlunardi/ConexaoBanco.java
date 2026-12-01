package mlunardi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

class ConexaoBanco {

    private String banco = "mlunardi_joias";
    private String usuario = "root";
    private String senha = "";
    private String url = "jdbc:mysql://localhost:3306/" + banco;

    public Connection conectar() {

        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new RuntimeException("A conexão com o banco falhou.");
        }
    }
}
