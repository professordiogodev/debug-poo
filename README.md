# Debugging e Boas Práticas: Python · Java · C#

Repositório de apoio à aula de **Debugging e Boas Práticas** da **[Tokio School](https://www.tokioschool.pt/)**.

O projeto tem a mesma classe, `ContaBancaria`, em três linguagens, com testes automáticos. Vais usá-la para aprender a usar o **debugger do VS Code** (breakpoints, step into/over/out, watch, debug console) e a **encontrar bugs com testes**.

> 📘 Depois de seguires este README, o laboratório completo está em **[LAB.md](LAB.md)**.

---

## Passo 1: Instalar as ferramentas

| O quê | Onde | Verificar no terminal |
| --- | --- | --- |
| **VS Code** | https://code.visualstudio.com | — |
| **Git** | https://git-scm.com/downloads | `git --version` |
| **Python 3.10+** | https://www.python.org/downloads | `python3 --version` (Windows: `py --version`) |
| **JDK 21+** | https://adoptium.net | `java -version` |
| **.NET 9 SDK** | https://dotnet.microsoft.com/download | `dotnet --version` |

> Não precisas de instalar o Maven: a extensão de Java do VS Code trata disso.

## Passo 2: Clonar o repositório

```bash
git clone https://github.com/professordiogodev/debug-poo.git
cd debug-poo
code .
```

> Se o comando `code` não existir no macOS: abre o VS Code → `⇧⌘P` → **Shell Command: Install 'code' command in PATH**.
> Em alternativa: VS Code → **File → Open Folder…** → escolhe a pasta `debug-poo`.

⚠️ Abre sempre a **pasta** `debug-poo`, nunca um ficheiro solto nem uma subpasta. Caso contrário, o F5 não encontra as configurações de debug.

## Passo 3: Confiar na pasta

O VS Code pergunta *"Do you trust the authors of the files in this folder?"* → **Yes, I trust the authors**.

Se vires **Restricted Mode** na barra de estado (em baixo, à esquerda), o debug está desligado: clica nesse texto → **Trust**.

## Passo 4: Instalar as extensões

Aparece um aviso em baixo, à direita: *"Do you want to install the recommended extensions?"* → **Install**.

Se não aparecer: `⇧⌘P` (Windows: `Ctrl+Shift+P`) → **Extensions: Show Recommended Extensions** → instala todas:

- **Python** e **Python Debugger** (Microsoft)
- **Extension Pack for Java** (Microsoft)
- **C# Dev Kit** (Microsoft)

> ⚠️ Se tiveres a extensão **Oracle Java**, **desativa-a** (Extensions → Oracle Java → **Disable** → *Reload Window*). Entra em conflito com a extensão de Java da Red Hat e impede os breakpoints de funcionar.

## Passo 5: Preparar o Python

No terminal do VS Code (`` Ctrl+` ``), dentro da pasta `debug-poo`:

**macOS / Linux**
```bash
python3 -m venv .venv
.venv/bin/pip install -r python/requirements-dev.txt
```

**Windows (PowerShell)**
```powershell
py -m venv .venv
.venv\Scripts\pip install -r python\requirements-dev.txt
```

Depois: `⇧⌘P` → **Python: Select Interpreter** → escolhe o que diz **`.venv`**.

## Passo 6: Esperar pelo Java e pelo C#

- **Java:** abre um ficheiro `.java` e espera 30 a 60 segundos, até o estado **Java** na barra de baixo ficar pronto (👍, sem rodinha a girar). Na primeira vez descarrega o JUnit.
- **C#:** o C# Dev Kit carrega a solução `csharp/Banco.sln` sozinho.

## Passo 7: Confirmar que os testes passam

Abre o painel **Testing** (ícone do tubo de ensaio 🧪, na barra lateral esquerda) → ▶ **Run All Tests**. Tens de ver **42 testes verdes** (14 por linguagem).

Ou no terminal:

| Linguagem | Comando (a partir da pasta `debug-poo`) |
| --- | --- |
| Python | `.venv/bin/python -m pytest python` (Windows: `.venv\Scripts\python -m pytest python`) |
| Java | `cd java && mvn test` (só se tiveres o Maven instalado) |
| C# | `dotnet test csharp/Banco.sln` |

## Passo 8: Confirmar que os breakpoints funcionam

1. Abre `python/conta_bancaria.py`.
2. Clica à esquerda do número da linha **25**: aparece uma **bolinha vermelha** (um breakpoint).
3. Abre o painel **Run and Debug** (`⇧⌘D`, Windows: `Ctrl+Shift+D`), escolhe **Python: ContaBancaria** e carrega em **F5**.
4. ✅ A linha 25 fica **amarela** e a barra de estado fica **laranja**: está tudo pronto!

Se vires a mensagem abaixo, arrancaste com **Run** em vez de **Debug**. Usa **F5**:

```
⚠️  A correr SEM debugger: os breakpoints vão ser ignorados. Usa F5.
```

Repete com **Java: ContaBancaria** (breakpoint na linha 27 de `ContaBancaria.java`) e **C#: ContaBancaria** (linha 29 de `ContaBancaria.cs`).

## Passo 9: Fazer o laboratório

Segue o **[LAB.md](LAB.md)**:

1. A regra de ouro: Run ≠ Debug
2. Visita guiada ao debugger
3. Exercícios A, B e C: debugging em Python, Java e C#
4. Exercício D: um teste falha e o debugger descobre porquê
5. Truques avançados: breakpoints condicionais, logpoints, exceções
6. Método de debugging e boas práticas

Algo não funciona? Vê a secção **9. Resolução de problemas** do [LAB.md](LAB.md).

---

## Estrutura do projeto

```
debug-poo/
├── README.md        ← estás aqui
├── LAB.md           ← o laboratório
├── python/          conta_bancaria.py, main.py, tests/ (pytest)
├── java/            projeto Maven: src/main/java/banco, src/test/java/banco (JUnit 5)
├── csharp/          Banco/ (aplicação) e Banco.Tests/ (xUnit), Banco.sln
└── .vscode/         configurações de debug, tarefas e extensões recomendadas
```

---

<sub>Material didático criado para os alunos da Tokio School.</sub>
