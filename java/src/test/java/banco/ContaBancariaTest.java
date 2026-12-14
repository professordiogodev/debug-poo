package banco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ContaBancariaTest {
    private static final double DELTA = 1e-9; // tolerância para comparar doubles

    private ContaBancaria conta;

    @BeforeEach
    void criarConta() {
        // Conta nova com 100 € para cada teste (os testes não partilham estado)
        conta = new ContaBancaria("Ana", 100.0);
    }

    // --- Criação ---------------------------------------------------------

    @Test
    @DisplayName("Conta nova guarda titular e saldo")
    void contaNovaGuardaTitularESaldo() {
        ContaBancaria nova = new ContaBancaria("Ana", 50.0);

        assertEquals("Ana", nova.getTitular());
        assertEquals(50.0, nova.getSaldo(), DELTA);
    }

    @Test
    @DisplayName("Saldo inicial negativo lança erro")
    void saldoInicialNegativoLancaErro() {
        assertThrows(IllegalArgumentException.class, () -> new ContaBancaria("Ana", -1.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Titular vazio lança erro")
    void titularVazioLancaErro(String titular) {
        assertThrows(IllegalArgumentException.class, () -> new ContaBancaria(titular, 10.0));
    }

    @Test
    @DisplayName("Titular null lança erro")
    void titularNullLancaErro() {
        assertThrows(IllegalArgumentException.class, () -> new ContaBancaria(null, 10.0));
    }

    // --- Levantar --------------------------------------------------------

    @Test
    @DisplayName("Levantar um valor válido diminui o saldo")
    void levantarValorValidoDiminuiSaldo() {
        // Arrange: o @BeforeEach já criou a conta com 100 €
        // Act
        conta.levantar(30.0);
        // Assert
        assertEquals(70.0, conta.getSaldo(), DELTA);
    }

    @Test
    @DisplayName("Levantar todo o saldo deixa a conta a zero (caso-limite)")
    void levantarTodoOSaldoDeixaContaAZero() {
        conta.levantar(100.0);

        assertEquals(0.0, conta.getSaldo(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -10.0, 100.01, 500.0})
    @DisplayName("Levantar um valor inválido lança erro e não altera o saldo")
    void levantarValorInvalidoLancaErroENaoAlteraSaldo(double valor) {
        assertThrows(IllegalArgumentException.class, () -> conta.levantar(valor));

        assertEquals(100.0, conta.getSaldo(), DELTA);
    }

    // --- Depositar -------------------------------------------------------

    @Test
    @DisplayName("Depositar aumenta o saldo")
    void depositarAumentaSaldo() {
        conta.depositar(50.5);

        assertEquals(150.5, conta.getSaldo(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -5.0})
    @DisplayName("Depositar um valor não positivo lança erro e não altera o saldo")
    void depositarValorNaoPositivoLancaErro(double valor) {
        assertThrows(IllegalArgumentException.class, () -> conta.depositar(valor));

        assertEquals(100.0, conta.getSaldo(), DELTA);
    }
}
