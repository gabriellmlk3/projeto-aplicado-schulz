import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static Scanner entrada = new Scanner(System.in);
    static final String CERTIFICADO = "00091/2026";
    static final String DATA = "2026-08-26";

    public static void main(String[] args) {
        Tecnico tecnico = new Tecnico(1, "José Alcides Rosa Junior", "2º Turno", "Usinagem I");
        Equipamento equipamento = new Equipamento(1, "703.1208", "Dispositivo de controle", "Não consta", "500.011");

        ConexaoSQLite.criarTabelas();
        new TecnicoDAO().salvar(tecnico);
        new EquipamentoDAO().salvar(equipamento);

        MedicaoDAO dao = new MedicaoDAO();
        String opcao = "";

        while (!opcao.equals("0")) {
            System.out.println();
            System.out.println("===== SCHULZ - CALIBRAÇÃO =====");
            System.out.println("Certificado " + CERTIFICADO + " | Equipamento " + equipamento.getCodigo());
            System.out.println("1 - Cadastrar medição");
            System.out.println("2 - Ver relatório");
            System.out.println("3 - Corrigir leituras");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            opcao = entrada.nextLine();

            switch (opcao) {
                case "1":
                    cadastrarMedicao(dao, equipamento, tecnico);
                    break;
                case "2":
                    mostrarRelatorio(dao);
                    break;
                case "3":
                    corrigirLeituras(dao);
                    break;
                case "0":
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    static void cadastrarMedicao(MedicaoDAO dao, Equipamento equipamento, Tecnico tecnico) {
        System.out.print("Parâmetro: ");
        String parametro = entrada.nextLine();
        double nominal = lerNumero("Valor nominal: ");
        double toleranciaMais = lerNumero("Tolerância +: ");
        double toleranciaMenos = -Math.abs(lerNumero("Tolerância -: "));
        double medida1 = lerNumero("Leitura 1: ");
        double medida2 = lerNumero("Leitura 2: ");

        Medicao medicao = new Medicao(0, equipamento, tecnico, CERTIFICADO, DATA, parametro,
                nominal, toleranciaMais, toleranciaMenos, medida1, medida2, 0.002, 2.23);
        dao.salvar(medicao);
    }

    static void mostrarRelatorio(MedicaoDAO dao) {
        ArrayList<Medicao> medicoes = dao.listar(CERTIFICADO);

        if (medicoes.isEmpty()) {
            System.out.println("Nenhuma medição cadastrada.");
            return;
        }

        Medicao primeira = medicoes.get(0);
        System.out.println();
        System.out.println("Certificado: " + primeira.getNumeroCertificado() + "    Data: " + primeira.getDataCalibracao());
        System.out.println("Equipamento: " + primeira.getEquipamento().getCodigo() + " - "
                + primeira.getEquipamento().getDenominacao() + "    Padrão MMC: " + primeira.getEquipamento().getPadraoMmc());
        System.out.println("Técnico: " + primeira.getTecnico().getNome() + " (" + primeira.getTecnico().getTurno()
                + ")    Solicitante: " + primeira.getTecnico().getSetor());
        System.out.printf("Incerteza expandida: %.3f mm (k = %.2f)%n", primeira.getIncerteza(), primeira.getFatorK());
        System.out.println();
        System.out.printf("%-4s %-16s %9s %8s %8s %9s %9s %9s %8s  %s%n",
                "Id", "Parâmetro", "Nominal", "Tol +", "Tol -", "Leitura 1", "Leitura 2", "Obtido", "Erro", "Status");

        for (Medicao m : medicoes) {
            System.out.printf("%-4d %-16s %9.4f %8.4f %8.4f %9.4f %9.4f %9.4f %8.4f  %s%n",
                    m.getId(), m.getParametro(), m.getValorNominal(), m.getToleranciaMais(), m.getToleranciaMenos(),
                    m.getMedida1(), m.getMedida2(), m.getValorObtido(), m.getErro(), m.getStatus());
        }
    }

    static void corrigirLeituras(MedicaoDAO dao) {
        ArrayList<Medicao> medicoes = dao.listar(CERTIFICADO);
        int id = (int) lerNumero("Id da medição: ");

        for (Medicao m : medicoes) {
            if (m.getId() == id) {
                double medida1 = lerNumero("Nova leitura 1: ");
                double medida2 = lerNumero("Nova leitura 2: ");
                m.setMedidas(medida1, medida2);
                dao.atualizar(m);
                return;
            }
        }

        System.out.println("Medição não encontrada.");
    }

    static double lerNumero(String texto) {
        while (true) {
            System.out.print(texto);
            String valor = entrada.nextLine().replace(",", ".");
            try {
                return Double.parseDouble(valor);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido, digite um número.");
            }
        }
    }
}
