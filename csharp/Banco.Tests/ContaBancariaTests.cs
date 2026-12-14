namespace Banco.Tests;

public class ContaBancariaTests
{
    // O xUnit cria uma instância nova da classe para CADA teste,
    // por isso cada teste recebe uma conta nova com 100 € (sem estado partilhado).
    private readonly ContaBancaria _conta = new("Ana", 100m);

    // --- Criação ---------------------------------------------------------

    [Fact]
    public void ContaNova_GuardaTitularESaldo()
    {
        var conta = new ContaBancaria("Ana", 50m);

        Assert.Equal("Ana", conta.Titular);
        Assert.Equal(50m, conta.Saldo);
    }

    [Fact]
    public void SaldoInicial_PorOmissao_EZero()
    {
        Assert.Equal(0m, new ContaBancaria("Ana").Saldo);
    }

    [Fact]
    public void SaldoInicialNegativo_LancaErro()
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => new ContaBancaria("Ana", -1m));
    }

    [Theory]
    [InlineData("")]
    [InlineData("   ")]
    public void TitularVazio_LancaErro(string titular)
    {
        Assert.Throws<ArgumentException>(() => new ContaBancaria(titular, 10m));
    }

    // --- Levantar --------------------------------------------------------

    [Fact]
    public void Levantar_ValorValido_DiminuiSaldo()
    {
        // Arrange: o campo _conta já tem 100 €
        // Act
        _conta.Levantar(30m);
        // Assert
        Assert.Equal(70m, _conta.Saldo);
    }

    [Fact]
    public void Levantar_TodoOSaldo_DeixaContaAZero()
    {
        // Caso-limite: é exatamente aqui que costumam aparecer bugs (> vs >=)
        _conta.Levantar(100m);

        Assert.Equal(0m, _conta.Saldo);
    }

    [Theory]
    [InlineData(0)]
    [InlineData(-10)]
    [InlineData(100.01)]
    [InlineData(500)]
    public void Levantar_ValorInvalido_LancaErroENaoAlteraSaldo(decimal valor)
    {
        Assert.Throws<InvalidOperationException>(() => _conta.Levantar(valor));

        Assert.Equal(100m, _conta.Saldo);
    }

    // --- Depositar -------------------------------------------------------

    [Fact]
    public void Depositar_AumentaSaldo()
    {
        _conta.Depositar(50.5m);

        Assert.Equal(150.5m, _conta.Saldo);
    }

    [Theory]
    [InlineData(0)]
    [InlineData(-5)]
    public void Depositar_ValorNaoPositivo_LancaErroENaoAlteraSaldo(decimal valor)
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => _conta.Depositar(valor));

        Assert.Equal(100m, _conta.Saldo);
    }
}
