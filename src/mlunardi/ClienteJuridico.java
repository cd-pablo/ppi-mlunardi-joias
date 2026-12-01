package mlunardi;

class ClienteJuridico extends Cliente {

    private String nomeEmpresa;
    private String cnpj;

    public ClienteJuridico(String nome, long codigo, String contato, String email, String nomeEmpresa, String cnpj) {
        super(nome, codigo, contato, email);
        this.nomeEmpresa = nomeEmpresa;
        this.cnpj = cnpj;
    }

    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }

    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
}
