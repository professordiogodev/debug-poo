# LAB: Debugging e Boas Práticas no VS Code (Python · Java · C#)

> Laboratório da aula de **Debugging e Boas Práticas** da **Tokio School**. Antes de começar, segue o [README.md](README.md) para preparar o ambiente.

O objetivo é parar o programa a meio da execução, espreitar dentro dos objetos e avançar linha a linha. Chega de adivinhar com `print`. No fim vais usar **testes automáticos** para encontrar um bug e confirmar a correção.

```
debug-poo/
├── python/
│   ├── conta_bancaria.py              classe ContaBancaria   (breakpoint: linha 25)
│   ├── main.py                        programa principal
│   ├── tests/test_conta_bancaria.py   testes (pytest)
│   └── requirements-dev.txt
├── java/                              projeto Maven
│   ├── pom.xml
│   ├── src/main/java/banco/ContaBancaria.java   (breakpoint: linha 27)
│   ├── src/main/java/banco/Main.java
│   └── src/test/java/banco/ContaBancariaTest.java   testes (JUnit 5)
├── csharp/
│   ├── Banco.sln
│   ├── Banco/ContaBancaria.cs         (breakpoint: linha 29)
│   ├── Banco/Program.cs
│   └── Banco.Tests/ContaBancariaTests.cs   testes (xUnit)
└── .vscode/
    ├── launch.json       uma configuração de debug por linguagem
    ├── tasks.json        compila o C# antes de fazer debug
    ├── settings.json     ativa os testes no painel Testing
    └── extensions.json   extensões recomendadas
```

---

## 0. A regra de ouro: Run ≠ Debug

Os breakpoints **só** funcionam quando o VS Code arranca o programa **através do debugger**.

| Como arrancas o programa | Debugger? | Breakpoints funcionam? |
| --- | --- | --- |
| `python3 main.py`, `java ...`, `dotnet run` no terminal | ❌ | ❌ |
| ▶ **Run** no canto superior direito do editor (por omissão) | ❌ | ❌ |
| `Ctrl + F5` (Run Without Debugging) | ❌ | ❌ |
| **F5**, ou o ▶ verde no painel **Run and Debug** | ✅ | ✅ |
| ▶ **⌄** no canto superior direito → *"Debug Python File"* / *"Debug Java"* | ✅ | ✅ |

**Como sabes que estás mesmo em debug:**
- Aparece uma barra flutuante no topo: `⏸ ⤼ ⤓ ⤒ ↻ ⏹`
- A barra de estado, em baixo, fica **laranja**
- Quando um breakpoint é atingido, essa linha fica **destacada a amarelo**
- Os três programas avisam-te quando **não** há debugger:
  ```
  ⚠️  A correr SEM debugger: os breakpoints vão ser ignorados. Usa F5.
  ```
  Se vires esta mensagem, paraste no sítio errado: volta a arrancar com **F5**.

---

## 1. Preparar o ambiente (uma vez por computador)

### 1.1 Instalar as ferramentas

| Linguagem | Ferramenta | Verificar no terminal |
| --- | --- | --- |
| Python | Python 3.10 ou superior | `python3 --version` (Windows: `py --version`) |
| Java | JDK 21 ou superior | `java -version` |
| C# | .NET 9 SDK | `dotnet --version` |

### 1.2 Abrir a **pasta** do projeto (não um ficheiro solto)

**File → Open Folder…** → escolhe a pasta `debug-poo`. Ou, no terminal:

```bash
code debug-poo
```

Se abrires só um ficheiro, ou a subpasta `python/`, o VS Code não encontra o `.vscode/launch.json` e o F5 não sabe o que lançar.

### 1.3 Confiar na pasta

Ao abrir, o VS Code pergunta *"Do you trust the authors of the files in this folder?"* → **Yes, I trust the authors**.

> ⚠️ Em **Restricted Mode** (aparece escrito na barra de estado, em baixo, à esquerda) o debug está **desativado**. Para sair: clica em *Restricted Mode* → **Trust**.

### 1.4 Instalar as extensões recomendadas

Aparece um aviso em baixo, à direita: *"Do you want to install the recommended extensions?"* → **Install**.
Se não aparecer: `⇧⌘P` (Windows: `Ctrl+Shift+P`) → **Extensions: Show Recommended Extensions** → instala todas.

| Linguagem | Extensão |
| --- | --- |
| Python | **Python** + **Python Debugger** (`ms-python.python`, `ms-python.debugpy`) |
| Java | **Extension Pack for Java** (`vscjava.vscode-java-pack`) |
| C# | **C# Dev Kit** (`ms-dotnettools.csdevkit`) |

> ⚠️ **Java:** se tiveres a extensão **Oracle Java** (`oracle.oracle-java`), **desativa-a**: Extensions → Oracle Java → **Disable** → *Reload Window*. Entra em conflito com a extensão da Red Hat e é causa frequente de breakpoints que nunca param.

### 1.5 Python: criar o ambiente virtual e instalar o pytest

No terminal do VS Code (`` Ctrl+` ``), na pasta `debug-poo`:

```bash
# macOS / Linux
python3 -m venv .venv
.venv/bin/pip install -r python/requirements-dev.txt

# Windows (PowerShell)
py -m venv .venv
.venv\Scripts\pip install -r python\requirements-dev.txt
```

Depois: `⇧⌘P` → **Python: Select Interpreter** → escolhe o que diz **`.venv`**.

### 1.6 Esperar que o Java e o C# carreguem

- **Java:** na primeira vez, espera 30 a 60 segundos depois de abrires um ficheiro `.java`, até o estado **Java** na barra de baixo ficar pronto (👍, sem rodinha). O Maven descarrega o JUnit automaticamente.
- **C#:** o C# Dev Kit carrega a solução `csharp/Banco.sln` sozinho (vês o painel **Solution Explorer** no Explorer).

### 1.7 Teste rápido (2 minutos)

1. Abre `python/conta_bancaria.py`, clica à esquerda do número da linha **25**: aparece uma **bolinha vermelha**.
2. No painel **Run and Debug** (`⇧⌘D`), escolhe **Python: ContaBancaria** e carrega em **F5**.
3. A linha 25 fica amarela? ✅ Está tudo pronto. Se não ficar, vai à secção **9. Resolução de problemas**.

---

## 2. Visita guiada ao debugger

Abre o painel **Run and Debug**: o ícone do inseto com ▶ na barra lateral esquerda, ou `⇧⌘D`.

```
┌────────────────────────────────────────────────────────────────┐
│ RUN AND DEBUG  [▶ Python: ContaBancaria ⌄] ⚙                   │ ← escolher configuração + arrancar
├──────────────────┬─────────────────────────────────────────────┤
│ ▾ VARIABLES      │  24    def levantar(self, valor):           │
│   self           │ ●25 ▶     if valor <= 0 or valor > ...      │ ← bolinha vermelha = breakpoint
│     _saldo: 100  │  26           raise ValueError(...)         │   amarelo = parado aqui
│   valor: 30      │                                             │
│ ▾ WATCH          │      [⏸ ⤼ ⤓ ⤒ ↻ ⏹]  ← barra de debug        │
│   self._saldo    │                                             │
│ ▾ CALL STACK     ├─────────────────────────────────────────────┤
│   levantar       │ DEBUG CONSOLE                               │
│   main           │ > valor * 2                                 │ ← avaliar código ao vivo
│ ▾ BREAKPOINTS    │ 60.0                                        │
│   ☑ Uncaught Ex. │                                             │
└──────────────────┴─────────────────────────────────────────────┘
```

| Painel | O que mostra |
| --- | --- |
| **Variables** | Todas as variáveis locais e atributos dos objetos na linha onde estás parado. Expande ▸ os objetos para ver os campos |
| **Watch** | Expressões que fixas (ex.: `self._saldo`, `valor > self._saldo`). São reavaliadas a cada passo |
| **Call Stack** | O caminho até aqui (`main` → `levantar`). Clica num nível para ver as variáveis desse nível |
| **Breakpoints** | Todos os breakpoints e as caixas das exceções |
| **Debug Console** | Escreve qualquer expressão e carrega em Enter para a avaliar *agora*, no contexto onde estás parado |

---

## 3. Barra de debug e atalhos (macOS)

> Se as teclas F controlam o brilho ou o volume, carrega também em **Fn** (ex.: `Fn + F5`) ou clica nos botões da barra.

| Botão | Tecla | Ação | Quando usar |
| --- | --- | --- | --- |
| ▶ / ⏸ Continue | `F5` | Corre até ao próximo breakpoint | Já viste o que querias aqui |
| ⤼ Step Over | `F10` | Executa a linha atual e para na seguinte | Confias no método que está a ser chamado |
| ⤓ Step Into | `F11` | Entra *dentro* do método desta linha | Suspeitas que o bug está nesse método |
| ⤒ Step Out | `⇧F11` | Acaba o método atual e volta a quem o chamou | Já viste o suficiente deste método |
| ↻ Restart | `⇧⌘F5` | Reinicia a sessão de debug | Alteraste o código |
| ⏹ Stop | `⇧F5` | Termina o programa | Acabaste |
| Breakpoint | `F9` | Põe/tira um breakpoint na linha do cursor | |

> No Windows/Linux, troca `⌘` por `Ctrl`.

---

## 4. Exercícios de debugging

### Exercício A: Python 🐍

1. Abre `python/conta_bancaria.py`.
2. **Põe um breakpoint**: clica no espaço à esquerda do número da linha **25** (`if valor <= 0 or valor > self._saldo:`). Aparece uma **bolinha vermelha**.
3. Em Run and Debug, escolhe **`Python: ContaBancaria`** na lista.
4. Carrega em **F5**.
5. ✅ O programa para na linha 25. Em **Variables**, expande `self` e confirma:
   - `_saldo = 100.0`
   - `valor = 30.0`
6. Carrega em **F10** (Step Over) duas vezes. Vê a linha amarela a mexer-se e o `_saldo` a passar para `70.0`.
7. Carrega em **F5** (Continue). Volta a parar na linha 25, agora com `valor = 500.0`.
8. Antes de continuar, tenta prever: o `if` vai dar `True`? Escreve `valor > self._saldo` na **Debug Console** para confirmar.
9. Carrega em **F10**. Vais parar no `raise ValueError(...)`. Carrega em **F5**: o debugger para na exceção e mostra o erro.
10. Para com **⇧F5**.

### Exercício B: Java ☕

1. Abre `java/src/main/java/banco/ContaBancaria.java`.
2. Põe um breakpoint na linha **27** (`if (valor <= 0 || valor > this.saldo) {`).
3. Escolhe **`Java: ContaBancaria`** → **F5**.
   *(Alternativa: abre `Main.java` e clica no pequeno **Debug** que aparece por cima de `public static void main`.)*
4. ✅ Parado na linha 27. Em **Variables**, expande `this` → `saldo = 100.0`, `valor = 30.0`.
5. Pratica o **Step Into**: abre `Main.java`, põe um segundo breakpoint na linha **13** (`conta.levantar(30.0);`) e reinicia (`⇧⌘F5`). Quando parar na linha 13, carrega em **F11** para entrar *dentro* do `levantar`, e depois em **⇧F11** (Step Out) para voltar ao `main`. Observa a **Call Stack** em cada passo.
6. Continua até à segunda chamada: `valor = 500.0` → `IllegalArgumentException`.

### Exercício C: C# 🟣

1. Abre `csharp/Banco/ContaBancaria.cs`.
2. Põe um breakpoint na linha **29** (`if (valor <= 0 || valor > Saldo)`).
3. Escolhe **`C#: ContaBancaria`** → **F5**. Compila automaticamente antes (tarefa `build-csharp`).
4. ✅ Parado na linha 29. Em **Variables**, expande `this` → `Saldo = 100`, `valor = 30`.
5. Junta um **Watch**: no painel Watch clica em **+** e escreve `valor > Saldo`. Avança e continua, e vê-o mudar de `false` para `true` no levantamento de 500.
6. Continua → `InvalidOperationException`. O debugger mostra a janela da exceção na linha do `throw`.

---

## 5. Testes automáticos + debugging

Cada linguagem tem **14 testes** sobre a `ContaBancaria`: criação, levantar (incluindo o caso-limite de levantar *todo* o saldo) e depositar.

### 5.1 Correr os testes

**No VS Code:** abre o painel **Testing** (ícone do tubo de ensaio 🧪, na barra lateral) → ▶ **Run All Tests**.
Também aparece um ▶ verde ao lado de cada teste, dentro do ficheiro.

**No terminal** (a partir da pasta `debug-poo`):

| Linguagem | Comando |
| --- | --- |
| Python | `.venv/bin/python -m pytest python` (Windows: `.venv\Scripts\python -m pytest python`) |
| Java | `cd java && mvn test` |
| C# | `dotnet test csharp/Banco.sln` |

### 5.2 Exercício D: um teste falha, o debugger descobre porquê 🐞

Vamos introduzir um bug clássico de **caso-limite** e usar um teste para o apanhar.

1. Escolhe uma linguagem. Na linha do breakpoint (`levantar`), troca **`>`** por **`>=`**:

   | Python (linha 25) | Java (linha 27) | C# (linha 29) |
   | --- | --- | --- |
   | `valor >= self._saldo` | `valor >= this.saldo` | `valor >= Saldo` |

2. Corre todos os testes. Falha **um**: *levantar todo o saldo deixa a conta a zero*.
3. Lê a mensagem de erro do teste. Que exceção apareceu? Em que linha?
4. Põe um breakpoint na linha do `if`.
5. No ficheiro de testes, **clica com o botão direito** no ▶ verde ao lado desse teste → **Debug Test**.
   *(No painel Testing também há um botão 🐞 **Debug Test** ao passar o rato por cima do teste.)*
6. ✅ Paraste dentro do `levantar`, chamado pelo teste. Confirma em **Variables**: `valor = 100`, `saldo = 100`. Avalia `valor >= saldo` na Debug Console. Encontraste o bug!
7. Repõe o `>`, volta a correr os testes: tudo verde ✅.

> **Moral:** o teste disse-te *que* havia um problema; o debugger mostrou-te *porquê*. Quando encontrares um bug "a sério", escreve primeiro um teste que falhe por causa dele, e só depois corrige: assim o bug nunca mais volta.

---

## 6. Truques avançados (depois de o básico funcionar)

### Breakpoint condicional
Para só quando acontece algo interessante.
Botão direito na bolinha vermelha → **Edit Breakpoint…** → **Expression**:

| Python | Java | C# |
| --- | --- | --- |
| `valor > self._saldo` | `valor > this.saldo` | `valor > Saldo` |

Agora ignora o levantamento válido e só para no inválido.

### Hit count
Botão direito na bolinha → **Edit Breakpoint…** → **Hit Count** → `2`. Para só na 2.ª vez que passa ali.

### Logpoint (um `print` sem mexer no código)
Botão direito no espaço à esquerda dos números das linhas → **Add Logpoint…** → `Levantar {valor}, saldo {self._saldo}` (adapta os nomes a cada linguagem).
Aparece um ◆ losango e escreve na Debug Console sem parar o programa. Não há nada para apagar depois.

### Breakpoints de exceções
No painel **Breakpoints**, marca:
- Python: **Uncaught Exceptions** / **Raised Exceptions**
- Java: **Uncaught Exceptions** / **Caught Exceptions**
- C#: **User-Unhandled Exceptions** / **All Exceptions**

Com **Raised / Caught / All** marcado, o debugger para na linha exata onde a exceção é criada, mesmo que um `try/catch` a engula depois. Ótimo para caçar bugs "silenciosos".

### Alterar um valor ao vivo
Em **Variables**, faz duplo clique em `_saldo` / `saldo` / `Saldo`, muda-o (ex.: para `1000`) e continua. O levantamento de 500 passa a funcionar. Serve para testar uma hipótese sem alterar o código.

### Truques da Debug Console
Enquanto estás parado, podes correr qualquer expressão:
```
self._saldo + 50          # Python
this.saldo * 2            // Java
Saldo.ToString("C")       // C#
```

---

## 7. Método de debugging

1. **Lê o stack trace.** Diz-te o ficheiro, a linha e o tipo de exceção.
   *(Python: lê de baixo para cima, a última linha é o erro. Java/C#: de cima para baixo, a primeira linha `at ...` é onde a exceção foi lançada.)*
2. **Reproduz o erro.** Faz com que falhe de propósito, sempre. O melhor é com um **teste**.
3. **Forma uma hipótese.** Pergunta: "que valor *espero* que o `saldo` tenha nesta linha?"
4. **Põe um breakpoint mesmo antes da linha que falha**, carrega em F5 e compara o que esperavas com o que o painel **Variables** mostra.
5. Corrige → **Restart** (`⇧⌘F5`) ou volta a correr os testes → confirma.

---

## 8. Boas práticas (que podes ver neste código)

| Prática | Onde está no código |
| --- | --- |
| **Encapsulamento**: o estado só muda através de métodos | `_saldo` / `private double saldo` / `private set`. Ninguém faz `conta.saldo = -1000` |
| **Validar à entrada (fail fast)**: rejeita dados inválidos logo no construtor/método | `if saldo_inicial < 0: raise ...` |
| **Exceções específicas e mensagens claras** | `ValueError("Valor de levantamento inválido.")`, não um `Exception("erro")` genérico |
| **Separar o modelo do programa** | `ContaBancaria` num ficheiro, `main` / `Main` / `Program` noutro |
| **Nomes que dizem o que fazem** | `levantar`, `depositar`, `saldo_inicial`, e testes como `levantar_todo_o_saldo_deixa_conta_a_zero` |
| **Testes com Arrange / Act / Assert** | comentários no teste `levantar_valor_valido_diminui_saldo` |
| **Um comportamento por teste; testes independentes** | cada teste recebe uma conta nova (`fixture` / `@BeforeEach` / campo do xUnit) |
| **Testar os casos-limite** | levantar exatamente o saldo, `0`, negativos, `100.01` |
| **Testes parametrizados** em vez de copiar e colar | `@pytest.mark.parametrize`, `@ValueSource`, `[InlineData]` |
| **Debugger e logpoints em vez de `print`s espalhados** | não há nada para limpar antes de entregar |
| **Não engolir exceções** (`except: pass`, `catch {}` vazio) | esconde bugs; o debugger só os mostra com *Raised/All Exceptions* |
| **Dinheiro com tipos decimais** | o C# usa `decimal`. Em Python e Java usamos `float`/`double` só para simplificar; num programa a sério usa `Decimal` / `BigDecimal` (experimenta `0.1 + 0.2` na Debug Console de Python) |

---

## 9. Resolução de problemas

| Sintoma | Causa | Solução |
| --- | --- | --- |
| Aparece *"⚠️ A correr SEM debugger"* | Arrancaste com **Run**, não com **Debug** | Usa **F5** / o ▶ verde do Run and Debug (ver §0) |
| O programa corre até ao fim e nunca para | Mesmo motivo | Mesma solução |
| Não fica laranja / não aparece a barra flutuante | Mesmo motivo | Mesma solução |
| F5 não faz nada / pede *"select a debugger"* | `launch.json` não encontrado | Abre a **pasta** `debug-poo` (§1.2), não um ficheiro solto |
| O debug está desativado / "Restricted Mode" na barra de estado | A pasta não é de confiança | Clica em *Restricted Mode* → **Trust** (§1.3) |
| O breakpoint é um **círculo cinzento oco** ("Unverified") | O debugger está a correr outro ficheiro/configuração | Confirma que a configuração na lista corresponde à linguagem do ficheiro |
| Python: *"No module named pytest"* ou testes não aparecem | Interpretador errado | `⇧⌘P` → **Python: Select Interpreter** → `.venv` (§1.5) |
| Python: para em código de bibliotecas que não te interessa | `justMyCode` desligado | Mantém `"justMyCode": true` no `launch.json` |
| Java: breakpoints ocos, erros duplicados, ou falta o "Debug" por cima do `main` | A extensão **Oracle Java** está em conflito com a da Red Hat | Extensions → **Oracle Java** → **Disable** → *Reload Window* |
| Java: F5 fica muito tempo sem fazer nada | O language server de Java ainda está a carregar | Espera que a barra de estado termine |
| Java: *"Main class banco.Main not found"* | Projeto Maven ainda não importado | `⇧⌘P` → **Java: Clean Java Language Server Workspace** → *Restart* |
| C# (macOS + Homebrew): *"You must install or update .NET… found 8.0.x"* | O debugger procura o .NET em `/usr/local/share/dotnet` em vez do do Homebrew | Junta `export DOTNET_ROOT=/opt/homebrew/opt/dotnet/libexec` ao `~/.zshrc`, **fecha o VS Code por completo** (`⌘Q`) e volta a abrir |
| O breakpoint é ignorado depois de editares o código | A sessão/compilação antiga ainda está a correr | **Restart** (`⇧⌘F5`). No C# o restart volta a compilar |
| Não aparece "Run \| Debug" por cima do `main` ou dos testes | CodeLens desligado | Já vem ligado no `.vscode/settings.json` deste projeto (`"editor.codeLens": true`) |

---

## ✅ Checklist

- [ ] Sei a diferença entre **Run** e **Debug**, e reconheço a barra de estado laranja.
- [ ] Consigo pôr um breakpoint e parar nele em Python, Java e C#.
- [ ] Sei usar **Step Over** (`F10`), **Step Into** (`F11`) e **Step Out** (`⇧F11`).
- [ ] Consigo ler os atributos de um objeto em **Variables** e fixar expressões em **Watch**.
- [ ] Consigo avaliar uma expressão na **Debug Console** enquanto o programa está parado.
- [ ] Já usei um **breakpoint condicional** e um **logpoint**.
- [ ] Consigo ler um stack trace e ir ao ficheiro e linha certos.
- [ ] Consigo correr os testes e fazer **Debug Test** a um teste que falha.
- [ ] Sei explicar porque é que testar o **caso-limite** apanhou o bug do `>=`.
