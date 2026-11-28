package arquivos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Administrador;
import model.BancoDeSangue;
import model.Cirurgia;
import model.Consulta;
import model.Doacao;
import model.Funcionario;
import model.Medico;
import model.Paciente;
import model.Pessoa;
import model.Prontuario;
import model.Recepcionista;




public class ArquivoManager {
    private static final String ARQUIVO_PACIENTES = "dados/pacientes.txt";
    private static final String ARQUIVO_FUNCIONARIOS = "dados/funcionarios.txt";
    private static final String ARQUIVO_CONSULTAS = "dados/consultas.txt";
    private static final String ARQUIVO_CIRURGIAS = "dados/cirurgias.txt";
    private static final String ARQUIVO_SANGUE = "dados/sangue.txt";
    private static final String SEPARADOR = ";";
    private static final String SEPARADOR_LISTA = "|";
    private static final String QUEBRA = "\\n";
    private static final String SEPARADOR_LISTA_REGEX = "\\|";

    // Metodos = salvar e carregar
    // Metodos para Funcionarios já implementados
    // Falta : Concluir metodos para consultas e Implementar métodos para consultas / pacientes / banco de sangue
    
    //Métodos auxiliares:
    public void escreverLinhas(String caminho, List<String> linhas){
        new File("dados").mkdirs(); // cria a pasta "dados" se ela n existir

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminho, StandardCharsets.UTF_8))) {
            for (String linha : linhas) {
                writer.write(linha);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar " + caminho + ": " + e.getMessage(), e);
        }
    }

    //lê as linhas do arquivo
    //se não existir, devolve a lista vazia
    public List<String> lerLinhas(String caminho){
        List<String> linhas = new ArrayList<>();
        File arq = new File(caminho);

        if(!arq.exists()){
            return linhas;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(arq,StandardCharsets.UTF_8))){
            String linha;
            while((linha=reader.readLine())!= null){
                if(!linha.isBlank()){
                    linhas.add(linha);
                }
            }
        }catch(IOException e){
            throw new RuntimeException("Erro ao carregar " + caminho + ": "+ e.getMessage(), e);
        }
        return linhas;
    }
    //transforma as quebras de linha null em ""
    private String limpar(String texto){
        if(texto==null){
            return "";
        }
        return texto.replace(SEPARADOR, ",").replace(SEPARADOR_LISTA,",").replace("\r", "").replace("\n", " ");
    } 
    //busca paciente
    private Paciente buscarPaciente(List<Paciente> pacientes, String cpf) {
        for (Paciente p : pacientes) {
            if (p.getCpf().equals(cpf)) {
                return p;
            }
        }
        return null;
    }
    //busca médico
    private Medico buscarMedico(List<Funcionario> funcionarios, String matricula) {
        for (Funcionario f : funcionarios) {
            if (f instanceof Medico && f.getMatricula().equals(matricula)) {
                return (Medico) f;
            }
        }
        return null;
    }
    //o doador pode ser paciente ou funcionário do hospital
    private Pessoa buscarPessoa(List<Paciente> pacientes, List<Funcionario> funcionarios, String cpf) {
        for (Paciente p : pacientes) {
            if (p.getCpf().equals(cpf)) {
                return p;
            }
        }
        for (Funcionario f : funcionarios) {
            if (f.getCpf().equals(cpf)) {
                return f;
            }
        }
        return null;
    }
    //Pacientes:
    public void salvarPacientes(List <Paciente> pacientes){
        List<String> linhas = new ArrayList<>();

        for (Paciente p : pacientes) {
            Prontuario pr = p.getProntuario();
            int id = 0;
            List<String> alergias = new ArrayList<>();
            List<String> historico = new ArrayList<>();

            if (pr != null) {
                id = pr.getIdProntuario();
                for (String alergia : pr.getAlergias()) { 
                    alergias.add(limpar(alergia));
                }
                for (String registro : pr.consultarRegistros()) { 
                    // o \n do registro vira texto no arquivo e volta ao carregar
                    historico.add(limpar(registro.replace("\n", QUEBRA)));
                }
            }

            String linha = String.join(SEPARADOR,
                    limpar(p.getNome()),
                    limpar(p.getCpf()),
                    limpar(p.getDataNascimento()),
                    limpar(p.getTelefone()),
                    limpar(p.getTipoSanguineo()),
                    limpar(p.getConvenio()),
                    String.valueOf(id),
                    String.join(SEPARADOR_LISTA, alergias),
                    String.join(SEPARADOR_LISTA, historico)
            );
            linhas.add(linha);
        }
        escreverLinhas(ARQUIVO_PACIENTES, linhas);
    }

    public List<Paciente> carregarPacientes(){
        List<Paciente> pacientes = new ArrayList<>();

        for (String linha : lerLinhas(ARQUIVO_PACIENTES)) {
            String[] partes = linha.split(SEPARADOR, -1);

            Prontuario pr = new Prontuario(Integer.parseInt(partes[6].trim()));

            if (!partes[7].isEmpty()) {
                for (String alergia : partes[7].split(SEPARADOR_LISTA_REGEX)) {
                    pr.adicionarAlergia(alergia);
                }
            }
            if (!partes[8].isEmpty()) {
                for (String registro : partes[8].split(SEPARADOR_LISTA_REGEX)) {
                    pr.restaurarRegistro(registro.replace(QUEBRA, "\n"));
                }
            }

            pacientes.add(new Paciente(partes[0], partes[1], partes[2], partes[3],
                    partes[4], partes[5], pr));
        }
        return pacientes;
    }
    //Consultas:
    public void salvarConsultas(List <Consulta> consultas){
        List<String> linhas = new ArrayList<>();

        for (Consulta c : consultas) {
            String linha = c.getIdConsulta() + SEPARADOR
                    + limpar(c.getDataHora()) + SEPARADOR
                    + c.getPaciente().getCpf() + SEPARADOR
                    + c.getMedico().getMatricula() + SEPARADOR
                    + c.getStatus();
            linhas.add(linha);
        }
        escreverLinhas(ARQUIVO_CONSULTAS, linhas);
    }

    public List <Consulta> carregarConsultas(List <Paciente> pacientes, List <Funcionario> funcionario){
        List<Consulta> consultas = new ArrayList<>();

        for (String linha : lerLinhas(ARQUIVO_CONSULTAS)) {
            String[] partes = linha.split(SEPARADOR, -1);
            int id = Integer.parseInt(partes[0].trim());
            String dataHora = partes[1];
            Paciente paciente = buscarPaciente(pacientes, partes[2]);
            Medico medico = buscarMedico(funcionario, partes[3]);

            if (paciente != null && medico != null) {
                Consulta c = new Consulta(id, dataHora, paciente, medico);
                c.restaurarStatus(partes[4]);
                consultas.add(c);
            }
        }
        return consultas;
    }

    //Cirurgias:
    public void salvarCirurgias(List<Cirurgia> cirurgias) {
       List<String> linhas = new ArrayList<>();

        for (Cirurgia c : cirurgias) {
            String linha = c.getIdCirurgia() + SEPARADOR
                    + c.getPaciente().getCpf() + SEPARADOR
                    + c.getMedico().getMatricula() + SEPARADOR
                    + limpar(c.getDataHora()) + SEPARADOR
                    + limpar(c.getTipoCirurgia()) + SEPARADOR
                    + c.isEmergencia() + SEPARADOR
                    + c.getBolsasSangueNecessarias() + SEPARADOR
                    + c.getStatus();
            linhas.add(linha);
        }
        escreverLinhas(ARQUIVO_CIRURGIAS, linhas);
    }

    public List<Cirurgia> carregarCirurgias(List<Paciente> pacientes, List<Funcionario> funcionarios) {
        List<Cirurgia> cirurgias = new ArrayList<>();
        // TODO: ler arquivo de cirurgias e reconectar Paciente + Medico pelas listas já carregadas
        for (String linha : lerLinhas(ARQUIVO_CIRURGIAS)) {
            String[] partes = linha.split(SEPARADOR, -1);
            int id = Integer.parseInt(partes[0].trim());
            Paciente paciente = buscarPaciente(pacientes, partes[1]);
            Medico medico = buscarMedico(funcionarios, partes[2]);
            String dataHora = partes[3];
            String tipoCirurgia = partes[4];
            boolean isEmergencia = Boolean.parseBoolean(partes[5].trim());
            int bolsas = Integer.parseInt(partes[6].trim());

            if (paciente != null && medico != null) {
                Cirurgia c = new Cirurgia(id, paciente, medico, dataHora, tipoCirurgia, isEmergencia, bolsas);
                c.restaurarStatus(partes[7]);
                cirurgias.add(c);
            }
        }
        return cirurgias;
    }

    // Mesma lógica de funcionarios vale para cirurgias / consultas / pacientes / banco de sangue
    // Salvar dados no arquivos com base nos atributos especificos de cada classe
    // Carregar dados dos arquivos usando a mesma ideia de salvar com base nos atributos especificos
    // Dica para quando for carregar os dados: particionar a String usando "String[] partes = linha.split(SEPARADOR, -1);"
    // cada elemento da lista de String será um atributo da classe :)

    // !! Quando for carregar ou salvar dados de 'pacientes', salve também junto com os dados referentes
    // aos atributos de Prontuario

    //Funcionários:
    public void salvarFuncionarios(List<Funcionario> funcionarios) {
        List<String> linhas = new ArrayList<>();
        for (Funcionario f : funcionarios) {
            linhas.add(montarLinhaFuncionario(f));
        }
        escreverLinhas(ARQUIVO_FUNCIONARIOS, linhas);
    }

    public List<Funcionario> carregarFuncionarios() {
        List<Funcionario> funcionarios = new ArrayList<>();

        for (String linha : lerLinhas(ARQUIVO_FUNCIONARIOS)) {
        // divide a linha pelo SEPARADOR e instancia o Funcionario correto para colocar dentro da lista de funcionarios
            Funcionario f = dividirFuncionario(linha);
            if (f != null) {
                funcionarios.add(f);
            }
        }
        return funcionarios;
    }

    //Banco de Sangue:
    public void salvarBancoDeSangue(BancoDeSangue banco){
        List<String> linhas = new ArrayList<>();

        for (Map.Entry<String, Integer> entrada : banco.consultarEstoque().entrySet()) {
            linhas.add("ESTOQUE" + SEPARADOR + entrada.getKey() + SEPARADOR + entrada.getValue());
        }

        for (Doacao d : banco.getHistoricoDoacoes()) {
            linhas.add("DOACAO" + SEPARADOR
                    + d.getIdDoacao() + SEPARADOR
                    + d.getDoador().getCpf() + SEPARADOR
                    + d.getDataDoacao() + SEPARADOR
                    + d.getTipoSanguineo() + SEPARADOR
                    + d.getQuantidadeBolsas());
        }
        escreverLinhas(ARQUIVO_SANGUE, linhas);
    }
    public BancoDeSangue carregarBancoDeSangue(List<Paciente> pacientes, List<Funcionario> funcionarios){
        Map<String, Integer> estoque = new HashMap<>();
        List<Doacao> doacoes=new ArrayList<>();
        for (String linha : lerLinhas(ARQUIVO_SANGUE)) {
            String[] partes = linha.split(SEPARADOR, -1);

            if (partes[0].equals("ESTOQUE")) {
                estoque.put(partes[1], Integer.parseInt(partes[2].trim()));

            } else if (partes[0].equals("DOACAO")) {
                Pessoa doador = buscarPessoa(pacientes, funcionarios, partes[2]);
                if (doador != null) {
                    doacoes.add(new Doacao(Integer.parseInt(partes[1].trim()), doador,
                            partes[3], partes[4], Integer.parseInt(partes[5].trim())));
                }
            }
        }

        BancoDeSangue banco = new BancoDeSangue();
        banco.restaurar(estoque, doacoes);
        return banco;
    }

    // Metodos Auxiliares

    // Cria uma string base para todo funcionário a partir dos getters e verifica o tipo de Funcionario
    // para concatenar a String resultado com o tipo, a base e os atributos especificos de cada Funcionario
    // O retorno é uma string especifica para cada tipo, com os atributos separados pelo SEPARADOR
    private String montarLinhaFuncionario(Funcionario f) {
        String base = String.join(SEPARADOR,
                f.getNome(),
                f.getCpf(),
                f.getDataNascimento(),
                f.getTelefone(),
                f.getTipoSanguineo(),
                f.getMatricula(),
                f.getLogin(),
                f.getSenhaParaPersistencia()
        );

    if (f instanceof Medico) {
        Medico m = (Medico) f;
        return "MEDICO" + SEPARADOR + base + SEPARADOR
                + m.getCrm() + SEPARADOR
                + m.getEspecialidade();
    } else if (f instanceof Recepcionista) {
        Recepcionista r = (Recepcionista) f;
        return "RECEPCIONISTA" + SEPARADOR + base + SEPARADOR
                + r.getTurno();
    } else if (f instanceof Administrador) {
        Administrador a = (Administrador) f;
        return "ADMINISTRADOR" + SEPARADOR + base + SEPARADOR
                + a.getNivelAcesso();
    }
    throw new IllegalArgumentException("Tipo de funcionário desconhecido.");
}

    // Particiona a String recebida para que cada parte separada pelo SEPARADOR seja uma nova variável auxiliar que faz referência
    // aos atributos base da classe Funcionario e, depois de verificar o tipo de Funcionario, também referencia os atributos
    // especificos de cada um deles. De forma que o retorno seja um novo Objeto Funcionario que é definido pelo tipo.
    private Funcionario dividirFuncionario(String linha) {
        String[] partes = linha.split(SEPARADOR, -1);

        String tipo = partes[0];
        String nome = partes[1];
        String cpf = partes[2];
        String dataNascimento = partes[3];
        String telefone = partes[4];
        String tipoSanguineo = partes[5];
        String matricula = partes[6];
        String login = partes[7];
        String senha = partes[8];

        switch (tipo) {
            case "MEDICO":
                return new Medico(nome, cpf, dataNascimento, telefone, tipoSanguineo,
                        matricula, login, senha, partes[9], partes[10]);

            case "RECEPCIONISTA":
                return new Recepcionista(nome, cpf, dataNascimento, telefone, tipoSanguineo,
                        matricula, login, senha, partes[9]);

            case "ADMINISTRADOR":
                int nivelAcesso = Integer.parseInt(partes[9].trim());
                return new Administrador(nome, cpf, dataNascimento, telefone, tipoSanguineo,
                        matricula, login, senha, nivelAcesso);

            default:
                return null;
        }
    }
}

