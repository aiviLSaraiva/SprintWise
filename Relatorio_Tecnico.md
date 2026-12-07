# Relatório Técnico — Projeto de Programação Orientada a Objetos

**Nome do Projeto:** SprintWise — Organizador Acadêmico com Gestão de Projetos, Tarefas e Eventos.

**Integrantes:**
- Lívia Saraiva da Costa — Matrícula: [598753] / GitHub: `aiviLSaraiva`
- Marília Mascarenhas — Matrícula: [604953] / GitHub: `mariliamr`
- Amanda de Lima — Matrícula: [600595] / GitHub: `amanda-lieoli` 

**Linguagem / Versão:** Java 17.

**Interface gráfica:** Java Swing.

**Link do Repositório:** https://github.com/aiviLSaraiva/SprintWise

---

## 1. Visão Geral e Arquitetura

### 1.1. Objetivo da Aplicação

O SprintWise é uma aplicação voltada a estudantes universitários que precisam organizar atividades de diferentes disciplinas e acompanhar trabalhos acadêmicos com prazos variados. A aplicação reúne em um único sistema disciplinas, projetos acadêmicos, tarefas, eventos e atividades extracurriculares. O usuário pode cadastrar e consultar essas informações, acompanhar o andamento dos projetos e identificar prazos próximos e possíveis riscos de atraso. Dessa forma, o sistema facilita a organização das responsabilidades acadêmicas durante o semestre.

### 1.2. Organização de Pastas e Pacotes

O código-fonte está dividido em pastas de acordo com a responsabilidade de cada parte do sistema:

```text
src/
├── menus/
│   └── TelaPrincipal.java
├── modelo/
│   ├── Atividade.java
│   ├── Componente.java
│   ├── Disciplina.java
│   ├── Extracurricular.java
│   ├── Evento.java
│   ├── Prova.java
│   ├── Projeto.java
│   ├── Tarefa.java
│   └── TipoEvento.java
├── persistencia/
│   ├── DadosProjeto.java
│   └── GerenciadorArquivos.java
├── servicos/
│   ├── analise/
│   │   ├── AnalisadorProgresso.java
│   │   ├── AnalisadorRisco.java
│   │   ├── NivelRisco.java
│   │   └── ResultadoRisco.java
│   └── gerenciamento/
│       ├── DisciplinaManager.java
│       ├── EventoManager.java
│       ├── ExtracurricularManager.java
│       ├── ProjetoManager.java
│       └── TarefaManager.java
```

**Responsabilidade das partes:**

- **modelo:** representa os elementos do sistema, seus atributos, relacionamentos e validações.
- **servicos/gerenciamento:** reúne as operações de cadastro, edição, busca, remoção e filtragem.
- **servicos/analise:** calcula o progresso dos projetos e classifica os riscos de atraso.
- **menus:** contém a interface gráfica em Java Swing e a interação com o usuário.
- **persistencia:** salva e recupera os dados em arquivos locais.

As classes dos serviços estão armazenadas nas pastas `servicos/gerenciamento` e `servicos/analise`; seus nomes de pacote Java são `gerenciamento` e `analise`, respectivamente.

---

## 2. Aplicação dos Pilares de POO

### 2.1. Abstração e Principais Classes

**Principais entidades modeladas:**

1. **Disciplina:** representa uma matéria cursada pelo estudante, com nome, professor e código.
2. **Projeto:** representa um trabalho acadêmico, com título, descrição, datas e tarefas associadas.
3. **Tarefa:** representa uma atividade a realizar, com prazo, prioridade e status.
4. **Evento:** representa compromissos acadêmicos, com data, horário e tipo.
5. **Prova:** representa um tipo específico de evento e acrescenta o conteúdo da avaliação.

**Justificativa:**

As classes foram definidas a partir dos elementos que possuem informações e responsabilidades próprias no contexto acadêmico. Por exemplo, uma tarefa precisa armazenar prazo, prioridade e status, enquanto um projeto possui prazo final e pode reunir várias tarefas. As classes abstratas `Atividade` e `Componente` também reúnem características comuns, evitando repetição de código.

### 2.2. Encapsulamento

**Onde foi aplicado:** `Tarefa.java`, `Projeto.java` e `Componente.java`.

**Motivação:**

Os atributos são declarados como privados (`private`), evitando que outras classes alterem diretamente os dados. As mudanças são feitas por métodos que validam os valores antes de atualizar o objeto. Na classe `Tarefa`, por exemplo, os métodos verificam se a prioridade e o status pertencem às opções aceitas pelo sistema.

**Trecho de código — `Tarefa.java`:**

```java
public void setPrioridade(String prioridade) {
    validarPrioridade(prioridade);
    this.prioridade = prioridade;
}

public void setStatus(String status) {
    validarStatus(status);
    this.status = status;
}
```

Assim, o encapsulamento ajuda a manter os dados consistentes e impede alterações com valores inválidos.

### 2.3. Herança e Classes Abstratas

**Hierarquias criadas:**

- `Atividade` é uma classe abstrata estendida por `Projeto`, `Tarefa` e `Evento`.
- `Componente` é uma classe abstrata estendida por `Disciplina` e `Extracurricular`.
- `Prova` estende `Evento`.

**Motivação:**

A herança foi utilizada para reunir características comuns e evitar repetições. Projetos, tarefas e eventos possuem título, descrição e podem estar associados a um componente, por isso essas informações ficam em `Atividade`. Disciplinas e atividades extracurriculares compartilham nome e lista de atividades, reunidos em `Componente`. A classe `Prova` estende `Evento` porque uma prova é um tipo de evento acadêmico, mas possui também o atributo específico `conteudo`.

**Trecho de código — `Atividade.java`:**

```java
public abstract class Atividade {
    private String titulo;
    private String descricao;
    private Componente componente;

    public Atividade(String titulo, String descricao,
                     Componente componente) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.componente = componente;
    }
}
```

**Trecho de código — `Prova.java`:**

```java
public class Prova extends Evento {
    private String conteudo;

    public Prova(String titulo, String descricao,
                 LocalDate data, LocalTime hora,
                 Componente componente, String conteudo) {
        super(titulo, descricao, data, hora,
              componente, TipoEvento.PROVA);
        setConteudo(conteudo);
    }
}
```

### 2.4. Polimorfismo

**Cenário de uso:**

O polimorfismo aparece quando uma referência de uma classe mais geral pode trabalhar com objetos de suas subclasses. Na classe `Componente`, por exemplo, existe uma lista do tipo `Atividade`, que pode armazenar projetos, tarefas e eventos. Dessa forma, o componente consegue manter diferentes tipos de atividade em uma mesma lista, sem precisar criar uma lista separada para cada classe.

**Classes envolvidas:** `Atividade.java` e `Componente.java`.

**Trecho de código — `Componente.java`:**

```java
private List<Atividade> atividades;

public void adicionarAtividade(Atividade atividade) {
    if (atividade == null) {
        throw new IllegalArgumentException(
            "A atividade não pode ser nula.");
    }

    if (!atividades.contains(atividade)) {
        atividades.add(atividade);
    }
}
```

O método recebe uma referência do tipo `Atividade`, permitindo receber objetos de suas subclasses, como `Projeto`, `Tarefa` e `Evento`.

### 2.5. Interfaces (Contratos)

**Interfaces próprias criadas:** Não foram criadas interfaces próprias no projeto.

**Motivação:**

A organização das funcionalidades foi feita principalmente com classes concretas, classes abstratas e herança. As classes abstratas `Atividade` e `Componente` foram suficientes para reunir características e comportamentos compartilhados. Por isso, não foi necessário criar interfaces adicionais para a implementação atual.

---

## 3. Tratamento de Exceções

O projeto utiliza exceções da própria linguagem Java para impedir operações inválidas e tratar problemas durante a execução. Não foram criadas classes personalizadas de exceção.

| Nome da Exceção | Quando é lançada | Onde é tratada |
|---|---|---|
| `IllegalArgumentException` | Quando são informados dados inválidos, como título vazio, prioridade incorreta, associação inválida ou prazo fora da regra. | Nos gerenciadores e na interface `TelaPrincipal.java`, por meio de blocos `try/catch`. |
| `IOException` | Quando ocorre um problema ao salvar ou carregar os dados nos arquivos locais. | Em `TelaPrincipal.java`, nos métodos de salvamento e carregamento. |
| `ClassNotFoundException` | Quando a leitura de um arquivo serializado encontra uma classe que não pode ser localizada. | Em `TelaPrincipal.java`, no carregamento dos dados. |
| `DateTimeParseException` | Quando uma data ou horário digitado não corresponde ao formato esperado. | Em `TelaPrincipal.java`, nos formulários que recebem datas e horários. |

As exceções permitem que o sistema apresente mensagens compreensíveis e impeça operações inválidas sem encerrar inesperadamente a aplicação.

---

## 4. Desafios Técnicos e Evolução do Código

Um dos desafios do desenvolvimento foi organizar as funcionalidades sem concentrar todas as operações na interface gráfica. Também foi necessário definir como disciplinas, projetos, tarefas e eventos seriam relacionados e como essas informações seriam mantidas depois que o programa fosse fechado.

Para lidar com essas questões, o código foi dividido em partes com responsabilidades diferentes. As operações de cadastro e consulta ficaram em classes gerenciadoras, enquanto os cálculos de progresso e risco foram separados em classes de análise. A persistência também foi separada da interface, permitindo salvar e recuperar os dados por meio de arquivos locais.

Outro cuidado foi implementar validações para evitar situações inconsistentes, como tarefas com prazo posterior ao prazo final do projeto, títulos duplicados e exclusão de elementos que ainda possuem atividades vinculadas. Essa organização facilitou as verificações e a manutenção do código.

---

## 5. Instruções de Execução

### 5.1. Pré-requisitos e Comandos para Rodar

**Pré-requisitos:**
- Java Development Kit (JDK) 17.
- Nenhuma biblioteca externa é necessária.

**Passo a passo no Windows (PowerShell):**

Execute os comandos na pasta principal do projeto:

```powershell
New-Item -ItemType Directory -Force out

$arquivos = Get-ChildItem -Path src -Recurse -Filter *.java |
ForEach-Object { $_.FullName }

javac -encoding UTF-8 -d out $arquivos
java -cp out menus.TelaPrincipal
```

Após a compilação, a janela principal do SprintWise será aberta.

### 5.2. Roteiro para Validação (Passo a Passo)

**1. Fluxo principal (sucesso):**

1. Iniciar o programa.
2. Cadastrar uma disciplina.
3. Cadastrar um projeto associado à disciplina.
4. Cadastrar tarefas para o projeto, informando título, prazo, prioridade e status.
5. Alterar o status de uma tarefa para concluída.
6. Consultar o projeto e verificar a atualização do percentual de progresso.
7. Cadastrar um evento acadêmico, como uma prova ou apresentação.
8. Fechar e abrir novamente o programa para verificar se os dados foram preservados.

**Resultado esperado:** o sistema deve permitir os cadastros e consultas, atualizar o progresso do projeto e recuperar os dados salvos na próxima execução.

**2. Fluxo de exceção (erro esperado):**

1. Iniciar o programa.
2. Cadastrar uma disciplina.
3. Tentar cadastrar outra disciplina com o mesmo código.
4. Verificar se o sistema impede o cadastro duplicado e apresenta uma mensagem.
5. Tentar cadastrar uma tarefa com prazo posterior ao prazo final do projeto.
6. Verificar se a operação é impedida e se a mensagem correspondente é apresentada.

**Resultado esperado:** o sistema deve identificar os dados inválidos, impedir as operações e apresentar mensagens compreensíveis.

