package mlunardi;

abstract class Cliente extends Pessoa {

    protected String contato;
    protected String email;

    public Cliente(String nome, long codigo, String contato, String email) {
        super(nome, codigo);
        this.contato = contato;
        this.email = email;
    }

    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
