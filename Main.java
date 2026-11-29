import service.HospitalService;
import view.TelaLogin;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        HospitalService hospitalService = new HospitalService();
        
        SwingUtilities.invokeLater(() -> {
            TelaLogin telaLogin = new TelaLogin(hospitalService);
            telaLogin.setVisible(true);
        });
    }
}