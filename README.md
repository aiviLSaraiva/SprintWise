# SprintWise

Trabalho de Programação Orientada a Objetos (POO).

O SprintWise é um programa para ajudar a organizar as atividades da faculdade, como disciplinas, projetos, tarefas e eventos.

## Tecnologias

- Java
- Java Swing

## O que o programa pretende fazer

- Cadastrar disciplinas
- Organizar projetos e tarefas
- Registrar provas e outros eventos
- Acompanhar prazos
- Guardar os dados em arquivos

O programa ainda está em desenvolvimento. Algumas partes já começaram e outras serão feitas aos poucos.

## Pastas

- `src/modelo`: classes principais do trabalho.
- `src/menus`: telas do programa.
- `src/servicos`: operações usadas pelas telas.
- `src/persistencia`: arquivos e código para salvar os dados.
- `data`: local dos dados salvos.
- `testes`: testes do programa.

## Como executar

É necessário ter o Java (JDK) instalado. Na pasta principal, abra o terminal e execute:

```bash
javac -d out src/modelo/*.java src/persistencia/*.java src/menus/*.java
java -cp out menus.TelaPrincipal
```

A pasta `out` será criada para guardar os arquivos compilados.
