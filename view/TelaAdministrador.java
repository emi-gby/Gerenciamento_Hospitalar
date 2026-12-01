package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Administrador;
import model.Funcionario;
import model.Medico;
import model.Recepcionista;
import service.HospitalService;
import ui.UIConfig;
import ui.UITheme;

public class TelaAdministrador extends JFrame {

    private static final String[] TIPOS_SANGUINEOS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private static final String[] TIPOS_FUNCIONARIO = {"Médico", "Recepcionista", "Administrador"};
    private static final String[] NIVEIS_ACESSO = {"1", "2"};

    // largura de todos os botões verdes e do rótulo dos formulários (ajuste aqui)
    private static final int LARGURA_BOTAO = 180;
    private static final int LARGURA_ROTULO = 180;

    private static final String TEXTO_SEM_FUNCIONARIO = "Nenhum funcionário carregado.";

    private final HospitalService service;
    private final Administrador usuarioLogado;

    // Funcionários
    private DefaultTableModel modeloTabela;

    // Cadastro
    private JTextField campoNome, campoCpf, campoDataNasc;
    private JTextField campoTelefone, campoMatricula, campoLogin;
    private JPasswordField campoSenha;
    private JComboBox<String> comboTipoSang, comboTipoFunc, comboNivelCadastro;
    private JTextField campoCrm, campoEspecialidade, campoTurno;
    private JPanel painelEspecifico;

    // Edição
    private JTextField campoBuscaEditar;
    private Funcionario funcionarioEmEdicao;
    private JLabel editIdentificacao; // linha de status da busca
    private JTextField editNome, editTelefone, editLogin;
    private JPasswordField editSenha;
    private JTextField editCrm, editEspecialidade, editTurno;
    private JComboBox<String> editTipoSang, editNivel;
    private JPanel editPainelEspecifico;
    private JButton botaoSalvar;

    // Remoção
    private JTextField campoBuscaRemover;
    private Funcionario funcionarioParaRemover;
    private JLabel remStatus; // linha de status da busca
    private JLabel remTipo, remMatricula, remCpf;
    private JLabel remNome, remTelefone, remLogin;
    private JButton botaoRemover;

    public TelaAdministrador(HospitalService service, Administrador usuarioLogado) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;

        configurarJanela();
        montarLayout();
        carregarTabela();
    }

    private void configurarJanela() {
        UIConfig.configurarJanela(this, "Sistema Hospitalar - Administração",
                UITheme.TELA_PADRAO_WIDTH, UITheme.TELA_PADRAO_HEIGHT);
    }

    private void montarLayout() {
        JPanel frame = new JPanel(new BorderLayout(12, 12));
        frame.setBackground(UITheme.COR_FUNDO);
        frame.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        frame.add(UIConfig.criarHeader(this, usuarioLogado, service), BorderLayout.NORTH);

        // ABAS
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font(UITheme.LABEL_FONTE, Font.BOLD, 13));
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

        frame.add(abas, BorderLayout.CENTER);
        setContentPane(frame);
    }

    // CRIAR ABAS
    private JPanel criarAbaFuncionarios() {
        JPanel aba = criarPainelAba();

        String[] colunas = {"Tipo", "Matrícula", "CPF", "Nome", "Telefone", "Tipo Sang.", "Login"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        JTable tabela = new JTable(modeloTabela);
        UIConfig.customizarTabela(tabela);

        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return aba;
    }

    private void carregarTabela() {
        if (modeloTabela == null) {
            return;
        }
        modeloTabela.setRowCount(0);
        for (Funcionario f : service.listarFuncionarios()) {
            if (f != null) {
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
    }

    private JPanel criarAbaCadastro() {
        JPanel aba = criarPainelAba();

        campoNome = UIConfig.criarCampo();
        campoCpf = UIConfig.criarCampo();
        campoDataNasc = UIConfig.criarCampo();
        campoTelefone = UIConfig.criarCampo();
        campoMatricula = UIConfig.criarCampo();
        campoLogin = UIConfig.criarCampo();
        campoSenha = criarCampoSenha();
        comboTipoSang = new JComboBox<>(TIPOS_SANGUINEOS);
        UIConfig.customizarCombo(comboTipoSang);
        comboTipoFunc = new JComboBox<>(TIPOS_FUNCIONARIO);
        UIConfig.customizarCombo(comboTipoFunc);
        campoCrm = UIConfig.criarCampo();
        campoEspecialidade = UIConfig.criarCampo();
        campoTurno = UIConfig.criarCampo();
        comboNivelCadastro = new JComboBox<>(NIVEIS_ACESSO);
        UIConfig.customizarCombo(comboNivelCadastro);

        JPanel formulario = UIConfig.criarPainelCard(new GridBagLayout());
        adicionarLinhaForm(formulario, 0, "Nome completo:", campoNome, null);
        adicionarLinhaForm(formulario, 1, "CPF:", campoCpf, null);
        adicionarLinhaForm(formulario, 2, "Data de nascimento:", campoDataNasc, null);
        adicionarLinhaForm(formulario, 3, "Telefone:", campoTelefone, null);
        adicionarLinhaForm(formulario, 4, "Tipo sanguíneo:", comboTipoSang, null);
        adicionarLinhaForm(formulario, 5, "Matrícula:", campoMatricula, null);
        adicionarLinhaForm(formulario, 6, "Login:", campoLogin, null);
        adicionarLinhaForm(formulario, 7, "Senha:", campoSenha, null);
        adicionarLinhaForm(formulario, 8, "Tipo de funcionário:", comboTipoFunc, null);

        // campos específicos: só os do tipo escolhido aparecem
        painelEspecifico = new JPanel(new CardLayout());
        painelEspecifico.setOpaque(false);
        painelEspecifico.add(criarLinhasEspecificas(
                new String[]{"CRM:", "Especialidade:"},
                new JComponent[]{campoCrm, campoEspecialidade}), "Médico");
        painelEspecifico.add(criarLinhasEspecificas(
                new String[]{"Turno:"},
                new JComponent[]{campoTurno}), "Recepcionista");
        painelEspecifico.add(criarLinhasEspecificas(
                new String[]{"Nível de acesso:"},
                new JComponent[]{comboNivelCadastro}), "Administrador");

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 9;
        g.gridwidth = 3;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(painelEspecifico, g);

        comboTipoFunc.addActionListener(e ->
                mostrarCard(painelEspecifico, (String) comboTipoFunc.getSelectedItem()));

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(UITheme.COR_FUNDO);
        conteudo.add(formulario, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(conteudo);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(UITheme.COR_FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        JButton botaoCadastrar = new JButton("Cadastrar Funcionário");
        UIConfig.customizarBotaoPrimario(botaoCadastrar, LARGURA_BOTAO);
        botaoCadastrar.addActionListener(e -> cadastrar());

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(UITheme.COR_FUNDO);
        rodape.add(botaoCadastrar);

        aba.add(rolagem, BorderLayout.CENTER);
        aba.add(rodape, BorderLayout.SOUTH);
        return aba;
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
            mostrarAviso("Preencha todos os campos.");
            return;
        }
        if (temCaractereInvalido(nome, cpf, dataNasc, telefone, matricula, login, senha,
                crm, especialidade, turno)) {
            mostrarAviso("Não use ; nem | nos campos.");
            return;
        }
        // o service não confere duplicidade de funcionários, então conferimos aqui
        for (Funcionario f : service.listarFuncionarios()) {
            if (f != null && (matricula.equals(f.getMatricula()) || cpf.equals(f.getCpf())
                    || login.equals(f.getLogin()))) {
                mostrarAviso("Matrícula, CPF ou login já cadastrado.");
                return;
            }
        }

        try {
            switch (tipoFunc) {
                case "Médico":
                    if (crm.isEmpty() || especialidade.isEmpty()) {
                        mostrarAviso("Preencha o CRM e a especialidade.");
                        return;
                    }
                    service.cadastrarMedico(nome, cpf, dataNasc, telefone, tipoSang,
                            matricula, login, senha, crm, especialidade);
                    break;

                case "Recepcionista":
                    if (turno.isEmpty()) {
                        mostrarAviso("Preencha o turno.");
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
            limparCadastro();
            carregarTabela();
            JOptionPane.showMessageDialog(this, "Funcionário cadastrado com sucesso.");
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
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
        JPanel aba = criarPainelAba();

        campoBuscaEditar = UIConfig.criarCampo();
        JButton botaoBuscar = new JButton("Buscar Funcionário");
        UIConfig.customizarBotaoPrimario(botaoBuscar, LARGURA_BOTAO);
        botaoBuscar.addActionListener(e -> buscarParaEdicao());
        campoBuscaEditar.addActionListener(e -> buscarParaEdicao());

        editIdentificacao = criarValor();
        JPanel busca = criarPainelBusca(campoBuscaEditar, botaoBuscar, editIdentificacao);

        editNome = UIConfig.criarCampo();
        editTelefone = UIConfig.criarCampo();
        editLogin = UIConfig.criarCampo();
        editSenha = criarCampoSenha();
        editTipoSang = new JComboBox<>(TIPOS_SANGUINEOS);
        UIConfig.customizarCombo(editTipoSang);
        editCrm = UIConfig.criarCampo();
        editEspecialidade = UIConfig.criarCampo();
        editTurno = UIConfig.criarCampo();
        editNivel = new JComboBox<>(NIVEIS_ACESSO);
        UIConfig.customizarCombo(editNivel);

        botaoSalvar = new JButton("Salvar Alterações");
        UIConfig.customizarBotaoPrimario(botaoSalvar, LARGURA_BOTAO);
        botaoSalvar.addActionListener(e -> salvarEdicao());

        JPanel formulario = UIConfig.criarPainelCard(new GridBagLayout());
        adicionarLinhaForm(formulario, 0, "Nome completo:", editNome, null);
        adicionarLinhaForm(formulario, 1, "Telefone:", editTelefone, null);
        adicionarLinhaForm(formulario, 2, "Tipo sanguíneo:", editTipoSang, null);
        adicionarLinhaForm(formulario, 3, "Login:", editLogin, null);
        adicionarLinhaForm(formulario, 4, "Nova senha:", editSenha, null);

        // campos específicos (conforme o tipo do funcionário)
        editPainelEspecifico = new JPanel(new CardLayout());
        editPainelEspecifico.setOpaque(false);
        JPanel vazio = new JPanel();
        vazio.setOpaque(false);
        editPainelEspecifico.add(vazio, "Nenhum");
        editPainelEspecifico.add(criarLinhasEspecificas(
                new String[]{"CRM:", "Especialidade:"},
                new JComponent[]{editCrm, editEspecialidade}), "Médico");
        editPainelEspecifico.add(criarLinhasEspecificas(
                new String[]{"Turno:"}, new JComponent[]{editTurno}), "Recepcionista");
        editPainelEspecifico.add(criarLinhasEspecificas(
                new String[]{"Nível de acesso:"}, new JComponent[]{editNivel}), "Administrador");

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 5;
        g.gridwidth = 3;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(editPainelEspecifico, g);

        // formulário dentro do scroll, igual ao cadastro
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(UITheme.COR_FUNDO);
        conteudo.add(formulario, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(conteudo);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(UITheme.COR_FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        //caso queira que apareça a barra mesmo n sobrando conteúdo (achei melhor deixar sem):
        //rolagem.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        // busca fixa no topo, o scroll fica no meio
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(UITheme.COR_FUNDO);
        centro.add(busca, BorderLayout.NORTH);
        centro.add(rolagem, BorderLayout.CENTER);

        // botão fixo embaixo, à direita
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(UITheme.COR_FUNDO);
        rodape.add(botaoSalvar);

        aba.add(centro, BorderLayout.CENTER);
        aba.add(rodape, BorderLayout.SOUTH);

        limparEdicao(); // estado inicial: campos desabilitados até buscar
        return aba;
    }

    private void buscarParaEdicao() {
        String texto = campoBuscaEditar.getText().trim();
        if (texto.isEmpty()) {
            mostrarAviso("Informe a matrícula ou o CPF.");
            return;
        }
        Funcionario f = buscarFuncionario(texto);
        if (f == null) {
            limparEdicao();
            mostrarAviso("Funcionário não encontrado.");
            return;
        }

        funcionarioEmEdicao = f;
        editIdentificacao.setText(descricaoDoFuncionario(f));
        editNome.setText(f.getNome());
        editTelefone.setText(f.getTelefone());
        editLogin.setText(f.getLogin());
        editSenha.setText(""); // a senha atual não é exibida; em branco = manter
        selecionarNoCombo(editTipoSang, f.getTipoSanguineo());

        if (f instanceof Medico) {
            Medico m = (Medico) f;
            editCrm.setText(m.getCrm());
            editEspecialidade.setText(m.getEspecialidade());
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
        String novaSenha = new String(editSenha.getPassword());
        // senha em branco = manter a atual
        String senha = novaSenha.isBlank() ? null : novaSenha;

        // campos que não se aplicam ao tipo do funcionário seguem null;
        // o service ignora valores null (e senha null = manter a atual)
        String crm = null;
        String especialidade = null;
        String turno = null;
        Integer nivelAcesso = null;

        if (funcionarioEmEdicao instanceof Medico) {
            crm = editCrm.getText().trim();
            especialidade = editEspecialidade.getText().trim();
        } else if (funcionarioEmEdicao instanceof Recepcionista) {
            turno = editTurno.getText().trim();
        } else if (funcionarioEmEdicao instanceof Administrador) {
            nivelAcesso = Integer.valueOf((String) editNivel.getSelectedItem());
        }

        if (nome.isEmpty() || telefone.isEmpty() || login.isEmpty()
                || (funcionarioEmEdicao instanceof Medico && (crm.isEmpty() || especialidade.isEmpty()))
                || (funcionarioEmEdicao instanceof Recepcionista && turno.isEmpty())) {
            mostrarAviso("Preencha todos os campos.");
            return;
        }
        if (temCaractereInvalido(nome, telefone, login, senha, crm, especialidade, turno)) {
            mostrarAviso("Não use ; nem | nos campos.");
            return;
        }
        // confere o login aqui para avisar o usuário antes de chamar o service
        for (Funcionario outro : service.listarFuncionarios()) {
            if (outro != null && outro != funcionarioEmEdicao && login.equals(outro.getLogin())) {
                mostrarAviso("Esse login já é usado por outro funcionário.");
                return;
            }
        }

        try {
            service.atualizarFuncionario(funcionarioEmEdicao.getMatricula(), nome, telefone, tipoSang,
                    login, senha, crm, especialidade, turno, nivelAcesso);
            limparEdicao();
            carregarTabela();
            JOptionPane.showMessageDialog(this, "Dados atualizados com sucesso.");
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void limparEdicao() {
        funcionarioEmEdicao = null;
        campoBuscaEditar.setText("");
        editIdentificacao.setText(TEXTO_SEM_FUNCIONARIO);
        editNome.setText("");
        editTelefone.setText("");
        editLogin.setText("");
        editSenha.setText("");
        editCrm.setText("");
        editEspecialidade.setText("");
        editTurno.setText("");
        editTipoSang.setSelectedIndex(0);
        editNivel.setSelectedIndex(0);
        mostrarCard(editPainelEspecifico, "Nenhum");
        habilitarEdicao(false);
    }

    // os campos ficam bloqueados até um funcionário ser carregado pela busca
    private void habilitarEdicao(boolean habilitado) {
        editNome.setEnabled(habilitado);
        editTelefone.setEnabled(habilitado);
        editLogin.setEnabled(habilitado);
        editSenha.setEnabled(habilitado);
        editTipoSang.setEnabled(habilitado);
        editCrm.setEnabled(habilitado);
        editEspecialidade.setEnabled(habilitado);
        editTurno.setEnabled(habilitado);
        editNivel.setEnabled(habilitado);
        botaoSalvar.setEnabled(habilitado);
    }

    private JPanel criarAbaRemocao() {
        JPanel aba = criarPainelAba();

        campoBuscaRemover = UIConfig.criarCampo();
        JButton botaoBuscar = new JButton("Buscar Funcionário");
        UIConfig.customizarBotaoPrimario(botaoBuscar, LARGURA_BOTAO);
        botaoBuscar.addActionListener(e -> buscarParaRemocao());
        campoBuscaRemover.addActionListener(e -> buscarParaRemocao());

        remStatus = criarValor();
        JPanel busca = criarPainelBusca(campoBuscaRemover, botaoBuscar, remStatus);

        remTipo = criarValor();
        remMatricula = criarValor();
        remCpf = criarValor();
        remNome = criarValor();
        remTelefone = criarValor();
        remLogin = criarValor();

        JPanel dados = UIConfig.criarPainelCard(new GridBagLayout());
        adicionarLinhaForm(dados, 0, "Tipo:", remTipo, null);
        adicionarLinhaForm(dados, 1, "Matrícula:", remMatricula, null);
        adicionarLinhaForm(dados, 2, "CPF:", remCpf, null);
        adicionarLinhaForm(dados, 3, "Nome:", remNome, null);
        adicionarLinhaForm(dados, 4, "Telefone:", remTelefone, null);
        adicionarLinhaForm(dados, 5, "Login:", remLogin, null);

        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBackground(UITheme.COR_FUNDO);
        moldura.setBorder(BorderFactory.createTitledBorder("Dados do Funcionário"));
        moldura.add(dados, BorderLayout.NORTH);

        botaoRemover = new JButton("Remover Funcionário");
        UIConfig.customizarBotaoPerigo(botaoRemover);
        botaoRemover.addActionListener(e -> removerFuncionario());

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setBackground(UITheme.COR_FUNDO);
        norte.add(busca, BorderLayout.NORTH);
        norte.add(moldura, BorderLayout.CENTER);

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.setBackground(UITheme.COR_FUNDO);
        sul.add(botaoRemover);

        aba.add(norte, BorderLayout.NORTH);
        aba.add(sul, BorderLayout.SOUTH);

        limparRemocao();
        return aba;
    }

    private void buscarParaRemocao() {
        String texto = campoBuscaRemover.getText().trim();
        if (texto.isEmpty()) {
            mostrarAviso("Informe a matrícula ou o CPF.");
            return;
        }
        Funcionario f = buscarFuncionario(texto);
        if (f == null) {
            limparRemocao();
            mostrarAviso("Funcionário não encontrado.");
            return;
        }

        funcionarioParaRemover = f;
        remStatus.setText(descricaoDoFuncionario(f));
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
            limparRemocao();
            carregarTabela();
            JOptionPane.showMessageDialog(this, "Funcionário removido.");
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void limparRemocao() {
        funcionarioParaRemover = null;
        campoBuscaRemover.setText("");
        remStatus.setText(TEXTO_SEM_FUNCIONARIO);
        remTipo.setText(" ");
        remMatricula.setText(" ");
        remCpf.setText(" ");
        remNome.setText(" ");
        remTelefone.setText(" ");
        remLogin.setText(" ");
        botaoRemover.setEnabled(false);
    }

    // MÉTODOS AUXILIARES

    // painel base de cada aba (mesmas bordas e cor da TelaRecepcionista)
    private JPanel criarPainelAba() {
        JPanel aba = new JPanel(new BorderLayout(UITheme.ABA_BORDER_HGAP, UITheme.ABA_BORDER_YGAP));
        aba.setBackground(UITheme.COR_FUNDO);
        aba.setBorder(BorderFactory.createEmptyBorder(UITheme.ABA_BORDER_TOP, UITheme.ABA_BORDER_LEFT,
                UITheme.ABA_BORDER_BOTTOM, UITheme.ABA_BORDER_RIGHT));
        return aba;
    }

    // card de busca no estilo da tela do médico:
    // rótulo + campo + botão na primeira linha e o status em negrito embaixo
    private JPanel criarPainelBusca(JTextField campo, JButton botao, JLabel status) {
        JPanel painel = UIConfig.criarPainelCard(new GridBagLayout());
        adicionarLinhaForm(painel, 0, "Matrícula ou CPF:", campo, botao);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 1;
        g.gridwidth = 3;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 8, 6, 8);
        painel.add(status, g);
        return painel;
    }

    // linha de formulário: rótulo com largura fixa, campo esticado e,
    // se houver, um botão à direita (sem botão, o campo ocupa até o fim)
    private void adicionarLinhaForm(JPanel painel, int linha, String rotulo,
                                    JComponent campo, JComponent botao) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = linha;
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel label = UIConfig.criarLabel(rotulo);
        label.setPreferredSize(new Dimension(LARGURA_ROTULO, label.getPreferredSize().height));
        g.gridx = 0;
        g.weightx = 0;
        painel.add(label, g);

        g.gridx = 1;
        g.weightx = 1;
        g.gridwidth = (botao == null) ? 2 : 1;
        painel.add(campo, g);

        if (botao != null) {
            g.gridx = 2;
            g.gridwidth = 1;
            g.weightx = 0;
            painel.add(botao, g);
        }
    }

    // linhas (rótulo + campo) de um tipo de funcionário, sem fundo próprio
    private JPanel criarLinhasEspecificas(String[] rotulos, JComponent[] campos) {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(false);
        for (int i = 0; i < rotulos.length; i++) {
            adicionarLinhaForm(painel, i, rotulos[i], campos[i], null);
        }
        return painel;
    }

    private String descricaoDoFuncionario(Funcionario f) {
        return "Funcionário carregado: " + nomeDoTipo(f) + " • " + f.getNome()
                + " • Matrícula " + f.getMatricula() + " • CPF " + f.getCpf();
    }

    // Normaliza a busca para aceitar CPF com ou sem pontuação
    private String normalizarBusca(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    // Procura o funcionário pela matrícula ou pelo CPF
    private Funcionario buscarFuncionario(String texto) {
        String busca = normalizarBusca(texto);
        if (busca.isEmpty()) {
            return null;
        }
        for (Funcionario f : service.listarFuncionarios()) {
            if (f != null) {
                String matricula = normalizarBusca(f.getMatricula());
                String cpf = normalizarBusca(f.getCpf());
                if (busca.equals(matricula) || busca.equals(cpf)) {
                    return f;
                }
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

    // campo de senha com o mesmo visual dos outros campos de texto
    private JPasswordField criarCampoSenha() {
        JTextField modelo = UIConfig.criarCampo();
        JPasswordField senha = new JPasswordField();
        senha.setFont(modelo.getFont());
        senha.setBorder(modelo.getBorder());
        senha.setBackground(modelo.getBackground());
        senha.setForeground(modelo.getForeground());
        senha.setCaretColor(modelo.getCaretColor());
        return senha;
    }

    // label que mostra um valor (somente leitura), em negrito para se destacar do rótulo
    private JLabel criarValor() {
        JLabel valor = UIConfig.criarLabel(" ");
        valor.setFont(valor.getFont().deriveFont(Font.BOLD));
        return valor;
    }

    private void mostrarCard(JPanel painel, String nome) {
        ((CardLayout) painel.getLayout()).show(painel, nome);
    }

    private void mostrarErro(String mensagem) {
        UIConfig.mostrarErro(this, mensagem);
    }

    private void mostrarAviso(String mensagem) {
        UIConfig.mostrarAviso(this, mensagem);
    }
}