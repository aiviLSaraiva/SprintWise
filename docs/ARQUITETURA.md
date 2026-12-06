# Organização do SprintWise

Este documento apresenta a estrutura atual do projeto SprintWise e a responsabilidade de cada pacote.

## Estrutura de pastas

```text
SprintWise/
├── src/
│   ├── classes/
│   │   └── modelo/
│   ├── servicos/
│   │   ├── gerenciamento/
│   │   └── excecoes/
│   ├── menus/
│   ├── persistencia/
│   └── testes/
├── data/
├── docs/
├── .github/
│   └── workflows/
│       └── compilar.yml
├── README.md
└── .gitignore
```

## Responsabilidade de cada pacote

- **src/classes/modelo:** contém as classes que representam os elementos do sistema, como `Atividade`, `Componente`, `Disciplina`, `Extracurricular`, `Projeto`, `Tarefa`, `Evento` e `Prova`.
- **src/servicos/gerenciamento:** contém as classes responsáveis pelas operações de cadastro, consulta, edição, remoção e filtragem dos elementos do sistema.
- **src/servicos/excecoes:** contém as exceções personalizadas utilizadas para tratar situações inválidas e violações das regras de negócio.
- **src/menus:** destinado às classes responsáveis pela interação com o usuário.
- **src/persistencia:** destinado às funcionalidades de armazenamento e recuperação de dados.
- **src/testes:** contém classes utilizadas para testar as funcionalidades implementadas.
- **data:** destinado aos arquivos de armazenamento dos dados.
- **docs:** reúne a documentação do projeto.
- **.github/workflows:** contém os fluxos automatizados do GitHub Actions, incluindo a compilação e execução dos testes.

## Organização dos pacotes Java

Os arquivos devem declarar o pacote correspondente à sua organização lógica.

Exemplos:

- Classes de modelo utilizam `package modelo;`.
- Classes de gerenciamento utilizam `package gerenciamento;`.
- Exceções utilizam `package excecoes;`.
- Testes utilizam `package testes;`.

A estrutura de diretórios e os pacotes são organizados para permitir a compilação conjunta dos arquivos Java.

## Tecnologias

- Linguagem: Java.
- Versão utilizada na compilação automatizada: Java 17.
- Controle de versão: Git e GitHub.
- Integração contínua: GitHub Actions.

## Compilação e testes

O projeto possui um fluxo automatizado no GitHub Actions que:

1. Baixa o código do repositório.
2. Configura o ambiente Java 17.
3. Compila os arquivos Java presentes em `src`.
4. Executa a classe `testes.TesteRF01RF02`.

O fluxo é executado após alterações na branch `main` e em solicitações de integração direcionadas a ela.
