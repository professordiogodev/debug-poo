using System.Diagnostics;
using Banco;

// Ajuda para a aula: se isto aparecer, o programa NÃO foi lançado pelo debugger.
if (!Debugger.IsAttached)
    Console.WriteLine("⚠️  A correr SEM debugger: os breakpoints vão ser ignorados. Usa F5.\n");

var conta = new ContaBancaria("Diogo", 100m);
conta.Levantar(30m); // válido
Console.WriteLine($"Saldo: {conta.Saldo}");
conta.Levantar(500m); // superior ao saldo -> InvalidOperationException
