package menus;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import modelo.Disciplina;
import modelo.Componente;
import modelo.Extracurricular;
import modelo.Evento;
import modelo.Projeto;
import modelo.Prova;
import modelo.TipoEvento;
import modelo.Tarefa;
import gerenciamento.DisciplinaManager;
import gerenciamento.ProjetoManager;
import gerenciamento.TarefaManager;
import gerenciamento.EventoManager;
import gerenciamento.ExtracurricularManager;
import analise.AnalisadorProgresso;
import analise.AnalisadorRisco;
import analise.NivelRisco;
import persistencia.DadosProjeto;
import persistencia.GerenciadorArquivos;

/**
 * Janela principal do SprintWise e ponto de entrada da interface Swing.
 */
public class TelaPrincipal extends JFrame {
    // Cores usadas nas telas para manter o mesmo padrão visual.
    private static final Color AZUL_ESCURO = new Color(23, 37, 84);
    private static final Color AZUL_ATIVO = new Color(43, 78, 160);
    private static final Color FUNDO = new Color(245, 247, 251);
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SECUNDARIO = new Color(107, 114, 128);
    private static final Color BRANCO = Color.WHITE;

    // Componentes que controlam a troca de páginas e o título do cabeçalho.
    private final CardLayout gerenciadorDeTelas = new CardLayout();
    private final JPanel areaDeConteudo = new JPanel(gerenciadorDeTelas);
    private final JLabel tituloDaPagina = new JLabel("Visão geral");
    private final Map<String, JButton> botoesDeNavegacao = new LinkedHashMap<String, JButton>();
    // Listas principais mantidas na memória enquanto o programa está aberto.
    private final List<Disciplina> disciplinas = new ArrayList<Disciplina>();
    private final List<Extracurricular> extracurriculares = new ArrayList<Extracurricular>();
    private final List<Componente> componentes = new ArrayList<Componente>();
    // Modelos usados pelas JLists para refletir os cadastros na interface.
    private final DefaultListModel<Extracurricular> modeloListaExtracurriculares = new DefaultListModel<Extracurricular>();
    private JList<Extracurricular> listaExtracurriculares;
    private final DefaultListModel<Tarefa> modeloListaTarefasExtras = new DefaultListModel<Tarefa>();
    private JList<Tarefa> listaTarefasExtras;
    private final DefaultListModel<Disciplina> modeloListaDisciplinas = new DefaultListModel<Disciplina>();
    private final List<Projeto> projetos = new ArrayList<Projeto>();
    private final DefaultListModel<Projeto> modeloListaProjetos = new DefaultListModel<Projeto>();
    private final DefaultListModel<Tarefa> modeloListaTarefas = new DefaultListModel<Tarefa>();
    private final List<Evento> eventos = new ArrayList<Evento>();
    // Gerenciadores concentram as operações de cadastro e alteração dos dados.
    private final DisciplinaManager gerenciadorDisciplinas = new DisciplinaManager(disciplinas);
    private final ProjetoManager gerenciadorProjetos = new ProjetoManager(projetos);
    private final TarefaManager gerenciadorTarefas = new TarefaManager(projetos, componentes);
    private final EventoManager gerenciadorEventos = new EventoManager(eventos, componentes);
    private final ExtracurricularManager gerenciadorExtracurriculares = new ExtracurricularManager(extracurriculares);
    private final DefaultListModel<Evento> modeloListaEventos = new DefaultListModel<Evento>();
    private JList<Evento> listaEventos;
    // Referências aos valores exibidos nos cartões do painel inicial.
    private JLabel resumoPendentes;
    private JLabel resumoAtrasadas;
    private JLabel resumoProximas;
    private JLabel resumoEventos;
    private JLabel resumoRisco;
    private JLabel resumoConclusao;
    // Campos usados pela tela de consultas.
    private JComboBox<String> filtroConsulta;
    private JComboBox<Object> filtroComponenteConsulta;
    private JTextField campoConsulta;
    private DefaultListModel<String> modeloResultadosConsulta = new DefaultListModel<String>();
    private JList<Disciplina> listaDisciplinas;
    private JList<Projeto> listaProjetos;
    private JList<Tarefa> listaTarefas;
    private String paginaAtual = "inicio";

    public TelaPrincipal() {
        super("SprintWise | Organizador Acadêmico");
        configurarJanela();
        carregarDados();
        montarNavegacao();
        montarAreaPrincipal();
        registrarTelas();
        atualizarNavegacao("inicio");
    }


    // Recupera do arquivo os cadastros que já existiam e coloca cada lista na memória do programa.
    private void carregarDados() {
        try {
            DadosProjeto dados = GerenciadorArquivos.carregar();
            if (dados != null) {
                disciplinas.addAll(dados.getDisciplinas());
                extracurriculares.addAll(dados.getExtracurriculares());
                componentes.addAll(disciplinas);
                componentes.addAll(extracurriculares);
                projetos.addAll(dados.getProjetos());
                eventos.addAll(dados.getEventos());
            }
        } catch (IOException | ClassNotFoundException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar os dados salvos. O programa será aberto sem esses dados.",
                    "Erro ao carregar", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Reúne as listas atuais e pede à classe de persistência para gravar tudo no arquivo.
    private void salvarDados() {
        DadosProjeto dados = new DadosProjeto(disciplinas, projetos, eventos, extracurriculares);
        try {
            GerenciadorArquivos.salvar(dados);
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar os dados. Confira a pasta do projeto e tente novamente.",
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Define o tamanho, o comportamento ao fechar e o posicionamento da janela principal.
    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    // Monta o menu lateral com os botões que levam para cada área do sistema.
    private void montarNavegacao() {
        JPanel menuLateral = new JPanel();
        menuLateral.setBackground(AZUL_ESCURO);
        menuLateral.setPreferredSize(new Dimension(238, 0));
        menuLateral.setBorder(new EmptyBorder(28, 18, 24, 18));
        menuLateral.setLayout(new BoxLayout(menuLateral, BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("SprintWise");
        marca.setForeground(BRANCO);
        marca.setFont(new Font("SansSerif", Font.BOLD, 25));
        marca.setAlignmentX(LEFT_ALIGNMENT);
        menuLateral.add(marca);

        JLabel subtitulo = new JLabel("ORGANIZADOR ACADÊMICO");
        subtitulo.setForeground(new Color(190, 205, 235));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitulo.setBorder(new EmptyBorder(5, 1, 34, 0));
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);
        menuLateral.add(subtitulo);

        adicionarBotaoDeNavegacao(menuLateral, "inicio", "Visão geral");
        adicionarBotaoDeNavegacao(menuLateral, "disciplinas", "Disciplinas");
        adicionarBotaoDeNavegacao(menuLateral, "extras", "Atividades extras");
        adicionarBotaoDeNavegacao(menuLateral, "projetos", "Projetos e tarefas");
        adicionarBotaoDeNavegacao(menuLateral, "eventos", "Eventos");
        adicionarBotaoDeNavegacao(menuLateral, "consultas", "Consultas");
        add(menuLateral, BorderLayout.WEST);
    }

    // Cria um botão do menu e associa o clique dele à abertura da página correspondente.
    private void adicionarBotaoDeNavegacao(JPanel menu, final String chave, String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botao.setPreferredSize(new Dimension(195, 44));
        botao.setBorder(new EmptyBorder(0, 14, 0, 10));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.addActionListener(evento -> mostrarPagina(chave));
        botoesDeNavegacao.put(chave, botao);
        menu.add(botao);
        menu.add(Box.createVerticalStrut(7));
    }

    // Prepara o cabeçalho e a região central onde as telas são exibidas.
    private void montarAreaPrincipal() {
        JPanel areaPrincipal = new JPanel(new BorderLayout());
        areaPrincipal.setBackground(FUNDO);

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(BRANCO);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 233, 240)),
                new EmptyBorder(22, 30, 22, 30)));

        tituloDaPagina.setFont(new Font("SansSerif", Font.BOLD, 21));
        tituloDaPagina.setForeground(TEXTO);
        cabecalho.add(tituloDaPagina, BorderLayout.WEST);

        JLabel identificacao = new JLabel("SPRINTWISE");
        identificacao.setFont(new Font("SansSerif", Font.BOLD, 10));
        identificacao.setForeground(TEXTO_SECUNDARIO);
        cabecalho.add(identificacao, BorderLayout.EAST);

        areaDeConteudo.setBackground(FUNDO);
        areaDeConteudo.setBorder(new EmptyBorder(28, 30, 30, 30));
        areaPrincipal.add(cabecalho, BorderLayout.NORTH);
        areaPrincipal.add(areaDeConteudo, BorderLayout.CENTER);
        add(areaPrincipal, BorderLayout.CENTER);
    }

    // Cria as telas do sistema e registra cada uma com uma chave usada pelo CardLayout.
    private void registrarTelas() {
        areaDeConteudo.add(criarTelaInicial(), "inicio");
        areaDeConteudo.add(criarTelaDisciplinas(), "disciplinas");
        areaDeConteudo.add(criarTelaExtracurriculares(), "extras");
        areaDeConteudo.add(criarTelaProjetosTarefas(), "projetos");
        areaDeConteudo.add(criarTelaEventos(), "eventos");
        areaDeConteudo.add(criarTelaConsultas(), "consultas");
    }

    // Monta o painel de visão geral com os indicadores principais do SprintWise.
    private JPanel criarTelaInicial() {
        JPanel painel = new JPanel(new BorderLayout(0, 20));
        painel.setOpaque(false);
        JPanel introducao = new JPanel();
        introducao.setOpaque(false);
        introducao.setLayout(new BoxLayout(introducao, BoxLayout.Y_AXIS));
        JLabel saudacao = new JLabel("Bem-vinda ao SprintWise!");
        saudacao.setFont(new Font("SansSerif", Font.BOLD, 25));
        saudacao.setForeground(TEXTO);
        JLabel descricao = new JLabel("Acompanhe suas atividades e os próximos prazos.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(8, 0, 0, 0));
        introducao.add(saudacao);
        introducao.add(descricao);

        JPanel indicadores = new JPanel(new GridLayout(2, 3, 12, 12));
        indicadores.setOpaque(false);
        resumoPendentes = new JLabel("0");
        resumoAtrasadas = new JLabel("0");
        resumoProximas = new JLabel("0");
        resumoEventos = new JLabel("0");
        resumoRisco = new JLabel("0");
        resumoConclusao = new JLabel("0%");
        indicadores.add(criarCartaoResumo("Tarefas pendentes", resumoPendentes));
        indicadores.add(criarCartaoResumo("Tarefas atrasadas", resumoAtrasadas));
        indicadores.add(criarCartaoResumo("Prazos nos próximos 7 dias", resumoProximas));
        indicadores.add(criarCartaoResumo("Eventos nos próximos 7 dias", resumoEventos));
        indicadores.add(criarCartaoResumo("Projetos em atenção", resumoRisco));
        indicadores.add(criarCartaoResumo("Tarefas concluídas", resumoConclusao));

        JLabel observacao = new JLabel("Os indicadores são atualizados com base nos dados cadastrados.");
        observacao.setForeground(TEXTO_SECUNDARIO);
        observacao.setFont(new Font("SansSerif", Font.PLAIN, 12));
        painel.add(introducao, BorderLayout.NORTH);
        painel.add(indicadores, BorderLayout.CENTER);
        painel.add(observacao, BorderLayout.SOUTH);
        atualizarResumo();
        return painel;
    }

    // Cria um cartão visual com um título e o valor de um indicador.
    private JPanel criarCartaoResumo(String titulo, JLabel valor) {
        JPanel cartao = new JPanel();
        cartao.setBackground(BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(14, 16, 14, 16)));
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        JLabel nome = new JLabel(titulo);
        nome.setFont(new Font("SansSerif", Font.PLAIN, 12));
        nome.setForeground(TEXTO_SECUNDARIO);
        valor.setFont(new Font("SansSerif", Font.BOLD, 25));
        valor.setForeground(TEXTO);
        valor.setBorder(new EmptyBorder(10, 0, 0, 0));
        cartao.add(nome);
        cartao.add(valor);
        return cartao;
    }

    // Calcula os totais de tarefas, prazos, eventos e projetos em atenção para atualizar o painel.
    private void atualizarResumo() {
        if (resumoPendentes == null) return;
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(7);
        int pendentes = 0, atrasadas = 0, proximas = 0;
        int concluidas = 0, totalTarefas = 0, eventosProximos = 0;
        AnalisadorProgresso analisadorProgresso = new AnalisadorProgresso();
        AnalisadorRisco analisadorRisco = new AnalisadorRisco();
        int projetosEmAtencao = 0;

        for (Projeto projeto : projetos) {
            totalTarefas += analisadorProgresso.totalTarefas(projeto);
            concluidas += analisadorProgresso.tarefasConcluidas(projeto);
            for (Tarefa tarefa : projeto.listarTarefas()) {
                if (!AnalisadorProgresso.tarefaConcluida(tarefa)) {
                    pendentes++;
                    if (analisadorRisco.tarefaAtrasada(tarefa, hoje)) {
                        atrasadas++;
                    } else if (!tarefa.getPrazoEntrega().isAfter(limite)) {
                        proximas++;
                    }
                }
            }

            NivelRisco risco = analisadorRisco.classificar(projeto, hoje).getNivel();
            if (risco == NivelRisco.ALTO || risco == NivelRisco.MEDIO) {
                projetosEmAtencao++;
            }
        }

        for (Tarefa tarefa : gerenciadorTarefas.listarTodas()) {
            if (tarefa.getProjeto() == null) {
                totalTarefas++;
                if (AnalisadorProgresso.tarefaConcluida(tarefa)) {
                    concluidas++;
                } else {
                    pendentes++;
                    if (analisadorRisco.tarefaAtrasada(tarefa, hoje)) atrasadas++;
                    else if (!tarefa.getPrazoEntrega().isAfter(limite)) proximas++;
                }
            }
        }

        for (Evento evento : eventos) {
            if (evento.getData() != null && !evento.getData().isBefore(hoje)
                    && !evento.getData().isAfter(limite)) {
                eventosProximos++;
            }
        }
        int percentual = totalTarefas == 0 ? 0 : concluidas * 100 / totalTarefas;
        resumoPendentes.setText(String.valueOf(pendentes));
        resumoAtrasadas.setText(String.valueOf(atrasadas));
        resumoProximas.setText(String.valueOf(proximas));
        resumoEventos.setText(String.valueOf(eventosProximos));
        resumoRisco.setText(String.valueOf(projetosEmAtencao));
        resumoConclusao.setText(percentual + "%");
    }

    // Monta os campos de pesquisa, os filtros e a lista onde aparecem os resultados.
    private JPanel criarTelaConsultas() {
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setOpaque(false);
        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Consultar informações");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);
        JLabel descricao = new JLabel("Pesquise disciplinas, projetos, tarefas e eventos por nome ou filtro.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(6, 0, 12, 0));
        topo.add(titulo);
        topo.add(descricao);

        JPanel controles = new JPanel(new GridLayout(1, 4, 8, 0));
        controles.setOpaque(false);
        filtroConsulta = new JComboBox<String>(
                new String[] {"Tudo", "Disciplinas", "Projetos", "Tarefas", "Eventos",
                        "Tarefas por status", "Tarefas por prioridade", "Tarefas por prazo"});
        filtroComponenteConsulta = new JComboBox<Object>();
        filtroComponenteConsulta.setToolTipText("Filtrar por disciplina, atividade ou projeto");
        atualizarComponentesConsulta();
        campoConsulta = new JTextField();
        campoConsulta.setToolTipText("Digite um nome, status, prioridade ou prazo");
        JButton pesquisar = new JButton("Pesquisar");
        pesquisar.addActionListener(acao -> realizarConsulta());
        campoConsulta.addActionListener(acao -> realizarConsulta());
        controles.add(filtroConsulta);
        controles.add(filtroComponenteConsulta);
        controles.add(campoConsulta);
        controles.add(pesquisar);
        topo.add(controles);

        JList<String> resultados = new JList<String>(modeloResultadosConsulta);
        resultados.setFont(new Font("SansSerif", Font.PLAIN, 13));
        resultados.setFixedCellHeight(42);
        JScrollPane rolagem = new JScrollPane(resultados);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(229, 233, 240)));
        rolagem.getViewport().setBackground(BRANCO);
        painel.add(topo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        realizarConsulta();
        return painel;
    }

    // Atualiza as opções do filtro com as disciplinas, atividades e projetos cadastrados.
    private void atualizarComponentesConsulta() {
        if (filtroComponenteConsulta == null) return;
        Object selecionado = filtroComponenteConsulta.getSelectedItem();
        filtroComponenteConsulta.removeAllItems();
        filtroComponenteConsulta.addItem("Todos os componentes/projetos");
        for (Componente componente : componentes) {
            filtroComponenteConsulta.addItem(componente);
        }
        for (Projeto projeto : projetos) {
            filtroComponenteConsulta.addItem(projeto);
        }
        if ((selecionado instanceof Componente && componentes.contains(selecionado))
                || (selecionado instanceof Projeto && projetos.contains(selecionado))) {
            filtroComponenteConsulta.setSelectedItem(selecionado);
        } else {
            filtroComponenteConsulta.setSelectedIndex(0);
        }
    }

    // Aplica os filtros escolhidos e o texto digitado para montar a lista de resultados.
    private void realizarConsulta() {
        if (filtroConsulta == null || campoConsulta == null) return;
        atualizarComponentesConsulta();
        modeloResultadosConsulta.clear();
        String termo = campoConsulta.getText().trim();
        String termoMinusculo = termo.toLowerCase();
        String tipo = (String) filtroConsulta.getSelectedItem();
        Object selecionado = filtroComponenteConsulta.getSelectedItem();
        Componente componenteSelecionado = selecionado instanceof Componente
                ? (Componente) selecionado : null;
        Projeto projetoSelecionado = selecionado instanceof Projeto
                ? (Projeto) selecionado : null;

        if ("Tudo".equals(tipo) || "Disciplinas".equals(tipo)) {
            for (Disciplina disciplina : disciplinas) {
                if (projetoSelecionado == null
                        && (componenteSelecionado == null || componenteSelecionado == disciplina)
                        && (termo.isEmpty() || disciplina.getNome().toLowerCase().contains(termoMinusculo)
                        || disciplina.getCodigo().toLowerCase().contains(termoMinusculo))) {
                    modeloResultadosConsulta.addElement("Disciplina: " + disciplina.getNome()
                            + " | Código: " + disciplina.getCodigo());
                }
            }
        }
        if ("Tudo".equals(tipo) || "Projetos".equals(tipo)) {
            for (Projeto projeto : projetos) {
                if ((componenteSelecionado == null || projeto.getComponente() == componenteSelecionado)
                        && (projetoSelecionado == null || projeto == projetoSelecionado)
                        && (termo.isEmpty() || projeto.getTitulo().toLowerCase().contains(termoMinusculo))) {
                    modeloResultadosConsulta.addElement("Projeto: " + projeto.getTitulo()
                            + " | Componente: " + nomeComponente(projeto.getComponente()));
                }
            }
        }

        boolean consultaTarefas = "Tudo".equals(tipo) || "Tarefas".equals(tipo)
                || "Tarefas por status".equals(tipo)
                || "Tarefas por prioridade".equals(tipo) || "Tarefas por prazo".equals(tipo);
        if (consultaTarefas) {
            List<Tarefa> tarefas = gerenciadorTarefas.listarTodas();
            try {
                if ("Tarefas por status".equals(tipo)) {
                    if (termo.isEmpty()) throw new IllegalArgumentException(
                            "Informe Pendente, Em andamento ou Concluída.");
                    tarefas = gerenciadorTarefas.filtrarPorStatus(termo);
                } else if ("Tarefas por prioridade".equals(tipo)) {
                    if (termo.isEmpty()) throw new IllegalArgumentException(
                            "Informe Baixa, Média ou Alta.");
                    tarefas = gerenciadorTarefas.filtrarPorPrioridade(termo);
                } else if ("Tarefas por prazo".equals(tipo)) {
                    if (termo.isEmpty()) throw new IllegalArgumentException(
                            "Informe a data no formato AAAA-MM-DD.");
                    tarefas = gerenciadorTarefas.filtrarPorPrazo(LocalDate.parse(termo));
                }
            } catch (DateTimeParseException erro) {
                modeloResultadosConsulta.addElement("Data inválida. Use o formato AAAA-MM-DD.");
                return;
            } catch (IllegalArgumentException erro) {
                modeloResultadosConsulta.addElement(erro.getMessage());
                return;
            }

            for (Tarefa tarefa : tarefas) {
                boolean componenteCorreto = componenteSelecionado == null
                        || tarefa.getComponente() == componenteSelecionado;
                boolean projetoCorreto = projetoSelecionado == null
                        || tarefa.getProjeto() == projetoSelecionado;
                boolean tituloCorreto = !("Tudo".equals(tipo) || "Tarefas".equals(tipo))
                        || termo.isEmpty() || tarefa.getTitulo().toLowerCase().contains(termoMinusculo);
                if (componenteCorreto && projetoCorreto && tituloCorreto) {
                    String nomeProjeto = tarefa.getProjeto() == null
                            ? "Sem projeto" : tarefa.getProjeto().getTitulo();
                    modeloResultadosConsulta.addElement("Tarefa: " + tarefa.getTitulo()
                            + " | Projeto: " + nomeProjeto
                            + " | Componente: " + nomeComponente(tarefa.getComponente())
                            + " | Status: " + tarefa.getStatus()
                            + " | Prioridade: " + tarefa.getPrioridade()
                            + " | Prazo: " + tarefa.getPrazoEntrega());
                }
            }
        }

        if ("Tudo".equals(tipo) || "Eventos".equals(tipo)) {
            for (Evento evento : eventos) {
                if (projetoSelecionado == null
                        && (componenteSelecionado == null || evento.getComponente() == componenteSelecionado)
                        && (termo.isEmpty() || evento.getTitulo().toLowerCase().contains(termoMinusculo))) {
                    String data = evento.getData() == null ? "Sem data" : evento.getData().toString();
                    modeloResultadosConsulta.addElement("Evento: " + evento.getTitulo()
                            + " | Tipo: " + evento.getTipo()
                            + " | Data: " + data
                            + " | Componente: " + nomeComponente(evento.getComponente()));
                }
            }
        }
        if (modeloResultadosConsulta.isEmpty()) {
            modeloResultadosConsulta.addElement("Nenhum resultado encontrado.");
        }
    }

    // Prepara um cartão visual reutilizado nas áreas da interface.
    private JPanel criarCartao(String titulo, String descricao) {
        JPanel cartao = new JPanel();
        cartao.setBackground(BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(20, 18, 20, 18)));
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        tituloLabel.setForeground(TEXTO);
        tituloLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel descricaoLabel = new JLabel("<html><div style='width:170px'>"
                + descricao + "</div></html>");
        descricaoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descricaoLabel.setForeground(TEXTO_SECUNDARIO);
        descricaoLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        descricaoLabel.setAlignmentX(LEFT_ALIGNMENT);
        cartao.add(tituloLabel);
        cartao.add(descricaoLabel);
        return cartao;
    }

    // Monta a área de disciplinas, com a lista e os comandos de cadastro, edição e exclusão.
    private JPanel criarTelaDisciplinas() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Suas disciplinas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);

        JLabel descricao = new JLabel("Cadastre as matérias da sua grade acadêmica.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(6, 0, 0, 0));
        textos.add(titulo);
        textos.add(descricao);

        JButton adicionar = new JButton("Adicionar disciplina");
        adicionar.setBackground(AZUL_ATIVO);
        adicionar.setForeground(BRANCO);
        adicionar.setFocusPainted(false);
        adicionar.addActionListener(evento -> abrirFormularioDisciplina(null));

        topo.add(textos, BorderLayout.WEST);
        topo.add(adicionar, BorderLayout.EAST);

        listaDisciplinas = new JList<Disciplina>(modeloListaDisciplinas);
        listaDisciplinas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaDisciplinas.setFont(new Font("SansSerif", Font.PLAIN, 14));
        listaDisciplinas.setFixedCellHeight(54);
        listaDisciplinas.setCellRenderer((lista, disciplina, indice, selecionado, foco) -> {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(selecionado ? new Color(225, 234, 250) : BRANCO);
            item.setBorder(new EmptyBorder(8, 14, 8, 14));

            JLabel nome = new JLabel(disciplina.getNome());
            nome.setFont(new Font("SansSerif", Font.BOLD, 14));
            nome.setForeground(TEXTO);

            JLabel detalhes = new JLabel("Código: " + disciplina.getCodigo()
                    + "   |   Professor(a): " + disciplina.getProfessor());
            detalhes.setFont(new Font("SansSerif", Font.PLAIN, 12));
            detalhes.setForeground(TEXTO_SECUNDARIO);

            item.add(nome, BorderLayout.NORTH);
            item.add(detalhes, BorderLayout.SOUTH);
            return item;
        });

        JScrollPane rolagem = new JScrollPane(listaDisciplinas);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(229, 233, 240)));
        rolagem.getViewport().setBackground(BRANCO);

        JButton editar = new JButton("Editar");
        JButton remover = new JButton("Excluir");
        editar.addActionListener(evento -> editarDisciplinaSelecionada());
        remover.addActionListener(evento -> removerDisciplinaSelecionada());

        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(editar);
        botoes.add(remover);
        acoes.add(botoes, BorderLayout.EAST);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(acoes, BorderLayout.SOUTH);
        atualizarListaDisciplinas();
        return painel;
    }

    // Abre o formulário para cadastrar uma disciplina ou preencher os dados de uma já existente.
    private void abrirFormularioDisciplina(Disciplina disciplina) {
        JTextField campoNome = new JTextField(disciplina == null ? "" : disciplina.getNome(), 22);
        JTextField campoProfessor = new JTextField(disciplina == null ? "" : disciplina.getProfessor(), 22);
        JTextField campoCodigo = new JTextField(disciplina == null ? "" : disciplina.getCodigo(), 22);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Professor(a):"));
        formulario.add(campoProfessor);
        formulario.add(new JLabel("Código:"));
        formulario.add(campoCodigo);

        String titulo = disciplina == null ? "Nova disciplina" : "Editar disciplina";
        int resposta = JOptionPane.showConfirmDialog(this, formulario, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resposta == JOptionPane.OK_OPTION) {
            String nome = campoNome.getText().trim();
            String professor = campoProfessor.getText().trim();
            String codigo = campoCodigo.getText().trim();

            if (nome.isEmpty() || codigo.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha o nome e o código da disciplina.",
                        "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (disciplina == null) {
                    Disciplina nova = new Disciplina(nome, professor, codigo);
                    gerenciadorDisciplinas.cadastrar(nova);
                    componentes.add(nova);
                } else {
                    gerenciadorDisciplinas.editar(disciplina, nome, professor, codigo);
                }
                atualizarListaDisciplinas();
                salvarDados();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Verifica a seleção e abre o formulário da disciplina escolhida para edição.
    private void editarDisciplinaSelecionada() {
        Disciplina selecionada = listaDisciplinas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma disciplina para editar.");
            return;
        }
        abrirFormularioDisciplina(selecionada);
    }

    // Confirma a exclusão da disciplina selecionada e atualiza os dados salvos.
    private void removerDisciplinaSelecionada() {
        Disciplina selecionada = listaDisciplinas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma disciplina para excluir.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir a disciplina " + selecionada.getNome() + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
            try {
                gerenciadorDisciplinas.remover(selecionada);
                componentes.remove(selecionada);
                atualizarListaDisciplinas();
                salvarDados();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível excluir", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Refaz a lista exibida na tela usando as disciplinas que estão cadastradas.
    private void atualizarListaDisciplinas() {
        if (modeloListaDisciplinas == null) {
            return;
        }
        modeloListaDisciplinas.clear();
        for (Disciplina disciplina : disciplinas) {
            modeloListaDisciplinas.addElement(disciplina);
        }
    }


    // Retorna o nome de um componente para exibir nas listas e nos detalhes.
    private String nomeComponente(Componente componente) {
        return componente == null ? "Sem componente" : componente.getNome();
    }

    // Monta a relação de disciplinas e atividades que podem ser associadas a outros cadastros.
    private List<Componente> componentesDisponiveis() {
        return new ArrayList<Componente>(componentes);
    }

    // Monta a área de atividades extracurriculares e suas tarefas.
    private JPanel criarTelaExtracurriculares() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setOpaque(false);
        JLabel titulo = new JLabel("Atividades extracurriculares");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);
        JButton adicionar = new JButton("Adicionar atividade");
        adicionar.addActionListener(acao -> abrirFormularioExtracurricular(null));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.WEST);
        topo.add(adicionar, BorderLayout.EAST);

        listaExtracurriculares = new JList<Extracurricular>(modeloListaExtracurriculares);
        listaExtracurriculares.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaExtracurriculares.setFixedCellHeight(48);
        JScrollPane rolagemExtras = new JScrollPane(listaExtracurriculares);
        listaExtracurriculares.addListSelectionListener(acao -> atualizarListaTarefasExtras());
        listaTarefasExtras = new JList<Tarefa>(modeloListaTarefasExtras);
        listaTarefasExtras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagemTarefas = new JScrollPane(listaTarefasExtras);
        JPanel listas = new JPanel(new GridLayout(2, 1, 0, 10));
        listas.setOpaque(false);
        JPanel blocoExtras = new JPanel(new BorderLayout(0, 5));
        blocoExtras.setOpaque(false);
        blocoExtras.add(new JLabel("Componentes extracurriculares"), BorderLayout.NORTH);
        blocoExtras.add(rolagemExtras, BorderLayout.CENTER);
        JPanel blocoTarefas = new JPanel(new BorderLayout(0, 5));
        blocoTarefas.setOpaque(false);
        blocoTarefas.add(new JLabel("Tarefas independentes do componente selecionado"), BorderLayout.NORTH);
        blocoTarefas.add(rolagemTarefas, BorderLayout.CENTER);
        listas.add(blocoExtras);
        listas.add(blocoTarefas);

        JButton editar = new JButton("Editar atividade");
        JButton excluir = new JButton("Excluir atividade");
        JButton adicionarTarefa = new JButton("Adicionar tarefa");
        JButton editarTarefa = new JButton("Editar tarefa");
        JButton excluirTarefa = new JButton("Excluir tarefa");
        editar.addActionListener(acao -> {
            Extracurricular selecionada = listaExtracurriculares.getSelectedValue();
            if (selecionada == null) JOptionPane.showMessageDialog(this, "Selecione uma atividade para editar.");
            else abrirFormularioExtracurricular(selecionada);
        });
        excluir.addActionListener(acao -> {
            Extracurricular selecionada = listaExtracurriculares.getSelectedValue();
            if (selecionada == null) {
                JOptionPane.showMessageDialog(this, "Selecione uma atividade para excluir.");
                return;
            }
            try {
                gerenciadorExtracurriculares.remover(selecionada);
                componentes.remove(selecionada);
                atualizarListaExtracurriculares();
                salvarDados();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível excluir", JOptionPane.WARNING_MESSAGE);
            }
        });
        adicionarTarefa.addActionListener(acao -> abrirFormularioTarefaExtra(null));
        editarTarefa.addActionListener(acao -> {
            Tarefa selecionada = listaTarefasExtras.getSelectedValue();
            if (selecionada == null) JOptionPane.showMessageDialog(this, "Selecione uma tarefa para editar.");
            else abrirFormularioTarefaExtra(selecionada);
        });
        excluirTarefa.addActionListener(acao -> {
            Tarefa selecionada = listaTarefasExtras.getSelectedValue();
            if (selecionada == null) {
                JOptionPane.showMessageDialog(this, "Selecione uma tarefa para excluir.");
                return;
            }
            try {
                gerenciadorTarefas.remover(selecionada);
                atualizarListaTarefasExtras();
                salvarDados();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível excluir", JOptionPane.WARNING_MESSAGE);
            }
        });
        JPanel acoesExtras = new JPanel(new GridLayout(1, 2, 10, 0));
        acoesExtras.setOpaque(false);
        acoesExtras.add(editar);
        acoesExtras.add(excluir);
        JPanel acoesTarefas = new JPanel(new GridLayout(1, 3, 10, 0));
        acoesTarefas.setOpaque(false);
        acoesTarefas.add(adicionarTarefa);
        acoesTarefas.add(editarTarefa);
        acoesTarefas.add(excluirTarefa);
        JPanel acoes = new JPanel(new GridLayout(2, 1, 0, 6));
        acoes.setOpaque(false);
        acoes.add(acoesExtras);
        acoes.add(acoesTarefas);
        painel.add(topo, BorderLayout.NORTH);
        painel.add(listas, BorderLayout.CENTER);
        painel.add(acoes, BorderLayout.SOUTH);
        atualizarListaExtracurriculares();
        return painel;
    }

    // Abre o formulário para cadastrar ou editar uma atividade extracurricular.
    private void abrirFormularioExtracurricular(Extracurricular atividade) {
        JTextField nome = new JTextField(atividade == null ? "" : atividade.getNome(), 22);
        JTextField descricao = new JTextField(atividade == null ? "" : atividade.getDescricao(), 22);
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Nome:"));
        formulario.add(nome);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(descricao);
        int resposta = JOptionPane.showConfirmDialog(this, formulario,
                atividade == null ? "Nova atividade extracurricular" : "Editar atividade extracurricular",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) return;
        try {
            if (atividade == null) {
                Extracurricular nova = new Extracurricular(nome.getText().trim(), descricao.getText().trim());
                gerenciadorExtracurriculares.cadastrar(nova);
                componentes.add(nova);
            } else {
                gerenciadorExtracurriculares.editar(atividade, nome.getText().trim(), descricao.getText().trim());
            }
            atualizarListaExtracurriculares();
            salvarDados();
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Atualiza a lista de atividades extracurriculares mostrada na tela.
    private void atualizarListaExtracurriculares() {
        modeloListaExtracurriculares.clear();
        for (Extracurricular atividade : extracurriculares) modeloListaExtracurriculares.addElement(atividade);
    }

    // Mostra as tarefas relacionadas à atividade extracurricular selecionada.
    private void atualizarListaTarefasExtras() {
        modeloListaTarefasExtras.clear();
        Extracurricular selecionada = listaExtracurriculares.getSelectedValue();
        if (selecionada == null) return;
        for (Tarefa tarefa : gerenciadorTarefas.filtrarPorComponente(selecionada)) {
            modeloListaTarefasExtras.addElement(tarefa);
        }
    }

    // Abre o formulário usado para cadastrar ou editar uma tarefa de atividade extra.
    private void abrirFormularioTarefaExtra(Tarefa tarefa) {
        Extracurricular componente = listaExtracurriculares.getSelectedValue();
        if (componente == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma atividade extracurricular primeiro.");
            return;
        }
        JTextField titulo = new JTextField(tarefa == null ? "" : tarefa.getTitulo(), 20);
        JTextField descricao = new JTextField(tarefa == null ? "" : tarefa.getDescricao(), 20);
        JTextField prazo = new JTextField(tarefa == null ? "" : tarefa.getPrazoEntrega().toString(), 20);
        JComboBox<String> prioridade = new JComboBox<String>(new String[] {"Baixa", "Média", "Alta"});
        JComboBox<String> status = new JComboBox<String>(new String[] {"Pendente", "Em andamento", "Concluída"});
        if (tarefa != null) {
            prioridade.setSelectedItem(tarefa.getPrioridade());
            status.setSelectedItem(tarefa.getStatus());
        }
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Título:"));
        formulario.add(titulo);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(descricao);
        formulario.add(new JLabel("Prazo (AAAA-MM-DD):"));
        formulario.add(prazo);
        formulario.add(new JLabel("Prioridade:"));
        formulario.add(prioridade);
        formulario.add(new JLabel("Status:"));
        formulario.add(status);
        int resposta = JOptionPane.showConfirmDialog(this, formulario,
                tarefa == null ? "Nova tarefa extracurricular" : "Editar tarefa extracurricular",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) return;
        try {
            LocalDate data = LocalDate.parse(prazo.getText().trim());
            if (tarefa == null) {
                Tarefa nova = new Tarefa(titulo.getText().trim(), descricao.getText().trim(),
                        data, (String) prioridade.getSelectedItem(), (String) status.getSelectedItem(),
                        componente, null);
                gerenciadorTarefas.cadastrar(nova);
            } else {
                gerenciadorTarefas.editar(tarefa, titulo.getText().trim(), descricao.getText().trim(),
                        data, (String) prioridade.getSelectedItem(), (String) status.getSelectedItem());
            }
            atualizarListaTarefasExtras();
            salvarDados();
        } catch (DateTimeParseException erro) {
            JOptionPane.showMessageDialog(this, "Digite a data no formato AAAA-MM-DD.",
                    "Data inválida", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Monta a área que reúne projetos e as tarefas de cada projeto.
    private JPanel criarTelaProjetosTarefas() {
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Projetos e tarefas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);
        JLabel descricao = new JLabel("Organize os projetos, suas tarefas e os prazos.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(6, 0, 0, 0));
        textos.add(titulo);
        textos.add(descricao);

        JButton adicionarProjeto = new JButton("Adicionar projeto");
        adicionarProjeto.setBackground(AZUL_ATIVO);
        adicionarProjeto.setForeground(BRANCO);
        adicionarProjeto.setFocusPainted(false);
        adicionarProjeto.addActionListener(evento -> abrirFormularioProjeto(null));
        topo.add(textos, BorderLayout.WEST);
        topo.add(adicionarProjeto, BorderLayout.EAST);

        listaProjetos = new JList<Projeto>(modeloListaProjetos);
        listaProjetos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaProjetos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listaProjetos.setCellRenderer((lista, projeto, indice, selecionado, foco) -> {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(selecionado ? new Color(225, 234, 250) : BRANCO);
            item.setBorder(new EmptyBorder(8, 12, 8, 12));
            JLabel nome = new JLabel(projeto.getTitulo());
            nome.setFont(new Font("SansSerif", Font.BOLD, 13));
            nome.setForeground(TEXTO);
            int totalTarefas = projeto.listarTarefas().size();
            int concluidas = new AnalisadorProgresso().tarefasConcluidas(projeto);
            int percentual = (int) new AnalisadorProgresso().percentualConclusao(projeto);
            JLabel detalhes = new JLabel("Prazo: " + projeto.getPrazoFinal()
                    + " | Progresso: " + percentual + "% (" + concluidas + "/" + totalTarefas + ")"
                    + " | " + nomeComponente(projeto.getComponente()));
            detalhes.setFont(new Font("SansSerif", Font.PLAIN, 11));
            detalhes.setForeground(TEXTO_SECUNDARIO);
            item.add(nome, BorderLayout.NORTH);
            item.add(detalhes, BorderLayout.SOUTH);
            return item;
        });
        listaProjetos.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarListaTarefas();
            }
        });

        listaTarefas = new JList<Tarefa>(modeloListaTarefas);
        listaTarefas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTarefas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listaTarefas.setCellRenderer((lista, tarefa, indice, selecionado, foco) -> {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(selecionado ? new Color(225, 234, 250) : BRANCO);
            item.setBorder(new EmptyBorder(7, 12, 7, 12));
            JLabel nome = new JLabel(tarefa.getTitulo());
            nome.setFont(new Font("SansSerif", Font.BOLD, 12));
            nome.setForeground(TEXTO);
            JLabel detalhes = new JLabel("Prazo: " + tarefa.getPrazoEntrega()
                    + " | Prioridade: " + tarefa.getPrioridade()
                    + " | Status: " + tarefa.getStatus());
            detalhes.setFont(new Font("SansSerif", Font.PLAIN, 11));
            detalhes.setForeground(TEXTO_SECUNDARIO);
            item.add(nome, BorderLayout.NORTH);
            item.add(detalhes, BorderLayout.SOUTH);
            return item;
        });

        JPanel painelProjetos = new JPanel(new BorderLayout(0, 8));
        painelProjetos.setBackground(BRANCO);
        painelProjetos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(12, 12, 12, 12)));
        JLabel rotuloProjetos = new JLabel("Projetos");
        rotuloProjetos.setFont(new Font("SansSerif", Font.BOLD, 15));
        painelProjetos.add(rotuloProjetos, BorderLayout.NORTH);
        painelProjetos.add(new JScrollPane(listaProjetos), BorderLayout.CENTER);

        JButton editarProjeto = new JButton("Editar");
        JButton excluirProjeto = new JButton("Excluir");
        editarProjeto.addActionListener(evento -> editarProjetoSelecionado());
        excluirProjeto.addActionListener(evento -> removerProjetoSelecionado());
        JPanel botoesProjeto = new JPanel(new GridLayout(1, 2, 8, 0));
        botoesProjeto.setOpaque(false);
        botoesProjeto.add(editarProjeto);
        botoesProjeto.add(excluirProjeto);
        painelProjetos.add(botoesProjeto, BorderLayout.SOUTH);

        JPanel painelTarefas = new JPanel(new BorderLayout(0, 8));
        painelTarefas.setBackground(BRANCO);
        painelTarefas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(12, 12, 12, 12)));
        JPanel cabecalhoTarefas = new JPanel(new BorderLayout());
        cabecalhoTarefas.setOpaque(false);
        JLabel rotuloTarefas = new JLabel("Tarefas do projeto selecionado");
        rotuloTarefas.setFont(new Font("SansSerif", Font.BOLD, 15));
        JButton adicionarTarefa = new JButton("Adicionar tarefa");
        adicionarTarefa.addActionListener(evento -> abrirFormularioTarefa(null));
        cabecalhoTarefas.add(rotuloTarefas, BorderLayout.WEST);
        cabecalhoTarefas.add(adicionarTarefa, BorderLayout.EAST);
        painelTarefas.add(cabecalhoTarefas, BorderLayout.NORTH);
        painelTarefas.add(new JScrollPane(listaTarefas), BorderLayout.CENTER);

        JButton editarTarefa = new JButton("Editar");
        JButton excluirTarefa = new JButton("Excluir");
        editarTarefa.addActionListener(evento -> editarTarefaSelecionada());
        excluirTarefa.addActionListener(evento -> removerTarefaSelecionada());
        JPanel botoesTarefa = new JPanel(new GridLayout(1, 2, 8, 0));
        botoesTarefa.setOpaque(false);
        botoesTarefa.add(editarTarefa);
        botoesTarefa.add(excluirTarefa);
        painelTarefas.add(botoesTarefa, BorderLayout.SOUTH);

        JPanel colunas = new JPanel(new GridLayout(1, 2, 14, 0));
        colunas.setOpaque(false);
        colunas.add(painelProjetos);
        colunas.add(painelTarefas);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(colunas, BorderLayout.CENTER);
        atualizarListaProjetos();
        return painel;
    }

    // Abre o formulário para cadastrar um projeto ou alterar os dados de um projeto existente.
    private void abrirFormularioProjeto(Projeto projeto) {
        JTextField campoTitulo = new JTextField(projeto == null ? "" : projeto.getTitulo(), 20);
        JTextField campoDescricao = new JTextField(projeto == null ? "" : projeto.getDescricao(), 20);
        JTextField campoPrazo = new JTextField(
                projeto == null ? "" : projeto.getPrazoFinal().toString(), 20);
        JComboBox<Componente> campoComponente = new JComboBox<Componente>(
                componentesDisponiveis().toArray(new Componente[componentesDisponiveis().size()]));
        if (projeto != null) {
            campoComponente.setSelectedItem(projeto.getComponente());
            campoComponente.setEnabled(false);
        }

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Prazo final (AAAA-MM-DD):"));
        formulario.add(campoPrazo);
        formulario.add(new JLabel("Disciplina ou atividade:"));
        formulario.add(campoComponente);

        int resposta = JOptionPane.showConfirmDialog(this, formulario,
                projeto == null ? "Novo projeto" : "Editar projeto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resposta == JOptionPane.OK_OPTION) {
            String titulo = campoTitulo.getText().trim();
            String descricao = campoDescricao.getText().trim();
            String prazo = campoPrazo.getText().trim();
            Componente componente = (Componente) campoComponente.getSelectedItem();

            if (titulo.isEmpty() || descricao.isEmpty() || prazo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha o título, a descrição e o prazo do projeto.",
                        "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                LocalDate dataFinal = LocalDate.parse(prazo);
                if (projeto == null) {
                    Projeto novoProjeto = new Projeto(titulo, descricao, dataFinal,
                            LocalDate.now(), componente);
                    gerenciadorProjetos.cadastrar(novoProjeto);
                } else {
                    gerenciadorProjetos.editar(projeto, titulo, descricao, dataFinal);
                }
                atualizarListaProjetos();
                salvarDados();
            } catch (DateTimeParseException erro) {
                JOptionPane.showMessageDialog(this,
                        "Digite a data no formato AAAA-MM-DD. Exemplo: 2026-12-20.",
                        "Data inválida", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Confere se um projeto foi selecionado e encaminha seus dados para edição.
    private void editarProjetoSelecionado() {
        Projeto selecionado = listaProjetos.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto para editar.");
            return;
        }
        abrirFormularioProjeto(selecionado);
    }

    // Pede confirmação antes de remover o projeto selecionado.
    private void removerProjetoSelecionado() {
        Projeto selecionado = listaProjetos.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto para excluir.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o projeto selecionado?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            try {
                gerenciadorProjetos.remover(selecionado);
                atualizarListaProjetos();
                salvarDados();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível excluir", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Abre o formulário para cadastrar ou editar uma tarefa do projeto selecionado.
    private void abrirFormularioTarefa(Tarefa tarefa) {
        Projeto projetoSelecionado = listaProjetos.getSelectedValue();
        if (projetoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto antes de adicionar uma tarefa.");
            return;
        }

        JTextField campoTitulo = new JTextField(tarefa == null ? "" : tarefa.getTitulo(), 20);
        JTextField campoDescricao = new JTextField(tarefa == null ? "" : tarefa.getDescricao(), 20);
        JTextField campoPrazo = new JTextField(
                tarefa == null ? "" : tarefa.getPrazoEntrega().toString(), 20);
        String[] prioridades = {"Baixa", "Média", "Alta"};
        String[] status = {"Pendente", "Em andamento", "Concluída"};
        JComboBox<String> campoPrioridade = new JComboBox<String>(prioridades);
        JComboBox<String> campoStatus = new JComboBox<String>(status);
        if (tarefa != null) {
            campoPrioridade.setSelectedItem(tarefa.getPrioridade());
            campoStatus.setSelectedItem(tarefa.getStatus());
        }

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Prazo (AAAA-MM-DD):"));
        formulario.add(campoPrazo);
        formulario.add(new JLabel("Prioridade:"));
        formulario.add(campoPrioridade);
        formulario.add(new JLabel("Status:"));
        formulario.add(campoStatus);

        int resposta = JOptionPane.showConfirmDialog(this, formulario,
                tarefa == null ? "Nova tarefa" : "Editar tarefa",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resposta == JOptionPane.OK_OPTION) {
            String titulo = campoTitulo.getText().trim();
            String descricao = campoDescricao.getText().trim();
            String prazo = campoPrazo.getText().trim();

            if (titulo.isEmpty() || prazo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha o título e o prazo da tarefa.",
                        "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                LocalDate dataPrazo = LocalDate.parse(prazo);
                if (tarefa == null) {
                    Tarefa novaTarefa = new Tarefa(titulo, descricao, dataPrazo,
                            (String) campoPrioridade.getSelectedItem(),
                            (String) campoStatus.getSelectedItem(),
                            projetoSelecionado.getDisciplina(), projetoSelecionado);
                    gerenciadorTarefas.cadastrar(projetoSelecionado, novaTarefa);
                } else {
                    gerenciadorTarefas.editar(projetoSelecionado, tarefa, titulo, descricao,
                            dataPrazo, (String) campoPrioridade.getSelectedItem(),
                            (String) campoStatus.getSelectedItem());
                }
                atualizarListaTarefas();
                if (listaProjetos != null) listaProjetos.repaint();
                salvarDados();
            } catch (DateTimeParseException erro) {
                JOptionPane.showMessageDialog(this,
                        "Digite a data no formato AAAA-MM-DD. Exemplo: 2026-12-20.",
                        "Data inválida", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Verifica a tarefa escolhida e abre o formulário de edição.
    private void editarTarefaSelecionada() {
        Tarefa selecionada = listaTarefas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para editar.");
            return;
        }
        abrirFormularioTarefa(selecionada);
    }

    // Confirma a exclusão da tarefa e atualiza a lista e o arquivo de dados.
    private void removerTarefaSelecionada() {
        Projeto projeto = listaProjetos.getSelectedValue();
        Tarefa tarefa = listaTarefas.getSelectedValue();
        if (projeto == null || tarefa == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para excluir.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir a tarefa " + tarefa.getTitulo() + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            gerenciadorTarefas.remover(projeto, tarefa);
            atualizarListaTarefas();
            listaProjetos.repaint();
            salvarDados();
        }
    }

    // Recarrega os projetos na lista e atualiza as tarefas do projeto selecionado.
    private void atualizarListaProjetos() {
        modeloListaProjetos.clear();
        for (Projeto projeto : projetos) {
            modeloListaProjetos.addElement(projeto);
        }
        atualizarListaTarefas();
    }

    // Mostra as tarefas que pertencem ao projeto atualmente selecionado.
    private void atualizarListaTarefas() {
        modeloListaTarefas.clear();
        if (listaProjetos == null) {
            return;
        }
        Projeto projeto = listaProjetos.getSelectedValue();
        if (projeto != null) {
            for (Tarefa tarefa : projeto.listarTarefas()) {
                modeloListaTarefas.addElement(tarefa);
            }
        }
    }


    // Monta a área de eventos acadêmicos, com lista e botões de ação.
    private JPanel criarTelaEventos() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Eventos acadêmicos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);
        JLabel descricao = new JLabel("Registre provas e outros compromissos da faculdade.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(6, 0, 0, 0));
        textos.add(titulo);
        textos.add(descricao);

        JButton adicionar = new JButton("Adicionar evento");
        adicionar.setBackground(AZUL_ATIVO);
        adicionar.setForeground(BRANCO);
        adicionar.setFocusPainted(false);
        adicionar.addActionListener(acao -> abrirFormularioEvento(null));
        topo.add(textos, BorderLayout.WEST);
        topo.add(adicionar, BorderLayout.EAST);

        listaEventos = new JList<Evento>(modeloListaEventos);
        listaEventos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaEventos.setFont(new Font("SansSerif", Font.PLAIN, 14));
        listaEventos.setFixedCellHeight(62);
        listaEventos.setCellRenderer((lista, evento, indice, selecionado, foco) -> {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(selecionado ? new Color(225, 234, 250) : BRANCO);
            item.setBorder(new EmptyBorder(8, 14, 8, 14));
            JLabel nome = new JLabel(evento.getTitulo());
            nome.setFont(new Font("SansSerif", Font.BOLD, 14));
            nome.setForeground(TEXTO);
            String horario = evento.getHora() == null ? "Sem horário" : evento.getHora().toString();
            String disciplina = nomeComponente(evento.getComponente());
            String data = evento.getData() == null ? "Sem data" : evento.getData().toString();
            JLabel detalhes = new JLabel(evento.getTipo() + " | Data: " + data
                    + " | Horário: " + horario + " | " + disciplina);
            detalhes.setFont(new Font("SansSerif", Font.PLAIN, 12));
            detalhes.setForeground(TEXTO_SECUNDARIO);
            item.add(nome, BorderLayout.NORTH);
            item.add(detalhes, BorderLayout.SOUTH);
            return item;
        });

        JScrollPane rolagem = new JScrollPane(listaEventos);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(229, 233, 240)));
        rolagem.getViewport().setBackground(BRANCO);
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        editar.addActionListener(acao -> editarEventoSelecionado());
        excluir.addActionListener(acao -> removerEventoSelecionado());
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(editar);
        botoes.add(excluir);
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.add(botoes, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(acoes, BorderLayout.SOUTH);
        atualizarListaEventos();
        return painel;
    }

    // Abre o formulário de evento e valida os dados antes de cadastrar ou editar.
    private void abrirFormularioEvento(Evento evento) {
        JTextField campoTitulo = new JTextField(evento == null ? "" : evento.getTitulo(), 20);
        JTextField campoDescricao = new JTextField(evento == null ? "" : evento.getDescricao(), 20);
        JTextField campoData = new JTextField(
                evento == null || evento.getData() == null ? "" : evento.getData().toString(), 20);
        JTextField campoHora = new JTextField(
                evento == null || evento.getHora() == null ? "" : evento.getHora().toString(), 20);
        JComboBox<TipoEvento> campoTipo = new JComboBox<TipoEvento>(TipoEvento.values());
        JTextField campoConteudo = new JTextField(
                evento instanceof Prova ? ((Prova) evento).getConteudo() : "", 20);
        JComboBox<Componente> campoComponente = new JComboBox<Componente>(
                componentesDisponiveis().toArray(new Componente[componentesDisponiveis().size()]));
        if (evento != null) {
            campoComponente.setSelectedItem(evento.getComponente());
            campoComponente.setEnabled(false);
            campoTipo.setSelectedItem(evento.getTipo());
            campoTipo.setEnabled(false);
            campoConteudo.setEnabled(evento instanceof Prova);
        } else {
            campoTipo.setSelectedItem(TipoEvento.OUTROS);
            campoConteudo.setEnabled(false);
            campoTipo.addActionListener(acao ->
                    campoConteudo.setEnabled(campoTipo.getSelectedItem() == TipoEvento.PROVA));
        }

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 10));
        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Tipo:"));
        formulario.add(campoTipo);
        formulario.add(new JLabel("Conteúdo da prova:"));
        formulario.add(campoConteudo);
        formulario.add(new JLabel("Data (AAAA-MM-DD):"));
        formulario.add(campoData);
        formulario.add(new JLabel("Horário (HH:MM, opcional):"));
        formulario.add(campoHora);
        formulario.add(new JLabel("Disciplina ou atividade:"));
        formulario.add(campoComponente);

        int resposta = JOptionPane.showConfirmDialog(this, formulario,
                evento == null ? "Novo evento" : "Editar evento",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta == JOptionPane.OK_OPTION) {
            String titulo = campoTitulo.getText().trim();
            String descricao = campoDescricao.getText().trim();
            String data = campoData.getText().trim();
            String hora = campoHora.getText().trim();
            if (titulo.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha o título do evento.",
                        "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                if (data.isEmpty()) throw new IllegalArgumentException("Informe a data do evento.");
                LocalDate dataEvento = LocalDate.parse(data);
                LocalTime horaEvento = hora.isEmpty() ? null : LocalTime.parse(hora);
                TipoEvento tipo = (TipoEvento) campoTipo.getSelectedItem();
                String conteudo = campoConteudo.getText().trim();
                if (tipo == TipoEvento.PROVA && conteudo.isEmpty()) {
                    throw new IllegalArgumentException("Informe o conteúdo da prova.");
                }
                if (evento == null) {
                    Componente componente = (Componente) campoComponente.getSelectedItem();
                    Evento novoEvento;
                    if (tipo == TipoEvento.PROVA) {
                        novoEvento = new Prova(titulo, descricao, dataEvento, horaEvento,
                                componente, conteudo);
                    } else {
                        novoEvento = new Evento(titulo, descricao, dataEvento, horaEvento,
                                componente, tipo);
                    }
                    gerenciadorEventos.cadastrar(novoEvento);
                } else {
                    gerenciadorEventos.editar(evento, titulo, descricao, dataEvento, horaEvento);
                    if (evento instanceof Prova) {
                        ((Prova) evento).setConteudo(conteudo);
                    }
                }
                atualizarListaEventos();
                salvarDados();
            } catch (DateTimeParseException erro) {
                JOptionPane.showMessageDialog(this,
                        "Confira a data (AAAA-MM-DD) e o horário (HH:MM).",
                        "Data ou horário inválido", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(),
                        "Não foi possível salvar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Verifica se há um evento selecionado e abre seus dados para edição.
    private void editarEventoSelecionado() {
        Evento selecionado = listaEventos.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um evento para editar.");
            return;
        }
        abrirFormularioEvento(selecionado);
    }

    // Solicita confirmação e remove o evento escolhido.
    private void removerEventoSelecionado() {
        Evento selecionado = listaEventos.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um evento para excluir.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o evento " + selecionado.getTitulo() + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            gerenciadorEventos.remover(selecionado);
            atualizarListaEventos();
            salvarDados();
        }
    }

    // Atualiza a lista de eventos exibida na interface.
    private void atualizarListaEventos() {
        modeloListaEventos.clear();
        for (Evento evento : eventos) {
            modeloListaEventos.addElement(evento);
        }
    }

    // Cria um painel simples com título e descrição para uma área do sistema.
    private JPanel criarTelaDeModulo(String titulo, String descricao) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);

        JPanel cartao = new JPanel();
        cartao.setBackground(BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(28, 28, 28, 28)));
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        tituloLabel.setForeground(TEXTO);
        tituloLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel descricaoLabel = new JLabel("<html><div style='width:500px'>"
                + descricao + "</div></html>");
        descricaoLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descricaoLabel.setForeground(TEXTO_SECUNDARIO);
        descricaoLabel.setBorder(new EmptyBorder(12, 0, 0, 0));
        descricaoLabel.setAlignmentX(LEFT_ALIGNMENT);

        cartao.add(tituloLabel);
        cartao.add(descricaoLabel);
        painel.add(cartao, BorderLayout.NORTH);
        return painel;
    }

    // Troca a tela visível e atualiza os dados de páginas que precisam ser renovadas.
    private void mostrarPagina(String chave) {
        gerenciadorDeTelas.show(areaDeConteudo, chave);
        atualizarNavegacao(chave);
        if ("inicio".equals(chave)) atualizarResumo();
        if ("consultas".equals(chave)) realizarConsulta();
    }

    // Atualiza o título do cabeçalho e destaca no menu a página que está aberta.
    private void atualizarNavegacao(String chave) {
        paginaAtual = chave;
        String titulo;
        if ("inicio".equals(chave)) {
            titulo = "Visão geral";
        } else if ("disciplinas".equals(chave)) {
            titulo = "Disciplinas";
        } else if ("extras".equals(chave)) {
            titulo = "Atividades extras";
        } else if ("projetos".equals(chave)) {
            titulo = "Projetos e tarefas";
        } else if ("eventos".equals(chave)) {
            titulo = "Eventos";
        } else if ("consultas".equals(chave)) {
            titulo = "Consultas";
        } else {
            titulo = "SprintWise";
        }
        tituloDaPagina.setText(titulo);

        for (Map.Entry<String, JButton> entrada : botoesDeNavegacao.entrySet()) {
            boolean selecionado = entrada.getKey().equals(paginaAtual);
            JButton botao = entrada.getValue();
            botao.setBackground(selecionado ? AZUL_ATIVO : AZUL_ESCURO);
            botao.setForeground(BRANCO);
            botao.setFont(new Font("SansSerif",
                    selecionado ? Font.BOLD : Font.PLAIN, 14));
        }
    }

    // Inicia a interface Swing na fila de eventos da biblioteca, aplicando o visual do sistema quando disponível.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // Mantém o visual padrão do Swing se o tema do sistema não estiver disponível.
            }
            new TelaPrincipal().setVisible(true);
        });
    }
}
