package mlunardi;

class ClienteComum extends Cliente {

    private String cpf;

    public ClienteComum(String nome, long codigo, String contato, String email, String cpf) {
        super(nome, codigo, contato, email);
        this.cpf = cpf;
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
}
