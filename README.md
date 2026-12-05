# SprintWise

Projeto da disciplina de Programação Orientada a Objetos (POO) da UFC.

O SprintWise é um organizador acadêmico. A ideia é reunir em um só programa as disciplinas, os projetos, as tarefas e os eventos da faculdade.

## Tecnologias

- Java
- Java Swing para a interface
- Arquivos locais para guardar os dados

Não usamos bibliotecas externas nesta primeira versão.

## Funcionalidades do projeto

- Cadastrar e consultar disciplinas
- Organizar projetos e tarefas
- Registrar provas e outros eventos
- Acompanhar prazos e o andamento dos projetos
- Salvar as informações para usar novamente depois

As funções serão implementadas aos poucos durante o desenvolvimento.

## Organização dos arquivos

- `src/modelo`: classes que representam disciplinas, projetos, tarefas e eventos
- `src/menus`: telas feitas com Java Swing
- `src/servicos`: operações e regras do programa
- `src/persistencia`: leitura e gravação dos dados
- `data`: arquivos usados para guardar as informações
- `testes`: testes feitos pela equipe
- `docs`: documentos do projeto

## Como abrir a interface

É necessário ter o Java instalado. Na pasta principal do projeto, execute:

```bash
javac -d out src/menus/TelaPrincipal.java
java -cp out menus.TelaPrincipal
```

A tela principal já permite navegar pelas áreas do sistema. Os cadastros e as outras funções ainda serão ligados a cada tela conforme forem desenvolvidos.
