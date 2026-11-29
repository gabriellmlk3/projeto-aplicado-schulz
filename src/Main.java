import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        ConexaoSQLite.criarTabelas();
        new TecnicoDAO().salvar(new Tecnico(1, "José Alcides Rosa Junior", "2º Turno", "Usinagem I"));
        new TecnicoDAO().salvar(new Tecnico(2, "Cleocir de Souza", "1º Turno", "Usinagem I"));
        new EquipamentoDAO().salvar(new Equipamento(1, "703.1208", "Dispositivo de controle", "Não consta", "500.008"));

        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
