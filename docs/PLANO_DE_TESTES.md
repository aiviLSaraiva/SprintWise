# Plano de testes do SprintWise

Esta lista registra as verificações realizadas no programa. Os testes automatizados são executados pelo GitHub Actions; os testes manuais foram conferidos na interface gráfica.

## Disciplinas, projetos e tarefas

- [x] Cadastrar, consultar, editar e remover disciplinas.
- [x] Cadastrar, consultar, editar e remover projetos.
- [x] Cadastrar, consultar, editar e remover tarefas.
- [x] Validar títulos, códigos e dados obrigatórios.
- [x] Conferir associações entre tarefas, projetos e componentes.
- [x] Conferir se os prazos respeitam as regras do projeto.
- [x] Conferir filtros por componente, projeto, status, prioridade e prazo.

## Eventos e atividades extracurriculares

- [x] Cadastrar, consultar, editar e remover eventos.
- [x] Validar dados obrigatórios e impedir eventos inválidos.
- [x] Mostrar eventos em ordem cronológica.
- [x] Manter eventos separados das tarefas na análise de progresso.
- [x] Cadastrar, editar e remover atividades extracurriculares.
- [x] Associar tarefas independentes a componentes cadastrados.

## Progresso e atrasos

- [x] Projeto sem tarefas mostra 0% de progresso.
- [x] Projeto com todas as tarefas concluídas mostra 100%.
- [x] Projeto com tarefas parcialmente concluídas mostra o percentual correto.
- [x] Conferir classificações de risco conforme a RN06.
- [x] Identificar tarefas atrasadas e próximas do vencimento.
- [x] Atualizar os indicadores do painel com base nos dados cadastrados.

## Salvamento dos dados

- [x] Salvar disciplinas, projetos, tarefas, eventos e atividades extracurriculares.
- [x] Fechar e abrir o programa e conferir se os dados continuam salvos.
- [x] Conferir se as ligações entre os dados foram mantidas.
- [x] Testes automatizados detectam erros ao ler um arquivo corrompido e ao salvar em um destino inválido.
- [ ] Mostrar uma mensagem compreensível quando houver erro ao ler ou salvar um arquivo.

## Interface e consultas

- [x] Conferir a navegação entre as telas.
- [x] Consultar disciplinas, projetos, tarefas e eventos.
- [x] Conferir os filtros e resultados das consultas.
- [x] Mostrar tarefas pendentes e atrasadas.
- [x] Mostrar prazos próximos e próximos eventos.
- [x] Mostrar o progresso e o nível de risco dos projetos.

## Testes automatizados

O GitHub Actions compila o projeto e executa:

- `testes.TestePersistencia`
- `testes.TesteAnalise`
- `testes.TesteGerenciadores`

A execução local mais recente confirmou a compilação e a aprovação dos três conjuntos de testes. O teste de persistência também verifica o tratamento de erros de leitura e gravação.
