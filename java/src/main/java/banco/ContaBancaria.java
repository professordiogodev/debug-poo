package banco;

/** Conta com saldo protegido: o saldo só muda através de depositar/levantar. */
public class ContaBancaria {
    private final String titular;
    private double saldo;

    public ContaBancaria(String titular, double saldoInicial) {
        if (titular == null || titular.isBlank()) {
            throw new IllegalArgumentException("O titular é obrigatório.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }
        this.titular = titular;
        this.saldo = saldoInicial;
    }

    public void depositar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do depósito tem de ser positivo.");
        }
        this.saldo += valor;
    }

    public void levantar(double valor) {
        if (valor <= 0 || valor > this.saldo) { // <- breakpoint aqui
            throw new IllegalArgumentException("Valor de levantamento inválido.");
        }
        this.saldo -= valor;
    }

    public String getTitular() { return titular; }

    public double getSaldo() { return saldo; }
}
