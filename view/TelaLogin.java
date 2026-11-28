package view;

import service.HospitalService;
import model.Funcionario;
import model.Recepcionista;
import model.Medico;
import model.Administrador;
import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame{
    private final HospitalService hospitalService;
    private final JTextField txtLogin = new JTextField(18);
    private final JPasswordField txtSenha = new JPasswordField(18);
    private final JButton btnEntrar = new JButton("Entrar");

    public TelaLogin(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
        configurarJanela();
        montarLayout();
        registrarEventos();
    }

    private void configurarJanela() {

    }

    private void montarLayout() {

    }

    private void registrarEventos() {

    }

    private void realizarLogin() {

    }

    private void abrirTelaPorPerfil(Funcionario usuario) {

    }
}

