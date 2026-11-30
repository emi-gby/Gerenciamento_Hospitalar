package view;

import exception.EstoqueSangueInsuficienteException;
import model.*;
import service.HospitalService;
import ui.UIConfig;
import ui.UITheme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaMedico extends JFrame {

    private final HospitalService hospitalService;
    private final Medico medico;
    List<ItemAgenda> agenda = montarAgendaDoMedico();

    // TABELAS
    private final DefaultTableModel modeloAgenda = new DefaultTableModel(
        new Object[]{"Tipo", "ID", "Data/Hora", "CPF Paciente", "Paciente", "Tipo Sang.", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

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

        frame.add(UIConfig.criarHeader(this, medico, hospitalService), BorderLayout.NORTH);

        // ABAS
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        abas.addTab("Agenda", criarAbaAgenda());
        abas.addTab("Consultas", criarAbaConsultas());
        abas.addTab("Cirurgias", criarAbaCirurgias());
        abas.addTab("Pacientes", criarAbaProntuario());

        frame.add(abas, BorderLayout.CENTER);
        setContentPane(frame);
    };

    private JPanel criarAbaAgenda() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTable tabela = new JTable(modeloAgenda);
        UIConfig.customizarTabela(tabela);

        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return aba;
    }

    private JPanel criarAbaConsultas() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTable tabela = new JTable(modeloConsultas);
        UIConfig.customizarTabela(tabela);

        JButton btnAtualizar = new JButton("Atualizar Lista");
        UIConfig.customizarBotaoSecundario(btnAtualizar);
        btnAtualizar.addActionListener(e -> atualizarTabelaConsultas());


        // Botao de Cancelar Consulta
        JButton btnCancelar = new JButton("Cancelar Consulta");
        UIConfig.customizarBotaoPerigo(btnCancelar);
        btnCancelar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this,"Selecione uma consulta na tabela para cancelar.");
                return;
            }

            if (!UIConfig.confirmarAcaoBotaoPerigo(
                    this,
                    "Tem certeza que deseja cancelar esta consulta?",
                    "Confirmar Cancelamento")) {
                return;
            }

            int idConsulta = (int) modeloConsultas.getValueAt(linha, 0);
            try {
                hospitalService.cancelarConsulta(idConsulta);
                atualizarTabelaConsultas();
                atualizarTabelaAgenda();
                JOptionPane.showMessageDialog(this, "Consulta cancelada com sucesso.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        // Botao de Concluir Consulta
        JButton btnConcluir = new JButton("Concluir Consulta");
        UIConfig.customizarBotaoPrimario(btnConcluir, 150);
        btnConcluir.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this,"Selecione uma consulta na tabela para concluir.");
                return;
            }
            int idConsulta = (int) modeloConsultas.getValueAt(linha, 0);
            try {
                hospitalService.concluirConsulta(idConsulta);
                atualizarTabelaConsultas();
                atualizarTabelaAgenda();
                JOptionPane.showMessageDialog(this, "Consulta concluída com sucesso.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rodape.setBackground(UITheme.COR_FUNDO);
        rodape.add(btnAtualizar);
        rodape.add(btnCancelar);
        rodape.add(btnConcluir);

        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        aba.add(rodape, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAbaProntuario() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        // Busca por CPF
        JTextField txtCpfBusca = UIConfig.criarCampo();
        JButton btnBuscar = new JButton("Buscar Paciente");
        UIConfig.customizarBotaoPrimario(btnBuscar, 160);

        JLabel lblPacienteInfo = new JLabel("Nenhum paciente carregado.");
        lblPacienteInfo.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        lblPacienteInfo.setForeground(UITheme.COR_TEXTO);

        JPanel barraBusca = UIConfig.criarPainelCard(new BorderLayout(10, 8));
        JPanel linhaCpf = new JPanel(new BorderLayout(8, 0));
        linhaCpf.setBackground(UITheme.COR_CARD);
        linhaCpf.add(UIConfig.criarLabel("CPF do paciente:"), BorderLayout.WEST);
        linhaCpf.add(txtCpfBusca, BorderLayout.CENTER);
        linhaCpf.add(btnBuscar, BorderLayout.EAST);

        barraBusca.add(linhaCpf, BorderLayout.NORTH);
        barraBusca.add(lblPacienteInfo, BorderLayout.SOUTH);

        // Visualização do histórico e alergias
        JTextArea areaHistorico = new JTextArea();
        areaHistorico.setEditable(false);
        areaHistorico.setFont(new Font(UITheme.LABEL_FONTE, Font.PLAIN, 13));
        areaHistorico.setLineWrap(true);
        areaHistorico.setWrapStyleWord(true);
        areaHistorico.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollHistorico = new JScrollPane(areaHistorico);
        scrollHistorico.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.COR_BORDA), "Alergias e Histórico Clínico"
        ));

        // Formulário para adicionar alergia e registro -≥ Atualizar grid
        JTextField txtAlergia = UIConfig.criarCampo();
        JButton btnAddAlergia = new JButton("Adicionar Alergia");
        UIConfig.customizarBotaoSecundario(btnAddAlergia);
        btnAddAlergia.setPreferredSize(new Dimension(160, 34));

        JTextField txtDescricao = UIConfig.criarCampo();
        JTextField txtPrescricao = UIConfig.criarCampo();
        JButton btnAddRegistro = new JButton("Salvar Registro no Prontuário");
        UIConfig.customizarBotaoPrimario(btnAddRegistro, 230);

        JPanel formInferior = UIConfig.criarPainelCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formInferior.add(UIConfig.criarLabel("Nova alergia:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formInferior.add(txtAlergia, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formInferior.add(btnAddAlergia, gbc);

        // Linha divisória
        JSeparator separador = new JSeparator();
        separador.setForeground(Color.LIGHT_GRAY);
        gbc.gridx = 0; gbc.gridwidth = 3;;
        gbc.gridy = 1; gbc.weightx = 1.0;
        gbc.insets = new Insets(12, 6, 12, 6);

        formInferior.add(separador, gbc);

        // Descrição
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 1; gbc.weightx = 0;
        //gbc.insets = new Insets(5, 6, 5, 6);
        formInferior.add(UIConfig.criarLabel("Descrição / Evolução:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        formInferior.add(txtDescricao, gbc);

        // Prescrição
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0;
        formInferior.add(UIConfig.criarLabel("Prescrição (opcional):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formInferior.add(txtPrescricao, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formInferior.add(btnAddRegistro, gbc);

        // !!!!!! Est.
        Runnable recarregarProntuarioNaTela = () -> {
            if (pacienteAtualProntuario == null) {
                lblPacienteInfo.setText("Nenhum paciente carregado.");
                areaHistorico.setText("");
                return;
            }
            lblPacienteInfo.setText(
                    "Paciente: " + pacienteAtualProntuario.getNome()
                            + " | CPF: " + pacienteAtualProntuario.getCpf()
                            + " | Tipo Sanguíneo: " + pacienteAtualProntuario.getTipoSanguineo()
                            + " | Convênio: " + pacienteAtualProntuario.getConvenio()
            );

            Prontuario pr = pacienteAtualProntuario.getProntuario();
            StringBuilder sb = new StringBuilder();
            if (pr == null) {
                sb.append("Prontuário não disponível.");
            } else {
                sb.append("ALERGIAS:\n");
                List<String> alergias = pr.getAlergias();
                if (alergias == null || alergias.isEmpty()) {
                    sb.append(" - Nenhuma alergia registrada.\n");
                } else {
                    for (String a : alergias) {
                        sb.append(" - ").append(a).append("\n");
                    }
                }
                sb.append("\nREGISTROS DE ATENDIMENTO:\n");
                List<String> registros = pr.consultarRegistros();
                if (registros == null || registros.isEmpty()) {
                    sb.append(" - Nenhum registro clínico até o momento.\n");
                } else {
                    for (String reg : registros) {
                        sb.append("--------------------------------------------------\n");
                        sb.append(reg).append("\n");
                    }
                }
            }
            areaHistorico.setText(sb.toString());
            areaHistorico.setCaretPosition(0);
        };

        // Evento -> Buscar paciente por CPF
        btnBuscar.addActionListener(e -> {
            String cpf = txtCpfBusca.getText().trim();
            if (cpf.isEmpty()) {
                UIConfig.mostrarAviso(this,"Informe o CPF do paciente.");
                return;
            }
            Paciente p = hospitalService.buscarPacientePorCpf(cpf);
            if (p == null) {
                pacienteAtualProntuario = null;
                recarregarProntuarioNaTela.run();
                UIConfig.mostrarAviso(this,"Paciente não encontrado.");
                return;
            }
            pacienteAtualProntuario = p;
            recarregarProntuarioNaTela.run();
        });

        // Evento -> Adicionar Alergia
        btnAddAlergia.addActionListener(e -> {
            if (pacienteAtualProntuario == null) {
                UIConfig.mostrarAviso(this,"Busque um paciente antes de adicionar alergia.");
                return;
            }
            String alergia = txtAlergia.getText().trim();
            if (alergia.isEmpty()) {
                UIConfig.mostrarAviso(this,"Informe o nome da alergia.");
                return;
            }
            try {
                hospitalService.adicionarAlergiaProntuario(pacienteAtualProntuario.getCpf(), alergia);
                txtAlergia.setText("");
                recarregarProntuarioNaTela.run();
                JOptionPane.showMessageDialog(this, "Alergia adicionada ao prontuário.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        // Evento -> Adicionar Registro
        btnAddRegistro.addActionListener(e -> {
            if (pacienteAtualProntuario == null) {
                UIConfig.mostrarAviso(this,"Busque um paciente antes de adicionar um registro.");
                return;
            }
            String descricao = txtDescricao.getText().trim();
            String prescricao = txtPrescricao.getText().trim();
            if (descricao.isEmpty()) {
                UIConfig.mostrarAviso(this,"Preencha a descrição do atendimento.");
                return;
            }
            try {
                if (prescricao.isEmpty()) {
                    hospitalService.adicionarRegistroProntuario(medico, pacienteAtualProntuario.getCpf(), descricao);
                } else {
                    hospitalService.adicionarRegistroProntuario(medico, pacienteAtualProntuario.getCpf(), descricao, prescricao);
                }
                txtDescricao.setText("");
                txtPrescricao.setText("");
                recarregarProntuarioNaTela.run();
                JOptionPane.showMessageDialog(this, "Registro salvo no prontuário.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        aba.add(barraBusca, BorderLayout.NORTH);
        aba.add(scrollHistorico, BorderLayout.CENTER);
        aba.add(formInferior, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAbaCirurgias() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTable tabela = new JTable(modeloCirurgias);
        UIConfig.customizarTabela(tabela);

        JButton btnAtualizar = new JButton("Atualizar Lista");
        UIConfig.customizarBotaoSecundario(btnAtualizar);
        btnAtualizar.addActionListener(e -> atualizarTabelaCirurgias());

        // Botao de Cancelar Cirurgia
        JButton btnCancelar = new JButton("Cancelar Cirurgia");
        UIConfig.customizarBotaoPerigo(btnCancelar);
        btnCancelar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this,"Selecione uma cirurgia na tabela para cancelar.");
                return;
            }
            if (!UIConfig.confirmarAcaoBotaoPerigo(
                    this,
                    "Tem certeza que deseja cancelar esta consulta?",
                    "Confirmar Cancelamento")) {
                return;
            }
            int idCirurgia = (int) modeloCirurgias.getValueAt(linha, 0);
            try {
                hospitalService.cancelarCirurgia(idCirurgia);
                atualizarTabelaCirurgias();
                atualizarTabelaAgenda();
                JOptionPane.showMessageDialog(this, "Cirurgia cancelada com sucesso.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        // Botao de Concluir Cirurgia
        JButton btnRealizar = new JButton("Autorizar e Realizar Cirurgia");
        UIConfig.customizarBotaoPrimario(btnRealizar, 230);
        btnRealizar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this,"Selecione uma cirurgia na tabela.");
                return;
            }
            int idCirurgia = (int) modeloCirurgias.getValueAt(linha, 0);
            try {
                hospitalService.realizarCirurgia(idCirurgia);
                atualizarTabelaCirurgias();
                atualizarTabelaAgenda();
                JOptionPane.showMessageDialog(this, "Cirurgia autorizada e concluída com sucesso.");
            } catch (EstoqueSangueInsuficienteException esie) {
                atualizarTabelaCirurgias();
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível realizar a cirurgia: " + esie.getMessage(),
                        "Estoque de Sangue Insuficiente",
                        JOptionPane.WARNING_MESSAGE
                );
            } catch (Exception ex) {
                atualizarTabelaCirurgias();
                atualizarTabelaAgenda();
                UIConfig.mostrarErro(this, ex.getMessage());
            }
        });
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rodape.setBackground(UITheme.COR_FUNDO);
        rodape.add(btnAtualizar);
        rodape.add(btnCancelar);
        rodape.add(btnRealizar);

        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        aba.add(rodape, BorderLayout.SOUTH);
        return aba;
    }

    private void atualizarTabelas(){
        atualizarTabelaConsultas();
        atualizarTabelaCirurgias();
        atualizarTabelaAgenda();
    };

    private void atualizarTabelaAgenda() {
        modeloAgenda.setRowCount(0);
        List<ItemAgenda> agenda = montarAgendaDoMedico();

        for (ItemAgenda item : agenda) {
            modeloAgenda.addRow(new Object[]{
                    item.getTipo(),
                    item.getId(),
                    item.getDataHora(),
                    item.getCpfPaciente(),
                    item.getNomePaciente(),
                    item.getTipoSanguineo(),
                    item.getStatus()
            });
        }
    }

    private void atualizarTabelaConsultas() {
        modeloConsultas.setRowCount(0);
        List<Consulta> lista = hospitalService.listarConsultasPorMedico(medico);
        if (lista != null) {
            for (Consulta c : lista) {
                if (c != null) {
                    String cpfPac = c.getPaciente() != null ? c.getPaciente().getCpf() : "";
                    String nomePac = c.getPaciente() != null ? c.getPaciente().getNome() : "";
                    String tipoSang = c.getPaciente() != null ? c.getPaciente().getTipoSanguineo() : "";
                    modeloConsultas.addRow(new Object[]{
                            c.getIdConsulta(),
                            c.getDataHora(),
                            cpfPac,
                            nomePac,
                            tipoSang,
                            c.getStatus()
                    });
                }
            }
        }
    }

    private void atualizarTabelaCirurgias() {
        modeloCirurgias.setRowCount(0);
        List<Cirurgia> todas = hospitalService.listarCirurgias();
        if (todas != null) {
            for (Cirurgia cir : todas) {
                if (cir != null && cir.getMedico() != null && medico != null
                        && medico.getMatricula().equals(cir.getMedico().getMatricula())) {
                    String cpfPac = cir.getPaciente() != null ? cir.getPaciente().getCpf() : "";
                    String nomePac = cir.getPaciente() != null ? cir.getPaciente().getNome() : "";
                    String tipoSang = cir.getPaciente() != null ? cir.getPaciente().getTipoSanguineo() : "";
                    modeloCirurgias.addRow(new Object[]{
                            cir.getIdCirurgia(),
                            cir.getDataHora(),
                            cpfPac,
                            nomePac,
                            tipoSang,
                            cir.getTipoCirurgia(),
                            cir.isEmergencia() ? "Sim" : "Não",
                            cir.getBolsasSangueNecessarias(),
                            cir.getStatus()
                    });
                }
            }
        }
    }

    // Monta a agenda do médico
    private List<ItemAgenda> montarAgendaDoMedico() {
        List<ItemAgenda> agenda = new ArrayList<>();
        if (medico == null) {
            return agenda;
        }

        List<Consulta> consultas = hospitalService.listarConsultasPorMedico(medico);
        if (consultas != null) {
            for (Consulta c : consultas) {
                if (c != null) {
                    String cpf = c.getPaciente() != null ? c.getPaciente().getCpf() : "";
                    String nome = c.getPaciente() != null ? c.getPaciente().getNome() : "";
                    String sang = c.getPaciente() != null ? c.getPaciente().getTipoSanguineo() : "";
                    agenda.add(new ItemAgenda(
                            "Consulta",
                            c.getIdConsulta(),
                            c.getDataHora(),
                            cpf,
                            nome,
                            sang,
                            "Atendimento clínico",
                            c.getStatus()
                    ));
                }
            }
        }

        List<Cirurgia> cirurgias = hospitalService.listarCirurgias();
        if (cirurgias != null) {
            for (Cirurgia cir : cirurgias) {
                if (cir != null && cir.getMedico() != null
                        && medico.getMatricula().equals(cir.getMedico().getMatricula())) {
                    String cpf = cir.getPaciente() != null ? cir.getPaciente().getCpf() : "";
                    String nome = cir.getPaciente() != null ? cir.getPaciente().getNome() : "";
                    String sang = cir.getPaciente() != null ? cir.getPaciente().getTipoSanguineo() : "";
                    String extra = cir.getTipoCirurgia()
                            + (cir.isEmergencia() ? " [EMERGÊNCIA]" : "")
                            + " (" + cir.getBolsasSangueNecessarias() + " bolsas)";
                    agenda.add(new ItemAgenda(
                            "Cirurgia",
                            cir.getIdCirurgia(),
                            cir.getDataHora(),
                            cpf,
                            nome,
                            sang,
                            extra,
                            cir.getStatus()
                    ));
                }
            }
        }
        return agenda;
    }

    private int prioridadeStatus(String status) {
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

    // Organiza a agenda por prioridade de status na lista de ItemAgenda
    private void ordenarPorPrioridade(List<ItemAgenda> agenda) {
        agenda.sort(
                Comparator.comparingInt((ItemAgenda item) -> prioridadeStatus(item.getStatus()))
                        .thenComparingInt(ItemAgenda::getId)
        );
    }
}
