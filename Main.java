import service.HospitalService;
import view.TelaLogin;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        HospitalService hospitalService = new HospitalService();

        // Opcional para teste rápido se ainda não houver administrador salvo:
//        hospitalService.cadastrarMedico(
//             "Medico", "00000000000", "01/01/1990", "000000000",
//             "O+", "ADM03", "medico", "1234", "dsfsfd", "sasdad"
//        );
        
        SwingUtilities.invokeLater(() -> {
            TelaLogin telaLogin = new TelaLogin(hospitalService);
            telaLogin.setVisible(true);
        });
    }
}