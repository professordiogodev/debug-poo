"""Conta bancária simples, usada na aula de debugging e boas práticas."""


class ContaBancaria:
    """Conta com saldo protegido: o saldo só muda através de depositar/levantar."""

    def __init__(self, titular: str, saldo_inicial: float = 0.0) -> None:
        if not titular or not titular.strip():
            raise ValueError("O titular é obrigatório.")
        if saldo_inicial < 0:
            raise ValueError("O saldo inicial não pode ser negativo.")
        self.titular = titular
        self._saldo = saldo_inicial  # "protegido" por convenção: lê-se via .saldo

    @property
    def saldo(self) -> float:
        return self._saldo

    def depositar(self, valor: float) -> None:
        if valor <= 0:
            raise ValueError("O valor do depósito tem de ser positivo.")
        self._saldo += valor

    def levantar(self, valor: float) -> None:
        if valor <= 0 or valor > self._saldo:  # <- breakpoint aqui
            raise ValueError("Valor de levantamento inválido.")
        self._saldo -= valor
