package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import model.Administrador;
import model.Funcionario;
import model.Medico;
import model.Recepcionista;
import service.HospitalService;
import ui.UIConfig;
import ui.UITheme;

public class TelaLogin extends JFrame{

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
        UIConfig.configurarJanela(this,"Sistema de Gestão Hospitalar",
                UITheme.LOGIN_WIDTH, UITheme.LOGIN_HEIGHT);
    }

    private void montarLayout() {
        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(UITheme.COR_FUNDO);
        fundo.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        JLabel lblBadge = UIConfig.criarLabel("PORTAL CLÍNICO", UITheme.LABEL_FONTE, Font.BOLD,
                11, UITheme.COR_PRIMARIA);
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);


        JLabel lblTitulo = UIConfig.criarLabel("Acesso ao Sistema",UITheme.LABEL_FONTE, Font.BOLD,
                22, UITheme.COR_TEXTO);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);


        JLabel lblSubtitulo = UIConfig.criarLabel("Informe suas credenciais para continuar", UITheme.LABEL_FONTE,
                Font.PLAIN, 12, UITheme.COR_SUBTEXTO);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);


        card.add(lblBadge);
        card.add(Box.createVerticalStrut(4));
        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSubtitulo);
        card.add(Box.createVerticalStrut(22));

        // Campo Login
        JLabel lblLogin = UIConfig.criarLabel("Login", UITheme.LABEL_FONTE, Font.BOLD, 12, UITheme.COR_TEXTO);
        lblLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        customizarCampoTexto(txtLogin);
        card.add(lblLogin);
        card.add(Box.createVerticalStrut(6));
        card.add(txtLogin);
        card.add(Box.createVerticalStrut(14));

        // Campo Senha
        JLabel lblSenha = UIConfig.criarLabel("Senha", UITheme.LABEL_FONTE, Font.BOLD, 12, UITheme.COR_TEXTO);
        lblSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        customizarCampoTexto(txtSenha);
        card.add(lblSenha);
        card.add(Box.createVerticalStrut(6));
        card.add(txtSenha);
        card.add(Box.createVerticalStrut(8));

        // Mensagem de erro
        lblFeedback = UIConfig.criarLabel(" ", UITheme.LABEL_FONTE, Font.PLAIN, 12, UITheme.COR_ERRO);
        lblFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblFeedback);
        card.add(Box.createVerticalStrut(12));

        // Botão principal
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setBackground(UITheme.COR_PRIMARIA);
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
        // Enter em qualquer campo aciona o botão "Entrar"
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
            // limpa só a senha e devolve o foco para o usuário tentar de novo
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
            // segurança: só ocorre se surgir um novo tipo de Funcionario sem tela própria
            lblFeedback.setText("Perfil de funcionário não reconhecido.");
        }
    }


    private void customizarCampoTexto(JTextField campo) {
        campo.setFont(new Font(UITheme.LABEL_FONTE, Font.PLAIN, 14));
        campo.setForeground(UITheme.COR_TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campo.setPreferredSize(new Dimension(320, 38));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);

        Border bordaExterna = BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true);
        Border paddingInterno = BorderFactory.createEmptyBorder(6, 10, 6, 10);
        campo.setBorder(BorderFactory.createCompoundBorder(bordaExterna, paddingInterno));
    }
}

