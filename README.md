# SprintWise

Projeto de POO da UFC.

O SprintWise é um organizador acadêmico para reunir disciplinas, projetos, tarefas e eventos da faculdade.

## Tecnologias

- Java
- Java Swing
- Arquivos locais (parte de persistência ainda será desenvolvida)

## Funcionalidades planejadas

- Cadastrar disciplinas
- Organizar projetos e tarefas
- Registrar provas e outros eventos
- Acompanhar prazos
- Salvar os dados para usar depois

As funções estão sendo feitas aos poucos. No momento, a interface principal permite navegar pelas áreas do sistema e algumas classes do modelo já foram criadas.

## Organização

- `src/modelo`: classes de Disciplina, Projeto, Tarefa e Evento
- `src/menus`: telas do programa
- `src/servicos`: operações usadas pelas telas
- `src/persistencia`: leitura e gravação dos dados
- `data`: arquivos de dados
- `testes`: testes do programa
- `docs`: documentos do projeto

## Executar

É necessário ter o JDK instalado. Na pasta principal, abra o terminal e execute:

```bash
javac -d out src/modelo/*.java src/menus/*.java
java -cp out menus.TelaPrincipal
```

A pasta `out` será criada para guardar os arquivos compilados.
