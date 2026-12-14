namespace Banco;

/// <summary>Conta com saldo protegido: o saldo só muda através de Depositar/Levantar.</summary>
public class ContaBancaria
{
    public string Titular { get; }
    public decimal Saldo { get; private set; } // só a própria classe altera o saldo

    public ContaBancaria(string titular, decimal saldoInicial = 0m)
    {
        if (string.IsNullOrWhiteSpace(titular))
            throw new ArgumentException("O titular é obrigatório.", nameof(titular));
        if (saldoInicial < 0)
            throw new ArgumentOutOfRangeException(nameof(saldoInicial), "O saldo inicial não pode ser negativo.");

        Titular = titular;
        Saldo = saldoInicial;
    }

    public void Depositar(decimal valor)
    {
        if (valor <= 0)
            throw new ArgumentOutOfRangeException(nameof(valor), "O valor do depósito tem de ser positivo.");
        Saldo += valor;
    }

    public void Levantar(decimal valor)
    {
        if (valor <= 0 || valor > Saldo) // <- breakpoint aqui
            throw new InvalidOperationException("Valor de levantamento inválido.");
        Saldo -= valor;
    }
}
