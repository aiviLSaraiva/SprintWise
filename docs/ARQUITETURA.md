# Organização do SprintWise

Este documento apresenta a estrutura atual do projeto SprintWise e a responsabilidade de cada pacote.

## Estrutura de pastas

```text
SprintWise/
├── src/
│   ├── menus/
│   │   └── TelaPrincipal.java
│   ├── modelo/
│   ├── persistencia/
│   └── servicos/
│       ├── analise/
│       └── gerenciamento/
├── data/
├── docs/
├── .github/
│   └── workflows/
│       └── compilar.yml
├── README.md
└── .gitignore
```

## Responsabilidade de cada pacote

- **src/menus:** contém a interface gráfica principal, construída com Java Swing.
- **src/modelo:** reúne as classes que representam disciplinas, projetos, tarefas, eventos, provas e atividades extracurriculares.
- **src/persistencia:** contém as classes responsáveis por salvar e carregar os dados do projeto em arquivos locais.
- **src/servicos/gerenciamento:** reúne as operações de cadastro, consulta, edição, remoção e filtragem.
- **src/servicos/analise:** calcula o progresso dos projetos e identifica tarefas atrasadas e níveis de risco.
- **data:** pasta destinada aos arquivos de dados gerados durante o uso do programa.
- **docs:** reúne a documentação do projeto.
- **.github/workflows:** contém a configuração de compilação do GitHub Actions.

## Organização dos pacotes Java

Os arquivos declaram os pacotes correspondentes à sua organização lógica:

- Classes do modelo: `package modelo;`
- Gerenciadores: `package gerenciamento;`
- Análise: `package analise;`
- Persistência: `package persistencia;`
- Interface: `package menus;`

Os pacotes `gerenciamento` e `analise` ficam dentro da pasta `src/servicos`, mas mantêm esses nomes nas declarações Java. A compilação reúne os arquivos Java de `src` em conjunto.

## Tecnologias

- Linguagem: Java.
- Interface gráfica: Java Swing.
- Persistência: arquivos locais.
- Versão utilizada na compilação automatizada: Java 17.
- Controle de versão: Git e GitHub.
- Integração contínua: GitHub Actions.

## Compilação e execução

Os comandos abaixo devem ser executados na pasta principal do projeto.

### Windows (PowerShell)

Para compilar todos os arquivos Java:

```powershell
New-Item -ItemType Directory -Force out
$arquivos = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $arquivos
```

Para iniciar a interface:

```powershell
java -cp out menus.TelaPrincipal
```

### Linux e macOS (Bash)

Para compilar todos os arquivos Java:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

Para iniciar a interface:

```bash
java -cp out menus.TelaPrincipal
```

O GitHub Actions compila os arquivos Java quando há alterações nas branches `main`, `marilia`, `amanda` e `livia`, e em Pull Requests direcionados à `main`.
