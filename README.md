# SprintWise

Trabalho de Programação Orientada a Objetos (POO).

O SprintWise é um programa para ajudar a organizar as atividades da faculdade, como disciplinas, projetos, tarefas e eventos.

## Tecnologias

- Java 17
- Java Swing

## Funcionalidades

- Cadastro, edição e exclusão de disciplinas.
- Cadastro de projetos e tarefas, incluindo tarefas independentes vinculadas a componentes, com prazos, prioridades e status.
- Registro de provas, seminários, apresentações, aulas práticas e outros eventos acadêmicos.
- Consultas de disciplinas, projetos, tarefas e eventos por componente, com filtros de tarefas por projeto, status, prioridade e prazo.
- Painel com tarefas pendentes, atrasadas, próximos prazos, eventos e andamento dos projetos.
- Análise do progresso e do risco dos projetos, com percentual de conclusão exibido em cada projeto.
- Salvamento e carregamento dos dados em arquivo local.

## Pastas

- `src/modelo`: classes principais, componentes, disciplinas e atividades extracurriculares.
- `src/menus`: telas do programa.
- `src/servicos/analise`: cálculos de progresso e risco.
- `src/servicos/gerenciamento`: operações de cadastro, edição, exclusão, buscas e filtros.
- `src/persistencia`: código para salvar e carregar os dados.
- `src/testes`: testes automatizados.
- `data`: local do arquivo de dados salvo no computador.

## Como executar

É necessário ter o Java 17 (JDK) instalado. Na pasta principal, abra o terminal e execute:

```bash
javac -d out $(find src -name "*.java")
java -cp out menus.TelaPrincipal
```

No Windows, se o comando `find` não estiver disponível no terminal, compile informando as pastas:

```powershell
javac -d out src/modelo/*.java src/persistencia/*.java src/menus/*.java src/servicos/analise/*.java src/servicos/gerenciamento/*.java src/testes/*.java
java -cp out menus.TelaPrincipal
```

A pasta `out` guarda os arquivos compilados. Os dados cadastrados são salvos localmente em `data/sprintwise.dat` e não são enviados ao GitHub.

## Executar os testes

Depois de compilar, execute:

```bash
java -cp out testes.TestePersistencia
java -cp out testes.TesteAnalise
java -cp out testes.TesteGerenciadores
```

Os mesmos testes também são executados automaticamente pelo GitHub Actions quando há alterações na branch `livia`.
