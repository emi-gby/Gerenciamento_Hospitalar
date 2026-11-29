package view;

import model.Medico;
import model.Paciente;
import service.HospitalService;
import ui.UIConfig;
import ui.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaMedico extends JFrame {

    private final HospitalService hospitalService;
    private final Medico medico;

    // TABELAS
    private final DefaultTableModel modeloConsultas = new DefaultTableModel(
            new Object[]{"ID", "Data/Hora", "CPF Paciente", "Paciente", "Tipo Sang.", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloCirurgias = new DefaultTableModel(
            new Object[]{"ID", "Data/Hora", "CPF Paciente", "Paciente", "Tipo Sang.", "Procedimento", "Emergência", "Bolsas", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private Paciente pacienteAtualProntuario;

    TelaMedico(HospitalService service, Medico medico) {
        this.hospitalService = service;
        this.medico = medico;
        configurarJanela();
        montarLayout();
        atualizarTabelas();
    }

    private void configurarJanela(){
        UIConfig.configurarJanela(this,"Sistema de Gestão Hospitalar - Área Médica",
                UITheme.TELA_PADRAO_WIDTH, UITheme.TELA_PADRAO_HEIGHT);
    };

    private void montarLayout(){
        JPanel frame = new JPanel(new BorderLayout(12, 12));
        frame.setBackground(UITheme.COR_FUNDO);
        frame.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        frame.add(criarHeader(), BorderLayout.NORTH);

        // ABAS
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        abas.addTab("Minhas Consultas", criarAbaConsultas());
        abas.addTab("Prontuário", criarAbaProntuario());
        abas.addTab("Cirurgias", criarAbaCirurgias());

        frame.add(abas, BorderLayout.CENTER);
        setContentPane(frame);
    };

    private JPanel criarHeader() {
        return UIConfig.criarHeader(this, medico, hospitalService);
    }

    private JPanel criarAbaConsultas() {
    }

    private void atualizarTabelas(){};

}
