package ui;

import model.Medico;
import service.HospitalService;
import view.TelaLogin;

import javax.swing.*;
import java.awt.*;

public class UIConfig {

    public static void configurarJanela(JFrame janela, String texto, int width,
                                 int height) {
        janela.setTitle(texto);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(width, height);
        janela.setLocationRelativeTo(null);
        janela.setResizable(false);
    };

    public static JPanel criarHeader(JFrame frame, Medico medico, HospitalService hospitalService) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.COR_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COR_BORDA, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        String nome = (medico != null) ? medico.getNome() : "Médico";
        String detalhes = "";
        if (medico != null) {
            String crm = medico.getCrm() != null ? "CRM: " + medico.getCrm() : "";
            String esp = medico.getEspecialidade() != null ? " • " + medico.getEspecialidade() : "";
            detalhes = " • " + crm + esp;
        }

        JLabel lblTitulo = UIConfig.criarLabel("Painel Clínico do Médico", UITheme.LABEL_FONTE, Font.BOLD,
                18, UITheme.COR_TEXTO);

        JLabel lblSub = UIConfig.criarLabel("Dr(a). " + nome + detalhes, UITheme.LABEL_FONTE,
                Font.PLAIN, 12, UITheme.COR_SUBTEXTO);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBackground(UITheme.COR_CARD);
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSub);

        JButton btnSair = new JButton("Trocar Usuário");
        customizarBotaoSecundario(btnSair);
        btnSair.addActionListener(e -> {
            frame.dispose();
            new TelaLogin(hospitalService).setVisible(true);
        });

        header.add(textos, BorderLayout.WEST);
        header.add(btnSair, BorderLayout.EAST);
        return header;
    }

    public static JLabel criarLabel(String texto, String nomeFonte, int estiloFonte,
                              int tamanhoFonte, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font(nomeFonte, estiloFonte, tamanhoFonte));
        label.setForeground(cor);
        return label;
    }

    public static void customizarBotaoPrimario(JButton btn, int largura) {
        btn.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.COR_PRIMARIA);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(largura, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void customizarBotaoSecundario(JButton btn) {
        btn.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 12));
        btn.setForeground(UITheme.COR_TEXTO);
        btn.setBackground(UITheme.COR_FUNDO);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
