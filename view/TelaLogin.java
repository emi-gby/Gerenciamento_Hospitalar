package view;

import service.HospitalService;
import model.Funcionario;
import model.Recepcionista;
import model.Medico;
import model.Administrador;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class TelaLogin extends JFrame{
    private static final Color COR_FUNDO = new Color(241, 245, 249);
    private static final Color COR_CARD = Color.WHITE;
    private static final Color COR_PRIMARIA = new Color(15, 118, 110);
    private static final Color COR_TEXTO = new Color(12, 18, 26);
    private static final Color COR_SUBTEXTO = new Color(100, 116, 139);
    private static final Color COR_BORDA = new Color(203, 213, 225);
    private static final Color COR_ERRO = new Color(227, 17, 17);

    private static final String LABEL_FONTE = "SansSerif";

    private final HospitalService hospitalService;
    private final JTextField txtLogin = new JTextField(18);
    private final JPasswordField txtSenha = new JPasswordField(18);
    private final JButton btnEntrar = new JButton("Entrar");
    private JLabel lblFeedback;

    public TelaLogin(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
        configurarJanela();
        montarLayout();
    }

    private void configurarJanela() {
        setTitle("Sistema de Gestão Hospitalar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 490);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void montarLayout() {
        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(COR_FUNDO);
        fundo.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        JLabel lblBadge = criarLabel("PORTAL CLÍNICO", LABEL_FONTE, Font.BOLD,
                11, COR_PRIMARIA);

        JLabel lblTitulo = criarLabel("Acesso ao Sistema",LABEL_FONTE, Font.BOLD,
                22, COR_TEXTO);

        JLabel lblSubtitulo = criarLabel("Informe suas credenciais para continuar", LABEL_FONTE,
                Font.PLAIN, 12, COR_SUBTEXTO);

        card.add(lblBadge);
        card.add(Box.createVerticalStrut(4));
        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSubtitulo);
        card.add(Box.createVerticalStrut(22));

        // Campo Login
        JLabel lblLogin = criarLabel("Login", LABEL_FONTE, Font.BOLD, 12, COR_TEXTO);
        customizarCampoTexto(txtLogin);
        card.add(lblLogin);
        card.add(Box.createVerticalStrut(6));
        card.add(txtLogin);
        card.add(Box.createVerticalStrut(14));

        // Campo Senha
        JLabel lblSenha = criarLabel("Senha", LABEL_FONTE, Font.BOLD, 12, COR_TEXTO);
        customizarCampoTexto(txtSenha);
        card.add(lblSenha);
        card.add(Box.createVerticalStrut(6));
        card.add(txtSenha);
        card.add(Box.createVerticalStrut(8));

        // Mensagem de erro
        lblFeedback = criarLabel(" ", LABEL_FONTE, Font.PLAIN, 12, COR_ERRO);
        card.add(lblFeedback);
        card.add(Box.createVerticalStrut(12));

        // Botão principal
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setBackground(COR_PRIMARIA);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setBorderPainted(false);
        btnEntrar.setOpaque(true);
        btnEntrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEntrar.setPreferredSize(new Dimension(320, 40));
        btnEntrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(btnEntrar);
        btnEntrar.addActionListener(e -> realizarLogin());

        // Grid Tela
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fundo.add(card, gbc);

        setContentPane(fundo);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private void realizarLogin() {
        lblFeedback.setText(" ");
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            lblFeedback.setText("Preencha o login e a senha.");
            return;
        }

        Funcionario usuarioLogado;
        try {
            usuarioLogado = hospitalService.autenticar(login, senha);
        } catch (Exception e) {
            lblFeedback.setText("Erro ao autenticar: " + e.getMessage());
            return;
        }

        if (usuarioLogado == null) {
            lblFeedback.setText("Login ou senha inválidos.");
            txtSenha.setText("");
            txtSenha.requestFocusInWindow();
            return;
        }

        abrirTelaPorPerfil(usuarioLogado);
        dispose();
    }

    private void abrirTelaPorPerfil(Funcionario usuario) {
        if (usuario instanceof Administrador) {
            new TelaAdministrador(hospitalService, (Administrador) usuario).setVisible(true);
        } else if (usuario instanceof Medico) {
            new TelaMedico(hospitalService, (Medico) usuario).setVisible(true);
        } else if (usuario instanceof Recepcionista) {
            new TelaRecepcionista(hospitalService, (Recepcionista) usuario).setVisible(true);
        } else {
            lblFeedback.setText("Perfil de funcionário não reconhecido.");
        }
    }

    private JLabel criarLabel(String texto, String nomeFonte, int estiloFonte,
                              int tamanhoFonte, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font(nomeFonte, estiloFonte, tamanhoFonte));
        label.setForeground(cor);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void customizarCampoTexto(JTextField campo) {
        campo.setFont(new Font(LABEL_FONTE, Font.PLAIN, 14));
        campo.setForeground(COR_TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campo.setPreferredSize(new Dimension(320, 38));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);

        Border bordaExterna = BorderFactory.createLineBorder(COR_BORDA, 1, true);
        Border paddingInterno = BorderFactory.createEmptyBorder(6, 10, 6, 10);
        campo.setBorder(BorderFactory.createCompoundBorder(bordaExterna, paddingInterno));
    }
}

