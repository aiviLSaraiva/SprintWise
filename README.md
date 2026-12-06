# SprintWise

**Organizador Acadêmico com Gestão de Projetos, Tarefas e Eventos**

Projeto final da disciplina **Programação Orientada a Objetos (TI0142)** — UFC, semestre 2026/2.

> **Status:** em desenvolvimento  
> **Entrega:** dia 29 ou dia 07 — data ainda a confirmar.

## 1. Visão geral

O SprintWise é uma aplicação voltada a estudantes universitários que precisam organizar atividades de diferentes disciplinas e acompanhar trabalhos acadêmicos com prazos variados.

A proposta é reunir em um único sistema:

- Disciplinas (cadeiras);
- Projetos acadêmicos;
- Tarefas;
- Eventos acadêmicos, como provas, seminários, apresentações e aulas práticas.

O usuário poderá consultar atividades por disciplina ou por data, acompanhar o andamento dos projetos e identificar riscos de atraso.

## 2. Tecnologias e execução

De acordo com a proposta de projeto, a aplicação será desenvolvida em **Java**, com armazenamento local em arquivos e interface inicial por **menus de terminal**. A proposta prevê adaptação para interface gráfica caso exista exigência formal.

| Parte | Definição da proposta |
|---|---|
| Linguagem | Java |
| Persistência | Arquivos locais |
| Interface inicial | Menus de terminal |
| Interface gráfica | Apenas se houver exigência |

A compilação do código-fonte e a execução dos testes automatizados são verificadas pelo GitHub Actions, utilizando Java 17. O fluxo é executado automaticamente após alterações na branch `main` e em solicitações de integração direcionadas a ela.

## 3. Funcionalidades (requisitos funcionais)

### RF01 — Gestão de disciplinas

- Cadastrar, consultar, editar e remover disciplinas.
- Cada disciplina deve ter nome e código obrigatórios, além de professor opcional.
- Consultar as tarefas e os eventos associados a uma disciplina.
- Impedir a exclusão de disciplinas que ainda tenham atividades vinculadas.

### RF02 — Gestão de projetos e tarefas

- Cadastrar, consultar, editar e remover projetos e tarefas.
- Projetos devem conter título, descrição, data de criação e prazo final, podendo estar associados a um componente.
- Tarefas devem conter título, prioridade, prazo, status e descrição opcional.
- Toda tarefa deve estar associada a um projeto ou a um componente.
- Quando uma tarefa pertence a um projeto, ela herda o componente associado ao projeto, caso exista.
- Tarefas independentes de projetos devem estar associadas diretamente a um componente.
- Listar e filtrar tarefas por disciplina, projeto, status, prioridade ou prazo.

### RF03 — Gestão de eventos acadêmicos

- Cadastrar, consultar, editar e remover eventos.
- Exemplos: provas, seminários, apresentações e aulas práticas.
- Cada evento deve ter título, tipo, data, disciplina associada e, quando conhecidas, hora e descrição.
- Consultar eventos em ordem cronológica, por disciplina e próximos compromissos.
- Eventos são independentes das tarefas.

### RF04 — Progresso e risco de atraso

- Calcular o percentual de conclusão de cada projeto com base nas tarefas concluídas.
- Classificar o risco de atraso em baixo, médio ou alto.
- Destacar tarefas vencidas, tarefas próximas do vencimento e projetos que demandem atenção.
- Apresentar os motivos básicos da classificação.
- A análise de risco se aplica a projetos e tarefas com prazo, não a eventos pontuais.

### RF05 — Persistência e recuperação

- Salvar disciplinas, projetos, tarefas e eventos em arquivos locais, mantendo seus relacionamentos.
- Carregar os dados ao iniciar o programa.
- Atualizar o armazenamento após inclusões, edições e remoções.
- Tratar erros de leitura e gravação com mensagens compreensíveis.

### RF06 — Interface, consultas e relatórios

- Disponibilizar menus para navegar pelos módulos e realizar cadastros e consultas.
- Apresentar uma visão geral com tarefas pendentes, atrasadas, prazos próximos, próximos eventos e projetos de maior risco.
- Permitir consultas por disciplina.
- Exibir tarefas e eventos separadamente.
- Apresentar resumos simples de progresso por projeto.

## 4. Regras de negócio

- **RN01 — Dados obrigatórios:** disciplinas precisam de nome; projetos, tarefas e eventos precisam de título. Datas e prazos devem ser válidos quando exigidos.
- **RN02 — Associação com componentes:** toda tarefa deve estar associada a um projeto ou a um componente. Projetos podem ou não possuir um componente associado. Quando uma tarefa pertence a um projeto que possui componente, ela herda esse componente. Tarefas independentes de projetos devem possuir associação direta com um componente.
- **RN03 — Validação de datas:** a data final de um projeto não pode ser anterior à data de criação. O prazo de uma tarefa vinculada não pode ultrapassar o prazo final do projeto.
- **RN04 — Status:** uma tarefa só pode estar pendente, em andamento ou concluída.
- **RN05 — Progresso:** percentual = (quantidade de tarefas concluídas ÷ quantidade total de tarefas) × 100. Projetos sem tarefas têm progresso de 0%.
- **RN06 — Risco:** projetos concluídos não têm risco de atraso. Para projetos em andamento:
  - **Alto:** existe tarefa atrasada ou o prazo final está a até 3 dias e mais da metade das tarefas está pendente.
  - **Médio:** não é alto, o prazo final está a até 7 dias e há tarefas pendentes.
  - **Baixo:** demais casos.
  - A classificação deve ser recalculada quando tarefas ou prazos forem alterados.
- **RN07 — Eventos e tarefas:** eventos não contam como tarefas concluídas e não alteram diretamente o progresso de projetos.
- **RN08 — Integridade:** a exclusão de disciplina ou projeto não pode deixar tarefas ou eventos com referências inválidas. Atividades vinculadas devem ser removidas ou reassociadas antes da exclusão.
- **RN09 — Persistência:** alterações confirmadas devem ser gravadas em arquivos locais e recuperadas na próxima execução.

## 5. Divisão preliminar de responsabilidades

A proposta distribui os módulos entre três integrantes. A participação em testes, revisão e integração é compartilhada.

| Frente | Responsabilidades |
|---|---|
| Integrante 1 | RF01 e RF02: classes principais; disciplinas, projetos e tarefas; associações e validações de datas. |
| Integrante 2 | RF03 e RF04: eventos; cálculo de progresso; classificação de risco e identificação de atrasos. |
| Integrante 3 | RF05 e RF06: persistência em arquivos; menus e consultas; painéis e resumos; integração e tratamento de erros de persistência. |

## 6. Entregáveis

- [ ] Código-fonte
- [ ] Apresentação
- [ ] Relatório

## 7. Próximos passos

- [ ] Definir a estrutura de pacotes e classes.
- [ ] Definir o formato dos arquivos de persistência.
- [ ] Implementar e integrar os módulos RF01–RF06.
- [ ] Testar as regras de negócio RN01–RN09.
- [ ] Preparar a apresentação e o relatório.
- [ ] Confirmar a data final de entrega.

## 8. Organização dos arquivos

O código-fonte está organizado em `src/classes` e `src/servicos`, com diretórios previstos para `src/menus` e `src/persistencia`. Os testes automatizados ficam em `src/testes`, os dados salvos em `data` e os documentos em `docs`. O arquivo [docs/ARQUITETURA.md](docs/ARQUITETURA.md) explica a organização do projeto.

## 9. Como trabalhar no GitHub

As orientações para editar arquivos, usar as branches e enviar alterações estão em [docs/GUIA_GITHUB.md](docs/GUIA_GITHUB.md). A combinação da equipe também está resumida em [CONTRIBUTING.md](CONTRIBUTING.md).
