package banco;

import java.lang.management.ManagementFactory;

public class Main {
    public static void main(String[] args) {
        // Ajuda para a aula: se isto aparecer, o programa NÃO foi lançado pelo debugger.
        if (!ManagementFactory.getRuntimeMXBean().getInputArguments().toString().contains("jdwp")) {
            System.out.println("⚠️  A correr SEM debugger: os breakpoints vão ser ignorados. Usa F5.\n");
        }

        ContaBancaria conta = new ContaBancaria("Diogo", 100.0);
        conta.levantar(30.0); // válido
        System.out.println("Saldo: " + conta.getSaldo());
        conta.levantar(500.0); // superior ao saldo -> IllegalArgumentException
    }
}
