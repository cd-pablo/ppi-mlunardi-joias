package mlunardi;

class Produto {

    private String nome;
    private String nomeFornecedor;
    private long codigo;
    private String tipo;
    private double peso;
    private int quantidade;
    private double valorBruto;
    private double custoTotal;
    private double valorFinal;
    private double porcentagemLucro;

    public Produto(String nome, String nomeFornecedor, long codigo, String tipo,
                    double peso, int quantidade, double valorBruto,
                    double custoTotal, double valorFinal, double porcentagemLucro) {
        this.nome = nome;
        this.nomeFornecedor = nomeFornecedor;
        this.codigo = codigo;
        this.tipo = tipo;
        this.peso = peso;
        this.quantidade = quantidade;
        this.valorBruto = valorBruto;
        this.custoTotal = custoTotal;
        this.valorFinal = valorFinal;
        this.porcentagemLucro = porcentagemLucro;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNomeFornecedor() { return nomeFornecedor; }
    public void setNomeFornecedor(String nomeFornecedor) { this.nomeFornecedor = nomeFornecedor; }

    public long getCodigo() { return codigo; }
    public void setCodigo(long codigo) { this.codigo = codigo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getValorBruto() { return valorBruto; }
    public void setValorBruto(double valorBruto) { this.valorBruto = valorBruto; }

    public double getCustoTotal() { return custoTotal; }
    public void setCustoTotal(double custoTotal) { this.custoTotal = custoTotal; }

    public double getValorFinal() { return valorFinal; }
    public void setValorFinal(double valorFinal) { this.valorFinal = valorFinal; }

    public double getPorcentagemLucro() { return porcentagemLucro; }
    public void setPorcentagemLucro(double porcentagemLucro) { this.porcentagemLucro = porcentagemLucro; }

}
