package model;

public class ItemAgenda {
    private final String tipo;          // "Consulta" ou "Cirurgia"
    private final int id;
    private final String dataHora;
    private final String cpfPaciente;
    private final String nomePaciente;
    private final String tipoSanguineo;
    private final String status;

    public ItemAgenda(String tipo, int id, String dataHora, String cpfPaciente,
               String nomePaciente, String tipoSanguineo, String informacaoExtra, String status) {
        this.tipo = tipo;
        this.id = id;
        this.dataHora = dataHora != null ? dataHora : "";
        this.cpfPaciente = cpfPaciente != null ? cpfPaciente : "";
        this.nomePaciente = nomePaciente != null ? nomePaciente : "";
        this.tipoSanguineo = tipoSanguineo != null ? tipoSanguineo : "";
        this.status = status != null ? status : "";
    }

    public String getStatus() { return this.status;}

    public int getId() {return this.id;}

    public String getTipo() {return tipo;}

    public String getDataHora() {return dataHora;}

    public String getCpfPaciente() {return cpfPaciente;}

    public String getNomePaciente() {return nomePaciente;}

    public String getTipoSanguineo() {return tipoSanguineo;}
}