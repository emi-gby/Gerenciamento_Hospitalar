package model;

public class Consulta {
    
    private int idConsulta;
    private String dataHora;
    private Paciente paciente;
    private Medico medico;
    private String status;

    public Consulta(int idConsulta, String dataHora, Paciente paciente, Medico medico) {
        if (paciente == null || medico == null) {
            throw new IllegalArgumentException("Paciente e médico são obrigatórios para agendar a consulta.");
        }
        this.idConsulta = idConsulta;
        this.dataHora = dataHora;
        this.paciente = paciente;
        this.medico = medico;
        status = "Agendada";
    }

    public void cancelar(){
        if (status.equals("Concluida")) {
            throw new IllegalStateException("Consulta concluida não pode ser cancelada.");
        }
        if (status.equals("Cancelada")) {
            throw new IllegalStateException("Consulta já está cancelada.");
        }
        status = "Cancelada";
    }

    public void concluir(){
        if (status.equals("Cancelada")) {
            throw new IllegalStateException("Consulta cancelada não pode ser concluida.");
        }
        if (status.equals("Concluida")) {
            throw new IllegalStateException("Consulta já está concluida.");
        }
        status = "Concluida";
    }

    public int getIdConsulta() {return idConsulta;}

    public String getDataHora() {return dataHora;}

    public Paciente getPaciente() {return paciente;}

    public Medico getMedico() {return medico;}

    public String getStatus() {return status;}
        
    public void restaurarStatus(String status) {
    if (!status.equals("Agendada") && !status.equals("Concluida") && !status.equals("Cancelada")) {
        throw new IllegalArgumentException("Status inválido.");
    }
    this.status = status;
}

public void atualizarDados(String dataHora, Medico medico) {
    this.dataHora = dataHora;
    this.medico = medico;
}
}
