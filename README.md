# SprintWise

**Organizador Acadêmico com Gestão de Projetos, Tarefas e Eventos**

Projeto final da disciplina **Programação Orientada a Objetos (TI0142)** — UFC, semestre 2026/2.

> **Status:** código integrado e testado; relatório e apresentação em preparação.

## 1. Visão geral

O SprintWise é uma aplicação voltada a estudantes universitários que precisam organizar atividades de diferentes disciplinas e acompanhar trabalhos acadêmicos com prazos variados.

A aplicação reúne em um único sistema:

- Disciplinas;
- Projetos acadêmicos;
- Tarefas;
- Eventos acadêmicos, como provas, seminários, apresentações e aulas práticas;
- Atividades extracurriculares.

O usuário pode cadastrar e consultar atividades, acompanhar o andamento dos projetos e identificar prazos próximos e possíveis riscos de atraso.

## 2. Tecnologias e execução

| Parte | Tecnologia |
|---|---|
| Linguagem | Java |
| Interface gráfica | Java Swing |
| Persistência | Arquivos locais |
| Compilação automatizada | Java 17 |
| Controle de versão | Git e GitHub |

### Executar o programa

Os comandos devem ser executados na pasta principal do projeto.

**Windows (PowerShell)**

```powershell
New-Item -ItemType Directory -Force out
$arquivos = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $arquivos
java -cp out menus.TelaPrincipal
```

**Linux e macOS (Terminal)**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out menus.TelaPrincipal
```

Os dados são salvos localmente e carregados quando o programa é iniciado novamente.

## 3. Funcionalidades (requisitos funcionais)

### RF01 — Gestão de disciplinas

- Cadastrar, consultar, editar e remover disciplinas.
- Cada disciplina deve ter nome e código obrigatórios, além de professor opcional.
- Consultar as atividades associadas a uma disciplina.
- Impedir a exclusão de disciplinas que ainda tenham atividades vinculadas.

### RF02 — Gestão de projetos e tarefas

- Cadastrar, consultar, editar e remover projetos e tarefas.
- Projetos devem conter título, descrição, data de criação e prazo final, podendo estar associados a um componente.
- Tarefas devem conter título, prioridade, prazo, status e descrição opcional.
- Toda tarefa deve estar associada a um projeto ou a um componente.
- Quando uma tarefa pertence a um projeto, ela utiliza o componente associado ao projeto, caso exista.
- Tarefas independentes de projetos devem estar associadas diretamente a um componente.
- Listar e filtrar tarefas por disciplina, projeto, status, prioridade ou prazo.

### RF03 — Gestão de eventos acadêmicos

- Cadastrar, consultar, editar e remover eventos.
- Exemplos: provas, seminários, apresentações e aulas práticas.
- Cada evento deve ter título, tipo, data e componente associado; hora e descrição complementam o cadastro.
- Consultar eventos em ordem cronológica, por componente e próximos compromissos.
- Eventos são independentes das tarefas.

### RF04 — Progresso e risco de atraso

- Calcular o percentual de conclusão de cada projeto com base nas tarefas concluídas.
- Classificar o risco de atraso em baixo, médio ou alto.
- Destacar tarefas vencidas, tarefas próximas do vencimento e projetos que demandem atenção.
- Apresentar os motivos básicos da classificação.
- A análise de risco se aplica a projetos e tarefas com prazo, não a eventos pontuais.

### RF05 — Persistência e recuperação

- Salvar disciplinas, projetos, tarefas, eventos e atividades extracurriculares em arquivos locais, mantendo seus relacionamentos.
- Carregar os dados ao iniciar o programa.
- Atualizar o armazenamento após inclusões, edições e remoções.
- Tratar erros de leitura e gravação com mensagens compreensíveis.

### RF06 — Interface, consultas e resumos

- Disponibilizar uma interface gráfica em Java Swing para navegar pelos módulos e realizar cadastros e consultas.
- Apresentar uma visão geral com tarefas pendentes, atrasadas, prazos próximos, próximos eventos e projetos de maior risco.
- Permitir consultas por nome, categoria, componente, status, prioridade e prazo.
- Exibir tarefas e eventos separadamente.
- Apresentar resumos simples de progresso por projeto.

## 4. Regras de negócio

- **RN01 — Dados obrigatórios:** disciplinas precisam de nome e código; projetos, tarefas e eventos precisam de título. Datas e prazos devem ser válidos quando exigidos.
- **RN02 — Associação com componentes:** tarefas devem estar associadas a um projeto ou componente. Projetos podem ou não possuir um componente associado. Quando uma tarefa pertence a um projeto que possui componente, ela utiliza esse componente. Tarefas independentes devem possuir associação direta com um componente cadastrado.
- **RN03 — Validação de datas:** a data final de um projeto não pode ser anterior à data de criação. O prazo de uma tarefa vinculada não pode ultrapassar o prazo final do projeto.
- **RN04 — Status:** uma tarefa só pode estar pendente, em andamento ou concluída.
- **RN05 — Progresso:** percentual = (quantidade de tarefas concluídas ÷ quantidade total de tarefas) × 100. Projetos sem tarefas têm progresso de 0%.
- **RN06 — Risco:** projetos concluídos não têm risco de atraso. Para projetos em andamento:
  - **Alto:** existe tarefa atrasada ou o prazo final está a até 3 dias e mais da metade das tarefas está pendente.
  - **Médio:** não é alto, o prazo final está a até 7 dias e há tarefas pendentes.
  - **Baixo:** demais casos.
  - A classificação é recalculada quando tarefas ou prazos são alterados.
- **RN07 — Eventos e tarefas:** eventos não contam como tarefas concluídas e não alteram diretamente o progresso de projetos.
- **RN08 — Integridade:** a exclusão de disciplina ou projeto não pode deixar atividades vinculadas de forma inconsistente. Atividades vinculadas devem ser removidas antes da exclusão quando necessário.
- **RN09 — Persistência:** alterações confirmadas devem ser gravadas em arquivos locais e recuperadas na próxima execução.

## 5. Divisão de responsabilidades

A implementação foi dividida entre os integrantes da equipe, com participação compartilhada em testes, revisão e integração.

| Frente | Responsabilidades |
|---|---|
| RF01 e RF02 | Disciplinas, projetos, tarefas, associações e validações de datas. |
| RF03 e RF04 | Eventos, cálculo de progresso, classificação de risco e identificação de atrasos. |
| RF05 e RF06 | Persistência em arquivos, interface gráfica, consultas, painéis e tratamento de erros. |

## 6. Entregáveis

- [x] Código-fonte
- [ ] Apresentação
- [ ] Relatório

## 7. Organização dos arquivos

O código-fonte está organizado em `src/modelo`, `src/servicos`, `src/menus` e `src/persistencia`. Os testes automatizados ficam em `src/testes`, os dados salvos em `data` e os documentos em `docs`.

O arquivo [docs/ARQUITETURA.md](docs/ARQUITETURA.md) explica a organização dos pacotes e como compilar e executar o programa.

## 8. Como trabalhar no GitHub

As orientações para editar arquivos, usar as branches e enviar alterações estão em [docs/GUIA_GITHUB.md](docs/GUIA_GITHUB.md). As combinações da equipe também estão resumidas em [CONTRIBUTING.md](CONTRIBUTING.md).
