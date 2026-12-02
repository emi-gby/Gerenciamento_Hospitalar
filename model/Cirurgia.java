package model;
import exception.EstoqueSangueInsuficienteException;

public class Cirurgia {

    private int idCirurgia;
    private Paciente paciente;
    private Medico medico;
    private String dataHora;
    private String tipoCirurgia;
    private boolean isEmergencia;
    private int bolsasSangueNecessarias;
    private String status;

    public Cirurgia(int idCirurgia, Paciente paciente, Medico medico, String dataHora, String tipoCirurgia, boolean isEmergencia, int bolsasSangueNecessarias) {
        if (paciente == null || medico == null) {
            throw new IllegalArgumentException("Paciente e médico são obrigatórios para agendar a cirurgia.");
        }
        this.idCirurgia = idCirurgia;
        this.paciente = paciente;
        this.medico = medico;
        this.dataHora = dataHora;
        this.tipoCirurgia = tipoCirurgia;
        this.isEmergencia = isEmergencia;
        this.bolsasSangueNecessarias = bolsasSangueNecessarias;
        this.status = "Agendada";
    }

    public void autorizarCirurgia(BancoDeSangue banco) throws EstoqueSangueInsuficienteException{
        if (banco == null) {
            throw new IllegalArgumentException("Banco de Sangue não informado.");
        }
        if (status.equals("Concluida")) {
            throw new IllegalStateException("Cirurgia já concluida.");
        }
        if (status.equals("Cancelada")) {
            throw new IllegalStateException("Consulta cancelada não pode ser autorizada.");
        }

        if(!banco.verificarDisponibilidade(paciente.getTipoSanguineo(), bolsasSangueNecessarias)) {
            status = "Não autorizada";
            throw new EstoqueSangueInsuficienteException("Bolsas de sangue insuficientes.");
        }
        status = "Autorizada";
    }

    public void concluirCirurgia(BancoDeSangue banco) throws EstoqueSangueInsuficienteException{
        if (status.equals("Não autorizada")) {
            throw new IllegalStateException("Cirurgia não autorizada não pode ser concluida.");
        }
        if (status.equals("Agendada")) {
            throw new IllegalStateException("Cirurgia precisa de autorização.");
        }
        if (status.equals("Concluida")) {
            throw new IllegalStateException("Cirurgia já concluida.");
        }
        if (status.equals("Cancelada")) {
            throw new IllegalStateException("Consulta cancelada não pode ser concluida.");
        }
        if (banco == null) {
            throw new IllegalArgumentException("Banco de Sangue não informado.");
        }
        banco.consumirBolsas(paciente.getTipoSanguineo(), bolsasSangueNecessarias);
        status = "Concluida";
    }

    public void cancelarCirurgia(){
        if (status.equals("Concluida")) {
            throw new IllegalStateException("Cirurgia concluida não pode ser cancelada.");
        }
        if (status.equals("Cancelada")) {
            throw new IllegalStateException("Consulta já está cancelada.");
        }
        status = "Cancelada";
    }
    

    public int getIdCirurgia() {return idCirurgia;}

    public void setIdCirurgia(int idCirurgia) {this.idCirurgia = idCirurgia;}

    public Paciente getPaciente() {return paciente;}

    public void setPaciente(Paciente paciente) {this.paciente = paciente;}

    public Medico getMedico() {return medico;}

    public void setMedico(Medico medico) {this.medico = medico;}

    public String getDataHora() {return dataHora;}

    public void setDataHora(String dataHora) {this.dataHora = dataHora;}

    public String getTipoCirurgia() {return tipoCirurgia;}

    public void setTipoCirurgia(String tipoCirurgia) {this.tipoCirurgia = tipoCirurgia;}

    public int getBolsasSangueNecessarias() {return bolsasSangueNecessarias;}

    public void setBolsasSangueNecessarias(int bolsasSangueNecessarias) {this.bolsasSangueNecessarias = bolsasSangueNecessarias;}

    public boolean isEmergencia() {return isEmergencia;}

    public void setEmergencia(boolean emergencia) {isEmergencia = emergencia;}

    public String getStatus() {return status;}

    public void restaurarStatus(String status) {
    if (!status.equals("Agendada") && !status.equals("Autorizada")
            && !status.equals("Não autorizada") && !status.equals("Concluida")
            && !status.equals("Cancelada")) {
        throw new IllegalArgumentException("Status inválido.");
    }
    this.status = status;
}

public void atualizarDados(Medico medico, String dataHora,String tipoCirurgia, boolean emergencia,int bolsasSangueNecessarias) {
    if (status.equals("Concluida") || status.equals("Não autorizada")) {
        throw new IllegalStateException(
                "Cirurgia concluída ou não autorizada não pode ser editada."
        );
    }

    if (medico == null) {
        throw new IllegalArgumentException("Médico é obrigatório.");
    }

    if (bolsasSangueNecessarias <= 0) {
        throw new IllegalArgumentException(
                "A quantidade de bolsas deve ser maior que zero."
        );
    }

    this.medico = medico;
    this.dataHora = dataHora;
    this.tipoCirurgia = tipoCirurgia;
    this.isEmergencia = emergencia;
    this.bolsasSangueNecessarias = bolsasSangueNecessarias;
}
}

