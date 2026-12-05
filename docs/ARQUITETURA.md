# Organização do projeto

O projeto foi separado em algumas pastas para facilitar o trabalho da equipe.

```text
SprintWise/
├── src/
│   ├── modelo/
│   ├── menus/
│   ├── servicos/
│   └── persistencia/
├── testes/
├── data/
├── docs/
└── README.md
```

## Pastas

- **modelo:** classes que guardam as informações do sistema, como Disciplina, Projeto, Tarefa e Evento.
- **menus:** janelas e telas feitas com Java Swing.
- **servicos:** operações do programa, como cadastrar e consultar informações.
- **persistencia:** parte responsável por salvar e carregar os dados.
- **testes:** arquivos usados para testar o funcionamento do programa.
- **data:** local onde os dados poderão ser guardados.
- **docs:** documentos e orientações do trabalho.

As classes de modelo representam os dados. As telas permitem que a pessoa use o programa. Os serviços fazem as operações e a persistência será usada para guardar as informações em arquivos.

A equipe pode ajustar essa organização se perceber que alguma pasta não será necessária.
