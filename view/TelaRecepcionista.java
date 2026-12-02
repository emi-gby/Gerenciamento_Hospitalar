package view;

import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.HospitalService;
import ui.UIConfig;
import ui.UITheme;
import java.util.List;

public class TelaRecepcionista extends JFrame {

    private final HospitalService hospitalService;
    private final Recepcionista recepcionista;

    // Estado de edição: null = o formulário está em modo de cadastro
    private String cpfPacienteEmEdicao;
    private Integer idConsultaEmEdicao;
    private Integer idCirurgiaEmEdicao;

    // Modelos de tabela
    private final DefaultTableModel modeloPacientes = new DefaultTableModel(
            new Object[]{"Nome", "CPF", "Nascimento", "Telefone", "Tipo Sang.", "Convênio"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloConsultas = new DefaultTableModel(
            new Object[]{"ID", "Data/Hora", "CPF Paciente", "Paciente", "Matrícula Médico", "Médico", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloCirurgias = new DefaultTableModel(
            new Object[]{"ID", "Data/Hora", "Paciente", "Médico", "Tipo", "Emergência", "Bolsas", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloSangue = new DefaultTableModel(
            new Object[]{"Tipo Sanguíneo", "Bolsas Disponíveis"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    TelaRecepcionista(HospitalService service, Recepcionista recepcionista) {
        this.hospitalService = service;
        this.recepcionista = recepcionista;
        configurarJanela();
        montarLayout();
        atualizarTodasTabelas();
    }

    private void configurarJanela() {
        UIConfig.configurarJanela(this,"Sistema Hospitalar - Recepção",
                UITheme.TELA_PADRAO_WIDTH, UITheme.TELA_PADRAO_HEIGHT);

    }

    private void montarLayout() {
        JPanel frame = new JPanel(new BorderLayout(12, 12));
        frame.setBackground(UITheme.COR_FUNDO);
        frame.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        frame.add(UIConfig.criarHeader(this, recepcionista, hospitalService), BorderLayout.NORTH);

        // ABAS
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
        abas.addTab("Pacientes", criarAbaPacientes());
        abas.addTab("Consultas", criarAbaConsultas());
        abas.addTab("Cirurgias", criarAbaCirurgias());
        abas.addTab("Banco de Sangue", criarAbaBancoSangue());

        frame.add(abas, BorderLayout.CENTER);
        setContentPane(frame);
    }

    // CRIAR ABAS
    private JPanel criarAbaPacientes() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTextField txtNome = UIConfig.criarCampo();
        JTextField txtCpf = UIConfig.criarCampo();
        JTextField txtNasc = UIConfig.criarCampo();
        JTextField txtTelefone = UIConfig.criarCampo();
        JComboBox<String> cmbTipoSang = new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });
        UIConfig.customizarCombo(cmbTipoSang);
        JTextField txtConvenio = UIConfig.criarCampo();

        JPanel form = UIConfig.criarPainelCard(new GridLayout(6, 2, 10, 8));
        form.add(UIConfig.criarLabel("Nome completo:"));
        form.add(txtNome);
        form.add(UIConfig.criarLabel("CPF:"));
        form.add(txtCpf);
        form.add(UIConfig.criarLabel("Data de nascimento:"));
        form.add(txtNasc);
        form.add(UIConfig.criarLabel("Telefone:"));
        form.add(txtTelefone);
        form.add(UIConfig.criarLabel("Tipo sanguíneo:"));
        form.add(cmbTipoSang);
        form.add(UIConfig.criarLabel("Convênio:"));
        form.add(txtConvenio);

        JButton btnSalvar = new JButton("Cadastrar Paciente");
        UIConfig.customizarBotaoPrimario(btnSalvar, 240);

        JTable tabela = new JTable(modeloPacientes);
        UIConfig.customizarTabela(tabela);

        JButton btnEditar = new JButton("Editar Paciente Selecionado");
        UIConfig.customizarBotaoPrimario(btnEditar, 240);
        JButton btnCancelarEdicao = new JButton("Cancelar Edição");
        UIConfig.customizarBotaoPerigo(btnCancelarEdicao);
        btnCancelarEdicao.setEnabled(false);

        // volta o formulário para o modo de cadastro
        Runnable voltarParaCadastro = () -> {
            cpfPacienteEmEdicao = null;
            txtNome.setText("");
            txtCpf.setText("");
            txtNasc.setText("");
            txtTelefone.setText("");
            txtConvenio.setText("");
            cmbTipoSang.setSelectedIndex(0);
            txtCpf.setEnabled(true);
            btnSalvar.setText("Cadastrar Paciente");
            btnCancelarEdicao.setEnabled(false);
        };

        btnSalvar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().trim();
            String nasc = txtNasc.getText().trim();
            String telefone = txtTelefone.getText().trim();
            String tipoSang = cmbTipoSang.getSelectedItem() != null
                    ? cmbTipoSang.getSelectedItem().toString().trim()
                    : "";
            String convenio = txtConvenio.getText().trim();
            // Verifica se os campos de texto estão vazios, caso estejam, lança um aviso
            if ((nome.isEmpty()) || (cpfPacienteEmEdicao == null && (cpf.isEmpty())) || nasc.isEmpty() ||
                    telefone.isEmpty() || tipoSang.isEmpty()){
                UIConfig.mostrarAviso(this, "Preencha todos os dados do paciente.");
                return;
            }
            try {
                String mensagem;
                if (cpfPacienteEmEdicao == null) {
                    hospitalService.cadastrarPaciente(
                            txtNome.getText().trim(),
                            txtCpf.getText().trim(),
                            txtNasc.getText().trim(),
                            txtTelefone.getText().trim(),
                            (String) cmbTipoSang.getSelectedItem(),
                            txtConvenio.getText().trim()
                    );
                    mensagem = "Paciente cadastrado com sucesso.";
                } else {
                    // o CPF não muda: é a chave que liga o paciente às consultas e cirurgias
                    hospitalService.atualizarPaciente(
                            cpfPacienteEmEdicao,
                            txtNome.getText().trim(),
                            txtNasc.getText().trim(),
                            txtTelefone.getText().trim(),
                            (String) cmbTipoSang.getSelectedItem(),
                            txtConvenio.getText().trim()
                    );
                    mensagem = "Paciente atualizado com sucesso.";
                }
                voltarParaCadastro.run();
                atualizarTabelaPacientes();
                JOptionPane.showMessageDialog(this, mensagem);
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this, "Selecione um paciente na tabela para editar.");
                return;
            }
            String cpf = (String) modeloPacientes.getValueAt(linha, 1);
            Paciente p = hospitalService.buscarPacientePorCpf(cpf);
            if (p == null) {
                UIConfig.mostrarAviso(this, "Paciente não encontrado.");
                return;
            }
            cpfPacienteEmEdicao = p.getCpf();
            txtNome.setText(p.getNome());
            txtCpf.setText(p.getCpf());
            txtCpf.setEnabled(false);
            txtNasc.setText(p.getDataNascimento());
            txtTelefone.setText(p.getTelefone());
            selecionarNoCombo(cmbTipoSang, p.getTipoSanguineo());
            txtConvenio.setText(p.getConvenio());
            btnSalvar.setText("Salvar Alterações");
            btnCancelarEdicao.setEnabled(true);
        });

        btnCancelarEdicao.addActionListener(e -> voltarParaCadastro.run());

        JPanel norte = new JPanel(new BorderLayout(8, 8));
        norte.setBackground(UITheme.COR_FUNDO);
        norte.add(form, BorderLayout.CENTER);
        norte.add(btnSalvar, BorderLayout.SOUTH);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setBackground(UITheme.COR_FUNDO);
        acoes.add(btnEditar);
        acoes.add(btnCancelarEdicao);

        aba.add(norte, BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        aba.add(acoes, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAbaConsultas() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTextField txtDataHora = UIConfig.criarCampo();
        JTextField txtCpfPaciente = UIConfig.criarCampo();
        JTextField txtMatMedico = UIConfig.criarCampo();

        JPanel form = UIConfig.criarPainelCard(new GridLayout(3, 2, 10, 8));
        form.add(UIConfig.criarLabel("Data/Hora:"));
        form.add(txtDataHora);
        form.add(UIConfig.criarLabel("CPF do paciente:"));
        form.add(txtCpfPaciente);
        form.add(UIConfig.criarLabel("Matrícula do médico:"));
        form.add(txtMatMedico);

        JButton btnAgendar = new JButton("Agendar Consulta");
        UIConfig.customizarBotaoPrimario(btnAgendar, 180);

        JTable tabela = new JTable(modeloConsultas);
        UIConfig.customizarTabela(tabela);

        JButton btnEditar = new JButton("Editar Consulta Selecionada");
        UIConfig.customizarBotaoPrimario(btnEditar, 240);
        JButton btnCancelarEdicao = new JButton("Cancelar Edição");
        UIConfig.customizarBotaoPerigo(btnCancelarEdicao);
        btnCancelarEdicao.setEnabled(false);

        // volta o formulário para o modo de agendamento
        Runnable voltarParaAgendamento = () -> {
            idConsultaEmEdicao = null;
            txtDataHora.setText("");
            txtCpfPaciente.setText("");
            txtMatMedico.setText("");
            txtCpfPaciente.setEnabled(true);
            btnAgendar.setText("Agendar Consulta");
            btnCancelarEdicao.setEnabled(false);
        };

        btnAgendar.addActionListener(e -> {
            try {
                String mensagem;
                if (idConsultaEmEdicao == null) {
                    hospitalService.agendarConsulta(
                            txtDataHora.getText().trim(),
                            txtCpfPaciente.getText().trim(),
                            txtMatMedico.getText().trim()
                    );
                    mensagem = "Consulta agendada com sucesso.";
                } else {
                    // o paciente não muda: só a data/hora e o médico
                    hospitalService.atualizarConsulta(
                            idConsultaEmEdicao,
                            txtDataHora.getText().trim(),
                            txtMatMedico.getText().trim()
                    );
                    mensagem = "Consulta atualizada com sucesso.";
                }
                voltarParaAgendamento.run();
                atualizarTabelaConsultas();
                JOptionPane.showMessageDialog(this, mensagem);
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this, "Selecione uma consulta na tabela para editar.");
                return;
            }
            int idConsulta = (int) modeloConsultas.getValueAt(linha, 0);
            Consulta c = buscarConsultaPorId(idConsulta);
            if (c == null) {
                UIConfig.mostrarAviso(this, "Consulta não encontrada.");
                return;
            }
            if ("Concluida".equals(c.getStatus()) || "Cancelada".equals(c.getStatus())) {
                UIConfig.mostrarAviso(this,"Consulta concluída ou cancelada não pode ser editada.");
                return;
            }

            idConsultaEmEdicao = idConsulta;
            txtDataHora.setText(c.getDataHora());
            txtCpfPaciente.setText(c.getPaciente().getCpf());
            txtCpfPaciente.setEnabled(false);
            txtMatMedico.setText(c.getMedico().getMatricula());
            btnAgendar.setText("Salvar Alterações");
            btnCancelarEdicao.setEnabled(true);
        });

        btnCancelarEdicao.addActionListener(e -> voltarParaAgendamento.run());

        JPanel norte = new JPanel(new BorderLayout(8, 8));
        norte.setBackground(UITheme.COR_FUNDO);
        norte.add(form, BorderLayout.CENTER);
        norte.add(btnAgendar, BorderLayout.SOUTH);

        JButton btnCancelar = new JButton("Cancelar Consulta Selecionada");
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
                if (idConsultaEmEdicao != null && idConsultaEmEdicao == idConsulta) {
                    voltarParaAgendamento.run();
                }
                atualizarTabelaConsultas();
                JOptionPane.showMessageDialog(this, "Consulta cancelada.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setBackground(UITheme.COR_FUNDO);
        acoes.add(btnEditar);
        acoes.add(btnCancelarEdicao);
        acoes.add(btnCancelar);

        aba.add(norte, BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        aba.add(acoes, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAbaCirurgias() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTextField txtCpfPaciente = UIConfig.criarCampo();
        JTextField txtMatMedico = UIConfig.criarCampo();
        JTextField txtDataHora = UIConfig.criarCampo();
        JTextField txtTipoCirurgia = UIConfig.criarCampo();
        JTextField txtBolsas = UIConfig.criarCampo();
        JCheckBox chkEmergencia = new JCheckBox("Cirurgia de emergência");
        chkEmergencia.setBackground(UITheme.COR_CARD);
        chkEmergencia.setForeground(UITheme.COR_TEXTO);

        JPanel form = UIConfig.criarPainelCard(new GridLayout(6, 2, 10, 8));
        form.add(UIConfig.criarLabel("CPF do paciente:"));
        form.add(txtCpfPaciente);
        form.add(UIConfig.criarLabel("Matrícula do médico:"));
        form.add(txtMatMedico);
        form.add(UIConfig.criarLabel("Data e hora:"));
        form.add(txtDataHora);
        form.add(UIConfig.criarLabel("Tipo de cirurgia:"));
        form.add(txtTipoCirurgia);
        form.add(UIConfig.criarLabel("Bolsas de sangue necessárias:"));
        form.add(txtBolsas);
        form.add(UIConfig.criarLabel("Prioridade:"));
        form.add(chkEmergencia);

        JButton btnSolicitar = new JButton("Solicitar Cirurgia");
        UIConfig.customizarBotaoPrimario(btnSolicitar, 180);

        JTable tabela = new JTable(modeloCirurgias);
        UIConfig.customizarTabela(tabela);

        JButton btnEditar = new JButton("Editar Cirurgia Selecionada");
        UIConfig.customizarBotaoPrimario(btnEditar, 240);
        JButton btnCancelarEdicao = new JButton("Cancelar Edição");
        UIConfig.customizarBotaoPerigo(btnCancelarEdicao);
        btnCancelarEdicao.setEnabled(false);

        // volta o formulário para o modo de solicitação
        Runnable voltarParaSolicitacao = () -> {
            idCirurgiaEmEdicao = null;
            txtCpfPaciente.setText("");
            txtMatMedico.setText("");
            txtDataHora.setText("");
            txtTipoCirurgia.setText("");
            txtBolsas.setText("");
            chkEmergencia.setSelected(false);
            txtCpfPaciente.setEnabled(true);
            btnSolicitar.setText("Solicitar Cirurgia");
            btnCancelarEdicao.setEnabled(false);
        };

        btnSolicitar.addActionListener(e -> {
            try {
                int bolsas = Integer.parseInt(txtBolsas.getText().trim());
                String mensagem;
                if (idCirurgiaEmEdicao == null) {
                    hospitalService.solicitarCirurgia(
                            txtCpfPaciente.getText().trim(),
                            txtMatMedico.getText().trim(),
                            txtDataHora.getText().trim(),
                            txtTipoCirurgia.getText().trim(),
                            chkEmergencia.isSelected(),
                            bolsas
                    );
                    mensagem = "Cirurgia solicitada com sucesso.";
                } else {
                    // o paciente não muda
                    hospitalService.atualizarCirurgia(
                            idCirurgiaEmEdicao,
                            txtMatMedico.getText().trim(),
                            txtDataHora.getText().trim(),
                            txtTipoCirurgia.getText().trim(),
                            chkEmergencia.isSelected(),
                            bolsas
                    );
                    mensagem = "Cirurgia atualizada com sucesso.";
                }
                voltarParaSolicitacao.run();
                atualizarTabelaCirurgias();
                JOptionPane.showMessageDialog(this, mensagem);
            } catch (NumberFormatException nfe) {
                UIConfig.mostrarAviso(this,"Informe um número inteiro válido para bolsas de sangue.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this,ex.getMessage());
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                UIConfig.mostrarAviso(this, "Selecione uma cirurgia na tabela para editar.");
                return;
            }
            int idCirurgia = (int) modeloCirurgias.getValueAt(linha, 0);
            Cirurgia c = buscarCirurgiaPorId(idCirurgia);
            if (c == null) {
                UIConfig.mostrarAviso(this, "Cirurgia não encontrada.");
                return;
            }
            if ("Concluida".equals(c.getStatus()) || "Não autorizada".equals(c.getStatus()) || "Cancelada".equals(c.getStatus())) {
                UIConfig.mostrarAviso(this,"Cirurgia concluída, não autorizada ou cancelada não pode ser editada.");
                return;
            }
            
            idCirurgiaEmEdicao = idCirurgia;
            txtCpfPaciente.setText(c.getPaciente().getCpf());
            txtCpfPaciente.setEnabled(false);
            txtMatMedico.setText(c.getMedico().getMatricula());
            txtDataHora.setText(c.getDataHora());
            txtTipoCirurgia.setText(c.getTipoCirurgia());
            txtBolsas.setText(String.valueOf(c.getBolsasSangueNecessarias()));
            chkEmergencia.setSelected(c.isEmergencia());
            btnSolicitar.setText("Salvar Alterações");
            btnCancelarEdicao.setEnabled(true);
        });

        btnCancelarEdicao.addActionListener(e -> voltarParaSolicitacao.run());

        JPanel norte = new JPanel(new BorderLayout(8, 8));
        norte.setBackground(UITheme.COR_FUNDO);
        norte.add(form, BorderLayout.CENTER);
        norte.add(btnSolicitar, BorderLayout.SOUTH);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setBackground(UITheme.COR_FUNDO);
        acoes.add(btnEditar);
        acoes.add(btnCancelarEdicao);

        aba.add(norte, BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        aba.add(acoes, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAbaBancoSangue() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));

        JTextField txtCpfDoador = UIConfig.criarCampo();
        JTextField txtQtdBolsas = UIConfig.criarCampo();

        JPanel form = UIConfig.criarPainelCard(new GridLayout(2, 2, 10, 8));
        form.add(UIConfig.criarLabel("CPF do doador (paciente ou funcionário):"));
        form.add(txtCpfDoador);
        form.add(UIConfig.criarLabel("Quantidade de bolsas:"));
        form.add(txtQtdBolsas);

        JButton btnRegistrarDoacao = new JButton("Registrar Doação");
        UIConfig.customizarBotaoPrimario(btnRegistrarDoacao, 180);
        btnRegistrarDoacao.addActionListener(e -> {
            try {
                String cpf = txtCpfDoador.getText().trim();
                int qtd = Integer.parseInt(txtQtdBolsas.getText().trim());
                Pessoa doador = hospitalService.buscarPessoaPorCpf(cpf);
                if (doador == null) {
                    UIConfig.mostrarAviso(this,"Doador não encontrado pelo CPF informado.");
                    return;
                }
                hospitalService.registrarDoacao(doador, qtd);
                txtCpfDoador.setText("");
                txtQtdBolsas.setText("");
                atualizarTabelaSangue();
                JOptionPane.showMessageDialog(this, "Doação registrada com sucesso.");
            } catch (NumberFormatException nfe) {
                UIConfig.mostrarAviso(this,"Informe uma quantidade válida de bolsas.");
            } catch (Exception ex) {
                UIConfig.mostrarErro(this, ex.getMessage());
            }
        });
        JPanel norte = new JPanel(new BorderLayout(8, 8));
        norte.setBackground(UITheme.COR_FUNDO);
        norte.add(form, BorderLayout.CENTER);
        norte.add(btnRegistrarDoacao, BorderLayout.SOUTH);

        JTable tabela = new JTable(modeloSangue);
        UIConfig.customizarTabela(tabela);

        aba.add(norte, BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return aba;
    }

    // MÉTODOS AUXILIARES

    private Consulta buscarConsultaPorId(int id) {
        for (Consulta c : hospitalService.listarConsultas()) {
            if (c != null && c.getIdConsulta() == id) {
                return c;
            }
        }
        return null;
    }

    private Cirurgia buscarCirurgiaPorId(int id) {
        for (Cirurgia c : hospitalService.listarCirurgias()) {
            if (c != null && c.getIdCirurgia() == id) {
                return c;
            }
        }
        return null;
    }

    // seleciona o valor no combo; se ele não estiver na lista, adiciona (evita trocar o dado sem querer)
    private void selecionarNoCombo(JComboBox<String> combo, String valor) {
        if (valor == null) {
            return;
        }
        String procurado = valor.trim().toUpperCase();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equals(procurado)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.addItem(procurado);
        combo.setSelectedItem(procurado);
    }

    private void atualizarTodasTabelas() {
        atualizarTabelaPacientes();
        atualizarTabelaConsultas();
        atualizarTabelaCirurgias();
        atualizarTabelaSangue();
    }

    private void atualizarTabelaPacientes() {
        modeloPacientes.setRowCount(0);
        for (Paciente p : hospitalService.listarPacientes()) {
            if (p != null) {
                modeloPacientes.addRow(new Object[]{
                        p.getNome(),
                        p.getCpf(),
                        p.getDataNascimento(),
                        p.getTelefone(),
                        p.getTipoSanguineo(),
                        p.getConvenio()
                });
            }
        }
    }

    private void atualizarTabelaConsultas() {
        modeloConsultas.setRowCount(0);
        List<Consulta> consultasList = hospitalService.listarConsultas();
        UIConfig.ordenarPorPrioridade(consultasList, Consulta::getStatus);
        for (Consulta c : consultasList) {
            if (c != null) {
                String cpfPac = c.getPaciente() != null ? c.getPaciente().getCpf() : "";
                String nomePac = c.getPaciente() != null ? c.getPaciente().getNome() : "";
                String matMed = c.getMedico() != null ? c.getMedico().getMatricula() : "";
                String nomeMed = c.getMedico() != null ? c.getMedico().getNome() : "";
                modeloConsultas.addRow(new Object[]{
                        c.getIdConsulta(),
                        c.getDataHora(),
                        cpfPac,
                        nomePac,
                        matMed,
                        nomeMed,
                        c.getStatus()
                });
            }
        }
    }

    private void atualizarTabelaCirurgias() {
        modeloCirurgias.setRowCount(0);
        List<Cirurgia> cirurgiaList = hospitalService.listarCirurgias();
        UIConfig.ordenarPorPrioridade(cirurgiaList, Cirurgia::getStatus);
        for (Cirurgia cir : cirurgiaList) {
            if (cir != null) {
                String nomePac = cir.getPaciente() != null ? cir.getPaciente().getNome() : "";
                String nomeMed = cir.getMedico() != null ? cir.getMedico().getNome() : "";
                modeloCirurgias.addRow(new Object[]{
                        cir.getIdCirurgia(),
                        cir.getDataHora(),
                        nomePac,
                        nomeMed,
                        cir.getTipoCirurgia(),
                        cir.isEmergencia() ? "Sim" : "Não",
                        cir.getBolsasSangueNecessarias(),
                        cir.getStatus()
                });
            }
        }
    }

    private void atualizarTabelaSangue() {
        modeloSangue.setRowCount(0);
        Map<String, Integer> estoque = hospitalService.consultarEstoqueDeSangue();
        if (estoque != null) {
            for (Map.Entry<String, Integer> entry : estoque.entrySet()) {
                modeloSangue.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        }
    }

}
