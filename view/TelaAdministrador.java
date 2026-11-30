package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import model.Administrador;
import model.Funcionario;
import model.Medico;
import model.Recepcionista;
import service.HospitalService;

public class TelaAdministrador extends JFrame {

    private static final String[] TIPOS_SANGUINEOS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private static final String[] TIPOS_FUNCIONARIO = {"Médico", "Recepcionista", "Administrador"};
    private static final String[] NIVEIS_ACESSO = {"1", "2"};

    private final HospitalService service;
    private final Administrador usuarioLogado;

    //Funcionários
    private DefaultTableModel modeloTabela;

    //Cadastrar
    private JTextField campoNome, campoCpf, campoDataNasc, campoTelefone, campoMatricula, campoLogin;
    private JPasswordField campoSenha;
    private JComboBox<String> comboTipoSang, comboTipoFunc, comboNivelCadastro;
    private JTextField campoCrm, campoEspecialidade, campoTurno;
    private JPanel painelEspecifico;

    //Editar
    private JTextField campoBuscaEditar;
    private Funcionario funcionarioEmEdicao;
    private JLabel editIdentificacao;
    private JTextField editNome, editTelefone, editLogin, editEspecialidade, editTurno;
    private JComboBox<String> editTipoSang, editNivel;
    private JPanel editPainelEspecifico;
    private JButton botaoSalvar;

    //Remover
    private JTextField campoBuscaRemover;
    private Funcionario funcionarioParaRemover;
    private JLabel remTipo, remMatricula, remCpf, remNome, remTelefone, remLogin;
    private JButton botaoRemover;

    public TelaAdministrador(HospitalService service, Administrador usuarioLogado) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;

        setTitle("Administração");
        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(criarCabecalho(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Funcionários", criarAbaFuncionarios());
        abas.addTab("Cadastrar Novo Funcionário", criarAbaCadastro());
        abas.addTab("Editar Funcionário", criarAbaEdicao());
        // somente administradores com nível de acesso 2 removem funcionários
        if (usuarioLogado.getNivelAcesso() > 1) {
            abas.addTab("Remover Funcionário", criarAbaRemocao());
        }
        // ao voltar para a aba "Funcionários", a tabela é atualizada
        abas.addChangeListener(e -> {
            if (abas.getSelectedIndex() == 0) {
                carregarTabela();
            }
        });
        add(abas, BorderLayout.CENTER);

        carregarTabela();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8),
                BorderFactory.createEtchedBorder()));

        JLabel icone = new JLabel(UIManager.getIcon("FileView.computerIcon"));
        icone.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JLabel labelNome = new JLabel(usuarioLogado.getNome());
        labelNome.setFont(labelNome.getFont().deriveFont(Font.BOLD, 15f));
        JLabel labelDetalhes = new JLabel("Matrícula: " + usuarioLogado.getMatricula()
                + "  |  Nível de acesso: " + usuarioLogado.getNivelAcesso());

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(labelNome);
        textos.add(labelDetalhes);

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        esquerda.add(icone);
        esquerda.add(textos);

        JButton botaoSair = new JButton("Sair");
        botaoSair.addActionListener(e -> {
            dispose();
            new TelaLogin(service).setVisible(true);
        });
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        direita.add(botaoSair);

        painel.add(esquerda, BorderLayout.WEST);
        painel.add(direita, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarAbaFuncionarios() {
        String[] colunas = {"Tipo", "Matrícula", "CPF", "Nome", "Telefone", "Tipo Sang.", "Login"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        JTable tabela = new JTable(modeloTabela);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Funcionario f : service.listarFuncionarios()) {
            modeloTabela.addRow(new Object[]{
                    nomeDoTipo(f),
                    f.getMatricula(),
                    f.getCpf(),
                    f.getNome(),
                    f.getTelefone(),
                    f.getTipoSanguineo(),
                    f.getLogin()
            });
        }
    }

    private JPanel criarAbaCadastro() {
        campoNome = new JTextField();
        campoCpf = new JTextField();
        campoDataNasc = new JTextField();
        campoTelefone = new JTextField();
        campoMatricula = new JTextField();
        campoLogin = new JTextField();
        campoSenha = new JPasswordField();
        comboTipoSang = new JComboBox<>(TIPOS_SANGUINEOS);
        comboTipoFunc = new JComboBox<>(TIPOS_FUNCIONARIO);
        campoCrm = new JTextField();
        campoEspecialidade = new JTextField();
        campoTurno = new JTextField();
        comboNivelCadastro = new JComboBox<>(NIVEIS_ACESSO);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(formulario, "Nome:", campoNome);
        adicionarLinha(formulario, "CPF:", campoCpf);
        adicionarLinha(formulario, "Data de Nascimento:", campoDataNasc);
        adicionarLinha(formulario, "Telefone:", campoTelefone);
        adicionarLinha(formulario, "Tipo Sanguíneo:", comboTipoSang);
        adicionarLinha(formulario, "Matrícula:", campoMatricula);
        adicionarLinha(formulario, "Login:", campoLogin);
        adicionarLinha(formulario, "Senha:", campoSenha);
        adicionarLinha(formulario, "Tipo de Funcionário:", comboTipoFunc);

        // campos específicos de cada tipo: só o do tipo escolhido aparece
        JPanel cardMedico = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardMedico, "CRM:", campoCrm);
        adicionarLinha(cardMedico, "Especialidade:", campoEspecialidade);

        JPanel cardRecepcionista = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardRecepcionista, "Turno:", campoTurno);

        JPanel cardAdministrador = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardAdministrador, "Nível de Acesso:", comboNivelCadastro);

        painelEspecifico = new JPanel(new CardLayout());
        painelEspecifico.add(noTopo(cardMedico), "Médico");
        painelEspecifico.add(noTopo(cardRecepcionista), "Recepcionista");
        painelEspecifico.add(noTopo(cardAdministrador), "Administrador");

        comboTipoFunc.addActionListener(e ->
                mostrarCard(painelEspecifico, (String) comboTipoFunc.getSelectedItem()));

        JPanel conteudo = new JPanel(new BorderLayout(0, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(painelEspecifico, BorderLayout.CENTER);

        JScrollPane rolagem = new JScrollPane(conteudo);
        rolagem.setBorder(BorderFactory.createTitledBorder("Dados do novo funcionário"));

        JButton botaoCadastrar = new JButton("Cadastrar");
        botaoCadastrar.addActionListener(e -> cadastrar());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(botaoCadastrar);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void cadastrar() {
        String nome = campoNome.getText().trim();
        String cpf = campoCpf.getText().trim();
        String dataNasc = campoDataNasc.getText().trim();
        String telefone = campoTelefone.getText().trim();
        String tipoSang = (String) comboTipoSang.getSelectedItem();
        String matricula = campoMatricula.getText().trim();
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());
        String tipoFunc = (String) comboTipoFunc.getSelectedItem();
        String crm = campoCrm.getText().trim();
        String especialidade = campoEspecialidade.getText().trim();
        String turno = campoTurno.getText().trim();

        if (nome.isEmpty() || cpf.isEmpty() || dataNasc.isEmpty() || telefone.isEmpty()
                || matricula.isEmpty() || login.isEmpty() || senha.isBlank()) {
            mostrarErro("Preencha todos os campos.");
            return;
        }
        if (temCaractereInvalido(nome, cpf, dataNasc, telefone, matricula, login, senha,
                crm, especialidade, turno)) {
            mostrarErro("Não use ; nem | nos campos.");
            return;
        }
        // o service não confere duplicidade de funcionários, então conferimos aqui
        for (Funcionario f : service.listarFuncionarios()) {
            if (matricula.equals(f.getMatricula()) || cpf.equals(f.getCpf()) || login.equals(f.getLogin())) {
                mostrarErro("Matrícula, CPF ou login já cadastrado.");
                return;
            }
        }

        try {
            switch (tipoFunc) {
                case "Médico":
                    if (crm.isEmpty() || especialidade.isEmpty()) {
                        mostrarErro("Preencha o CRM e a especialidade.");
                        return;
                    }
                    service.cadastrarMedico(nome, cpf, dataNasc, telefone, tipoSang,
                            matricula, login, senha, crm, especialidade);
                    break;

                case "Recepcionista":
                    if (turno.isEmpty()) {
                        mostrarErro("Preencha o turno.");
                        return;
                    }
                    service.cadastrarRecepcionista(nome, cpf, dataNasc, telefone, tipoSang,
                            matricula, login, senha, turno);
                    break;

                default: // Administrador
                    int nivel = Integer.parseInt((String) comboNivelCadastro.getSelectedItem());
                    service.cadastrarAdministrador(nome, cpf, dataNasc, telefone, tipoSang,
                            matricula, login, senha, nivel);
            }
            JOptionPane.showMessageDialog(this, "Funcionário cadastrado.");
            limparCadastro();
            carregarTabela();
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void limparCadastro() {
        campoNome.setText("");
        campoCpf.setText("");
        campoDataNasc.setText("");
        campoTelefone.setText("");
        campoMatricula.setText("");
        campoLogin.setText("");
        campoSenha.setText("");
        campoCrm.setText("");
        campoEspecialidade.setText("");
        campoTurno.setText("");
        comboTipoSang.setSelectedIndex(0);
        comboTipoFunc.setSelectedIndex(0);
        comboNivelCadastro.setSelectedIndex(0);
    }

    private JPanel criarAbaEdicao() {
        campoBuscaEditar = new JTextField(25);
        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(e -> buscarParaEdicao());
        campoBuscaEditar.addActionListener(e -> buscarParaEdicao());

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.setBorder(BorderFactory.createEtchedBorder());
        busca.add(new JLabel("Buscar funcionário por matrícula / CPF:"));
        busca.add(campoBuscaEditar);
        busca.add(botaoBuscar);

        editIdentificacao = new JLabel(" ");
        editNome = new JTextField();
        editTelefone = new JTextField();
        editLogin = new JTextField();
        editTipoSang = new JComboBox<>(TIPOS_SANGUINEOS);
        editEspecialidade = new JTextField();
        editTurno = new JTextField();
        editNivel = new JComboBox<>(NIVEIS_ACESSO);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(formulario, "Funcionário:", editIdentificacao);
        adicionarLinha(formulario, "Nome:", editNome);
        adicionarLinha(formulario, "Telefone:", editTelefone);
        adicionarLinha(formulario, "Tipo Sanguíneo:", editTipoSang);
        adicionarLinha(formulario, "Login:", editLogin);

        JPanel cardMedico = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardMedico, "Especialidade:", editEspecialidade);
        JPanel cardRecepcionista = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardRecepcionista, "Turno:", editTurno);
        JPanel cardAdministrador = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(cardAdministrador, "Nível de Acesso:", editNivel);

        editPainelEspecifico = new JPanel(new CardLayout());
        editPainelEspecifico.add(new JPanel(), "Nenhum");
        editPainelEspecifico.add(noTopo(cardMedico), "Médico");
        editPainelEspecifico.add(noTopo(cardRecepcionista), "Recepcionista");
        editPainelEspecifico.add(noTopo(cardAdministrador), "Administrador");

        JPanel dados = new JPanel(new BorderLayout(0, 10));
        dados.setBorder(BorderFactory.createTitledBorder("Dados Editáveis"));
        dados.add(formulario, BorderLayout.NORTH);
        dados.add(editPainelEspecifico, BorderLayout.CENTER);

        botaoSalvar = new JButton("Salvar");
        botaoSalvar.addActionListener(e -> salvarEdicao());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(botaoSalvar);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(busca, BorderLayout.NORTH);
        painel.add(dados, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);

        limparEdicao(); // estado inicial: campos desabilitados até buscar
        return painel;
    }

    private void buscarParaEdicao() {
        String texto = campoBuscaEditar.getText().trim();
        if (texto.isEmpty()) {
            mostrarErro("Informe a matrícula ou o CPF.");
            return;
        }
        Funcionario f = buscarFuncionario(texto);
        if (f == null) {
            limparEdicao();
            mostrarErro("Funcionário não encontrado.");
            return;
        }

        funcionarioEmEdicao = f;
        editIdentificacao.setText(nomeDoTipo(f) + " - Matrícula " + f.getMatricula() + " - CPF " + f.getCpf());
        editNome.setText(f.getNome());
        editTelefone.setText(f.getTelefone());
        editLogin.setText(f.getLogin());
        selecionarNoCombo(editTipoSang, f.getTipoSanguineo());

        if (f instanceof Medico) {
            editEspecialidade.setText(((Medico) f).getEspecialidade());
            mostrarCard(editPainelEspecifico, "Médico");
        } else if (f instanceof Recepcionista) {
            editTurno.setText(((Recepcionista) f).getTurno());
            mostrarCard(editPainelEspecifico, "Recepcionista");
        } else if (f instanceof Administrador) {
            selecionarNoCombo(editNivel, String.valueOf(((Administrador) f).getNivelAcesso()));
            mostrarCard(editPainelEspecifico, "Administrador");
        }
        habilitarEdicao(true);
    }

    private void salvarEdicao() {
        if (funcionarioEmEdicao == null) {
            return;
        }
        String nome = editNome.getText().trim();
        String telefone = editTelefone.getText().trim();
        String login = editLogin.getText().trim();
        String tipoSang = (String) editTipoSang.getSelectedItem();

        String especialidade = null;
        String turno = null;
        Integer nivelAcesso = null;

        if (funcionarioEmEdicao instanceof Medico) {
            especialidade = editEspecialidade.getText().trim();
        } else if (funcionarioEmEdicao instanceof Recepcionista) {
            turno = editTurno.getText().trim();
        } else if (funcionarioEmEdicao instanceof Administrador) {
            nivelAcesso = Integer.valueOf((String) editNivel.getSelectedItem());
        }

        if (nome.isEmpty() || telefone.isEmpty() || login.isEmpty()
                || (funcionarioEmEdicao instanceof Medico && especialidade.isEmpty())
                || (funcionarioEmEdicao instanceof Recepcionista && turno.isEmpty())) {
            mostrarErro("Preencha todos os campos.");
            return;
        }
        if (temCaractereInvalido(nome, telefone, login, especialidade, turno)) {
            mostrarErro("Não use ; nem | nos campos.");
            return;
        }
        for (Funcionario outro : service.listarFuncionarios()) {
            if (outro != funcionarioEmEdicao && login.equals(outro.getLogin())) {
                mostrarErro("Esse login já é usado por outro funcionário.");
                return;
            }
        }

        try {
            // senha e crm não são alterados por esta tela (o service os ignora)
            service.atualizarFuncionario(funcionarioEmEdicao.getMatricula(), nome, telefone, tipoSang,
                    login, null, null, especialidade, turno, nivelAcesso);
            JOptionPane.showMessageDialog(this, "Dados atualizados.");
            limparEdicao();
            carregarTabela();
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void limparEdicao() {
        funcionarioEmEdicao = null;
        campoBuscaEditar.setText("");
        editIdentificacao.setText(" ");
        editNome.setText("");
        editTelefone.setText("");
        editLogin.setText("");
        editEspecialidade.setText("");
        editTurno.setText("");
        editTipoSang.setSelectedIndex(0);
        editNivel.setSelectedIndex(0);
        mostrarCard(editPainelEspecifico, "Nenhum");
        habilitarEdicao(false);
    }

    private void habilitarEdicao(boolean habilitado) {
        editNome.setEnabled(habilitado);
        editTelefone.setEnabled(habilitado);
        editLogin.setEnabled(habilitado);
        editTipoSang.setEnabled(habilitado);
        editEspecialidade.setEnabled(habilitado);
        editTurno.setEnabled(habilitado);
        editNivel.setEnabled(habilitado);
        botaoSalvar.setEnabled(habilitado);
    }

    private JPanel criarAbaRemocao() {
        campoBuscaRemover = new JTextField(25);
        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(e -> buscarParaRemocao());
        campoBuscaRemover.addActionListener(e -> buscarParaRemocao());

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.setBorder(BorderFactory.createEtchedBorder());
        busca.add(new JLabel("Buscar funcionário por matrícula / CPF:"));
        busca.add(campoBuscaRemover);
        busca.add(botaoBuscar);

        remTipo = new JLabel(" ");
        remMatricula = new JLabel(" ");
        remCpf = new JLabel(" ");
        remNome = new JLabel(" ");
        remTelefone = new JLabel(" ");
        remLogin = new JLabel(" ");

        JPanel dados = new JPanel(new GridLayout(0, 2, 10, 8));
        adicionarLinha(dados, "Tipo:", remTipo);
        adicionarLinha(dados, "Matrícula:", remMatricula);
        adicionarLinha(dados, "CPF:", remCpf);
        adicionarLinha(dados, "Nome:", remNome);
        adicionarLinha(dados, "Telefone:", remTelefone);
        adicionarLinha(dados, "Login:", remLogin);

        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBorder(BorderFactory.createTitledBorder("Funcionário encontrado"));
        moldura.add(dados, BorderLayout.NORTH);

        botaoRemover = new JButton("Remover");
        botaoRemover.addActionListener(e -> removerFuncionario());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(botaoRemover);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(busca, BorderLayout.NORTH);
        painel.add(moldura, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);

        limparRemocao();
        return painel;
    }

    private void buscarParaRemocao() {
        String texto = campoBuscaRemover.getText().trim();
        if (texto.isEmpty()) {
            mostrarErro("Informe a matrícula ou o CPF.");
            return;
        }
        Funcionario f = buscarFuncionario(texto);
        if (f == null) {
            limparRemocao();
            mostrarErro("Funcionário não encontrado.");
            return;
        }

        funcionarioParaRemover = f;
        remTipo.setText(nomeDoTipo(f));
        remMatricula.setText(f.getMatricula());
        remCpf.setText(f.getCpf());
        remNome.setText(f.getNome());
        remTelefone.setText(f.getTelefone());
        remLogin.setText(f.getLogin());
        botaoRemover.setEnabled(true);
    }

    private void removerFuncionario() {
        if (funcionarioParaRemover == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Remover " + funcionarioParaRemover.getNome()
                        + " (matrícula " + funcionarioParaRemover.getMatricula() + ")?",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.removerFuncionario(funcionarioParaRemover.getMatricula(), usuarioLogado);
            JOptionPane.showMessageDialog(this, "Funcionário removido.");
            limparRemocao();
            carregarTabela();
        } catch (SecurityException | IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void limparRemocao() {
        funcionarioParaRemover = null;
        campoBuscaRemover.setText("");
        remTipo.setText(" ");
        remMatricula.setText(" ");
        remCpf.setText(" ");
        remNome.setText(" ");
        remTelefone.setText(" ");
        remLogin.setText(" ");
        botaoRemover.setEnabled(false);
    }

    //Procura o funcionário pela matrícula ou pelo CPF
    private Funcionario buscarFuncionario(String texto) {
        for (Funcionario f : service.listarFuncionarios()) {
            if (texto.equals(f.getMatricula()) || texto.equals(f.getCpf())) {
                return f;
            }
        }
        return null;
    }

    private String nomeDoTipo(Funcionario f) {
        if (f instanceof Medico) {
            return "Médico";
        } else if (f instanceof Recepcionista) {
            return "Recepcionista";
        } else if (f instanceof Administrador) {
            return "Administrador";
        }
        return "Funcionário";
    }

    // Os textos gravados em arquivo não podem ter ";" nem "|" (são separadores)
    private boolean temCaractereInvalido(String... textos) {
        for (String texto : textos) {
            if (texto != null && (texto.contains(";") || texto.contains("|"))) {
                return true;
            }
        }
        return false;
    }

    // Seleciona o valor, se ele não estiver na lista, adiciona (evita trocar o dado sem querer)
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

    private void adicionarLinha(JPanel painel, String rotulo, JComponent campo) {
        painel.add(new JLabel(rotulo));
        painel.add(campo);
    }

    //Evita que o painel estique para preencher a altura toda
    private JPanel noTopo(JPanel painel) {
        JPanel envolvente = new JPanel(new BorderLayout());
        envolvente.add(painel, BorderLayout.NORTH);
        return envolvente;
    }

    private void mostrarCard(JPanel painel, String nome) {
        ((CardLayout) painel.getLayout()).show(painel, nome);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}