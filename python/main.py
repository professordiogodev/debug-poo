import sys

from conta_bancaria import ContaBancaria


def main() -> None:
    # Ajuda para a aula: se isto aparecer, o programa NÃO foi lançado pelo debugger.
    if "debugpy" not in sys.modules:
        print("⚠️  A correr SEM debugger: os breakpoints vão ser ignorados. Usa F5.\n")

    conta = ContaBancaria("Diogo", 100.0)
    conta.levantar(30.0)  # válido
    print("Saldo:", conta.saldo)
    conta.levantar(500.0)  # superior ao saldo -> ValueError


if __name__ == "__main__":
    main()
