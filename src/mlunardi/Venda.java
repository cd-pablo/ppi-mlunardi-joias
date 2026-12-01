package mlunardi;

import java.time.LocalDate;

class Venda {

    private int id;
    private String produto;
    private String cliente;
    private double valor;
    private int parcelas;
    private LocalDate data;

    public Venda(int id, String produto, String cliente, double valor, int parcelas, LocalDate data) {
        this.id = id;
        this.produto = produto;
        this.cliente = cliente;
        this.valor = valor;
        this.parcelas = parcelas;
        this.data = data;
    }

    public int getId() { return id; }
    public String getProduto() { return produto; }
    public String getCliente() { return cliente; }
    public double getValor() { return valor; }
    public int getParcelas() { return parcelas; }
    public LocalDate getData() { return data; }
}
