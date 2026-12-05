package menus;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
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

/**
 * Janela principal do SprintWise e ponto de entrada da interface Swing.
 */
public class TelaPrincipal extends JFrame {
    private static final Color AZUL_ESCURO = new Color(23, 37, 84);
    private static final Color AZUL_ATIVO = new Color(43, 78, 160);
    private static final Color FUNDO = new Color(245, 247, 251);
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SECUNDARIO = new Color(107, 114, 128);
    private static final Color BRANCO = Color.WHITE;

    private final CardLayout gerenciadorDeTelas = new CardLayout();
    private final JPanel areaDeConteudo = new JPanel(gerenciadorDeTelas);
    private final JLabel tituloDaPagina = new JLabel("Visão geral");
    private final Map<String, JButton> botoesDeNavegacao = new LinkedHashMap<String, JButton>();
    private final List<Disciplina> disciplinas = new ArrayList<Disciplina>();
    private final DefaultListModel<Disciplina> modeloListaDisciplinas = new DefaultListModel<Disciplina>();
    private JList<Disciplina> listaDisciplinas;
    private String paginaAtual = "inicio";

    public TelaPrincipal() {
        super("SprintWise | Organizador Acadêmico");
        configurarJanela();
        montarNavegacao();
        montarAreaPrincipal();
        registrarTelas();
        atualizarNavegacao("inicio");
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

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
        adicionarBotaoDeNavegacao(menuLateral, "projetos", "Projetos e tarefas");
        adicionarBotaoDeNavegacao(menuLateral, "eventos", "Eventos");
        add(menuLateral, BorderLayout.WEST);
    }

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

    private void registrarTelas() {
        areaDeConteudo.add(criarTelaInicial(), "inicio");
        areaDeConteudo.add(criarTelaDisciplinas(), "disciplinas");
        areaDeConteudo.add(criarTelaDeModulo("Projetos e tarefas",
                "A área de organização dos projetos e tarefas será implementada na próxima etapa."), "projetos");
        areaDeConteudo.add(criarTelaDeModulo("Eventos",
                "A área de cadastro e consulta dos eventos acadêmicos será implementada depois."), "eventos");
    }

    private JPanel criarTelaInicial() {
        JPanel painel = new JPanel(new BorderLayout(0, 22));
        painel.setOpaque(false);

        JPanel introducao = new JPanel();
        introducao.setOpaque(false);
        introducao.setLayout(new BoxLayout(introducao, BoxLayout.Y_AXIS));

        JLabel saudacao = new JLabel("Bem-vinda ao SprintWise!");
        saudacao.setFont(new Font("SansSerif", Font.BOLD, 25));
        saudacao.setForeground(TEXTO);
        saudacao.setAlignmentX(LEFT_ALIGNMENT);

        JLabel descricao = new JLabel(
                "Organize suas disciplinas, acompanhe seus projetos e não perca os prazos.");
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setBorder(new EmptyBorder(8, 0, 0, 0));
        descricao.setAlignmentX(LEFT_ALIGNMENT);
        introducao.add(saudacao);
        introducao.add(descricao);

        JPanel atalhos = new JPanel(new GridLayout(1, 3, 16, 0));
        atalhos.setOpaque(false);
        atalhos.add(criarCartao("Disciplinas", "Cadastre e consulte suas matérias."));
        atalhos.add(criarCartao("Projetos e tarefas", "Acompanhe atividades e prazos."));
        atalhos.add(criarCartao("Eventos", "Consulte provas e compromissos."));

        JPanel aviso = new JPanel(new BorderLayout());
        aviso.setBackground(BRANCO);
        aviso.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 240)),
                new EmptyBorder(20, 22, 20, 22)));

        JPanel textosAviso = new JPanel();
        textosAviso.setOpaque(false);
        textosAviso.setLayout(new BoxLayout(textosAviso, BoxLayout.Y_AXIS));
        JLabel avisoTitulo = new JLabel("Seu espaço de organização");
        avisoTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        avisoTitulo.setForeground(TEXTO);
        JLabel avisoTexto = new JLabel(
                "Escolha uma opção no menu lateral para navegar pelo sistema.");
        avisoTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        avisoTexto.setForeground(TEXTO_SECUNDARIO);
        avisoTexto.setBorder(new EmptyBorder(8, 0, 0, 0));
        textosAviso.add(avisoTitulo);
        textosAviso.add(avisoTexto);
        aviso.add(textosAviso, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 22));
        centro.setOpaque(false);
        centro.add(atalhos, BorderLayout.NORTH);
        centro.add(aviso, BorderLayout.CENTER);
        painel.add(introducao, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }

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

            if (nome.isEmpty() || professor.isEmpty() || codigo.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha o nome, o professor e o código da disciplina.",
                        "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (disciplina == null) {
                disciplinas.add(new Disciplina(nome, professor, codigo));
            } else {
                disciplina.setNome(nome);
                disciplina.setProfessor(professor);
                disciplina.setCodigo(codigo);
            }
            atualizarListaDisciplinas();
        }
    }

    private void editarDisciplinaSelecionada() {
        Disciplina selecionada = listaDisciplinas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma disciplina para editar.");
            return;
        }
        abrirFormularioDisciplina(selecionada);
    }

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
            disciplinas.remove(selecionada);
            atualizarListaDisciplinas();
        }
    }

    private void atualizarListaDisciplinas() {
        if (modeloListaDisciplinas == null) {
            return;
        }
        modeloListaDisciplinas.clear();
        for (Disciplina disciplina : disciplinas) {
            modeloListaDisciplinas.addElement(disciplina);
        }
    }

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

    private void mostrarPagina(String chave) {
        gerenciadorDeTelas.show(areaDeConteudo, chave);
        atualizarNavegacao(chave);
    }

    private void atualizarNavegacao(String chave) {
        paginaAtual = chave;
        String titulo;
        if ("inicio".equals(chave)) {
            titulo = "Visão geral";
        } else if ("disciplinas".equals(chave)) {
            titulo = "Disciplinas";
        } else if ("projetos".equals(chave)) {
            titulo = "Projetos e tarefas";
        } else if ("eventos".equals(chave)) {
            titulo = "Eventos";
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
