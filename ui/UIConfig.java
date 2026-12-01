package ui;

import java.awt.*;
import java.util.Comparator;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

import model.*;
import service.HospitalService;
import view.TelaLogin;
import java.util.List;

public class UIConfig {

    public static void configurarJanela(JFrame janela, String texto, int width,int height) {

        janela.setTitle(texto);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(width, height);
        janela.setLocationRelativeTo(null);
        janela.setResizable(false);
    };

    public static JPanel criarHeader(JFrame frame, Funcionario usuario, HospitalService hospitalService) {
        JPanel header = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        header.setBackground(UITheme.COR_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTitulo = new JLabel(" ");
        JLabel lblSub = new JLabel(" ");
        ImageIcon image = new ImageIcon("imagens/user.png");

        if (usuario instanceof Medico medico) {
            image = new ImageIcon("imagens/medico.png");

            String detalhes = "";
            String nome = medico.getNome();
            String crm = medico.getCrm() != null ? "CRM: " + medico.getCrm() : "";
            String esp = medico.getEspecialidade() != null ? " • " + medico.getEspecialidade() : "";
            detalhes = " • " + crm + esp;

            lblTitulo = criarLabel("Painel Clínico do Médico", UITheme.LABEL_FONTE, Font.BOLD,
                    18, UITheme.COR_TEXTO);

            lblSub = criarLabel("Dr(a). " + nome + detalhes, UITheme.LABEL_FONTE,
                    Font.PLAIN, 12, UITheme.COR_SUBTEXTO);
        }

        if (usuario instanceof Recepcionista recepcionista) {
            image = new ImageIcon("imagens/recepcionista.png");
            String nomeUsuario =  recepcionista.getNome();
            String turno = (recepcionista.getTurno() != null) ? " • Turno: " + recepcionista.getTurno() : "";

            lblTitulo = criarLabel("Painel do Recepcionista",UITheme.LABEL_FONTE, Font.BOLD,
                    18, UITheme.COR_TEXTO);

            lblSub = criarLabel("Usuário: " + nomeUsuario + turno, UITheme.LABEL_FONTE, Font.PLAIN,
                    12, UITheme.COR_SUBTEXTO);

        }

        if (usuario instanceof Administrador administrador) {
            image = new ImageIcon("imagens/adm.png");

            String nomeUsuario =  administrador.getNome();
            String matricula = (administrador.getMatricula() != null) ? " • Matricula: " + administrador.getMatricula() : "";
            String stringDetalhes = matricula + "  |  Nível de acesso: " + administrador.getNivelAcesso();

            lblTitulo = criarLabel("Painel do Administrador",UITheme.LABEL_FONTE, Font.BOLD,
                    18, UITheme.COR_TEXTO);

            lblSub = criarLabel("Usuário: " + nomeUsuario + stringDetalhes, UITheme.LABEL_FONTE, Font.PLAIN,
                    12, UITheme.COR_SUBTEXTO);

        }

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBackground(UITheme.COR_CARD);
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSub);

        JButton btnSair = new JButton("Trocar Usuário");
        customizarBotaoSecundario(btnSair);
        btnSair.setPreferredSize(new Dimension(140, 40));
        btnSair.addActionListener(e -> {
            frame.dispose();
            new TelaLogin(hospitalService).setVisible(true);
        });
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        direita.setOpaque(false);
        direita.add(btnSair, Component.CENTER_ALIGNMENT);

        // Imagem do Avatar + Detalhes
        JLabel imgLabel = new JLabel(image);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        esquerda.setBackground(UITheme.COR_CARD);
        esquerda.add(imgLabel);
        esquerda.add(textos);

        //  Esquerda: avatar + textos alinhados à esquerda
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 0, 12);
        header.add(esquerda, gbc);
//        header.add(esquerda, BorderLayout.WEST);
//        header.add(direita, BorderLayout.EAST);
        //  Direita: botão
        gbc.gridx = 1;
        gbc.weightx = 1.0; // ocupa o espaço central para centralizar o botão
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(0, 0, 0, 0);
        header.add(btnSair, gbc);

        return header;
    }

    public static JLabel criarLabel(String texto, String nomeFonte, int estiloFonte,int tamanhoFonte, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font(nomeFonte, estiloFonte, tamanhoFonte));
        label.setForeground(cor);
        return label;
    }

    public static JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font(UITheme.LABEL_FONTE,  Font.PLAIN, 12));
        label.setForeground(UITheme.COR_TEXTO);
        return label;
    }

    public static JTextField criarCampo() {
        JTextField campo = new JTextField();
        campo.setFont(new Font(UITheme.LABEL_FONTE, Font.PLAIN, 13));
        campo.setForeground(UITheme.COR_TEXTO);
        Border externa = BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true);
        Border interna = BorderFactory.createEmptyBorder(5, 8, 5, 8);
        campo.setBorder(BorderFactory.createCompoundBorder(externa, interna));
        return campo;
    }

    public static JPanel criarPainelCard(LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setBackground(UITheme.COR_CARD);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 10, 14)
        ));
        return painel;
    }

    public static void customizarBotaoPrimario(JButton btn, int largura) {
        btn.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.COR_PRIMARIA);
        btn.setFocusPainted(false);
        //btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(largura, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void customizarBotaoSecundario(JButton btn) {
        btn.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 12));
        btn.setForeground(UITheme.COR_TEXTO);
        btn.setBackground(UITheme.COR_FUNDO);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void customizarBotaoPerigo(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.COR_PERIGO);
        btn.setFocusPainted(false);
        //btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(180, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static boolean confirmarAcaoBotaoPerigo(Component componente, String mensagem, String titulo) {
        int resposta = JOptionPane.showConfirmDialog(
                componente,
                mensagem,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        return resposta == JOptionPane.YES_OPTION;
    }

    public static void customizarTabela(JTable tabela) {
        JTableHeader headerTabela = tabela.getTableHeader();
        headerTabela.setBackground(UITheme.COR_CABECALHO_TABELA);

        tabela.setGridColor(UITheme.COR_GRADE_TABELA);
        tabela.setSelectionBackground(UITheme.COR_LINHA_TABELA);

        tabela.setFont(new Font(UITheme.LABEL_FONTE, Font.PLAIN, 12));
        tabela.setRowHeight(30);
        tabela.getTableHeader().setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 12));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    public static JComboBox<String> criarCombo(String[] list) {
        JComboBox<String> combo = new JComboBox<>(list);
        customizarCombo(combo);
        return combo;
    }

    public static void customizarCombo(JComboBox<String> combo) {
        combo.setFont(new Font(UITheme.LABEL_FONTE, Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setForeground(UITheme.COR_TEXTO);
    }

    public static void mostrarErro(JFrame frame, String msg) {
        JOptionPane.showMessageDialog(frame, msg != null ? msg : "Erro inesperado.", "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarAviso(JFrame frame, String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    // Métodos que ordena consultas/cirurgias por status
    // Ordem: agendados primeiro, depois concluídos, depois cancelados
    public static int prioridadeStatus(String status) {
        if (status == null) {
            return 99;
        }
        String normalizado = status.trim().toLowerCase();
        if (normalizado.startsWith("agend")) {
            return 1;
        }
        if (normalizado.startsWith("conclu")) {
            return 2;
        }
        if (normalizado.startsWith("cancel")) {
            return 3;
        }
        return 4;
    }

    // Ordena listas de ItemAgenda (agendados -> concluídos -> cancelados, depois por ID)
    public static void ordenarPorPrioridade(List<ItemAgenda> agenda) {
        if (agenda == null) {
            return;
        }
        agenda.sort(
                Comparator.comparingInt((ItemAgenda item) -> prioridadeStatus(item.getStatus()))
                        .thenComparingInt(ItemAgenda::getId)
        );
    }

    // Utiliza parâmetros genéricos para ordenar List<Consulta>, List<Cirurgia>
    public static <T> void ordenarPorPrioridade(List<T> itens, Function<T, String> extratorStatus) {
        if (itens == null) {
            return;
        }
        itens.sort(
                Comparator.comparingInt((T item) -> prioridadeStatus(extratorStatus.apply(item)))
        );
    }
}
