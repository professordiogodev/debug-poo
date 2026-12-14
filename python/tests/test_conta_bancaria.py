import pytest

from conta_bancaria import ContaBancaria


@pytest.fixture
def conta() -> ContaBancaria:
    """Conta nova com 100 € para cada teste (os testes não partilham estado)."""
    return ContaBancaria("Ana", 100.0)


# --- Criação -------------------------------------------------------------


def test_conta_nova_guarda_titular_e_saldo():
    conta = ContaBancaria("Ana", 50.0)

    assert conta.titular == "Ana"
    assert conta.saldo == pytest.approx(50.0)


def test_saldo_inicial_por_omissao_e_zero():
    assert ContaBancaria("Ana").saldo == 0.0


def test_saldo_inicial_negativo_lanca_erro():
    with pytest.raises(ValueError, match="negativo"):
        ContaBancaria("Ana", -1.0)


@pytest.mark.parametrize("titular", ["", "   "])
def test_titular_vazio_lanca_erro(titular):
    with pytest.raises(ValueError, match="titular"):
        ContaBancaria(titular, 10.0)


# --- Levantar ------------------------------------------------------------


def test_levantar_valor_valido_diminui_saldo(conta):
    # Arrange: a fixture "conta" já criou a conta com 100 €
    # Act
    conta.levantar(30.0)
    # Assert
    assert conta.saldo == pytest.approx(70.0)


def test_levantar_todo_o_saldo_deixa_conta_a_zero(conta):
    # Caso-limite: é exatamente aqui que costumam aparecer bugs (> vs >=)
    conta.levantar(100.0)

    assert conta.saldo == pytest.approx(0.0)


@pytest.mark.parametrize("valor", [0.0, -10.0, 100.01, 500.0])
def test_levantar_valor_invalido_lanca_erro_e_nao_altera_saldo(conta, valor):
    with pytest.raises(ValueError):
        conta.levantar(valor)

    assert conta.saldo == pytest.approx(100.0)


# --- Depositar -----------------------------------------------------------


def test_depositar_aumenta_saldo(conta):
    conta.depositar(50.5)

    assert conta.saldo == pytest.approx(150.5)


@pytest.mark.parametrize("valor", [0.0, -5.0])
def test_depositar_valor_nao_positivo_lanca_erro(conta, valor):
    with pytest.raises(ValueError):
        conta.depositar(valor)

    assert conta.saldo == pytest.approx(100.0)
