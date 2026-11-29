import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class GeradorCertificado {

    static final Locale BRASIL = new Locale("pt", "BR");

    public static String resultadoFinal(ArrayList<Medicao> medicoes) {
        for (Medicao medicao : medicoes) {
            if (medicao.getStatus().equals("REPROVADO")) {
                return "REPROVADO";
            }
        }
        return "APROVADO";
    }

    public static String numero(double valor) {
        return String.format(BRASIL, "%.4f", valor);
    }

    public static File gerar(ArrayList<Medicao> medicoes) throws IOException {
        Medicao primeira = medicoes.get(0);
        int reprovadas = 0;
        for (Medicao medicao : medicoes) {
            if (medicao.getStatus().equals("REPROVADO")) {
                reprovadas++;
            }
        }

        File pasta = new File("certificados");
        pasta.mkdirs();
        File arquivo = new File(pasta, "certificado_" + primeira.getNumeroCertificado().replace("/", "-") + ".txt");
        String linha = "==========================================================================================";

        try (PrintWriter txt = new PrintWriter(arquivo, "UTF-8")) {
            txt.println(linha);
            txt.println("SCHULZ METROLOGIA");
            txt.println("CERTIFICADO DE CALIBRAÇÃO");
            txt.println(linha);
            txt.println("Certificado nº: " + primeira.getNumeroCertificado());
            txt.println("Data de emissão: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            txt.println("Solicitante: " + primeira.getTecnico().getSetor());
            txt.println();

            txt.println("1. INSTRUMENTO CALIBRADO");
            txt.println("Denominação: " + primeira.getEquipamento().getDenominacao());
            txt.println("Código: " + primeira.getEquipamento().getCodigo());
            txt.println("Fabricante: " + primeira.getEquipamento().getFabricante());
            txt.println();

            txt.println("2. PADRÃO UTILIZADO");
            txt.println("Máquina de medição por coordenadas " + padrao(primeira.getEquipamento().getPadraoMmc()));
            txt.println();

            txt.println("3. PROCEDIMENTO");
            txt.println("Calibração de dispositivo de controle, ITL-0026 (revisão 2).");
            txt.println("O resultado é a média de duas medições feitas na MMC, referenciado a 20 °C.");
            txt.println("Data da calibração: " + dataCalibracao(primeira.getDataCalibracao()));
            txt.println();

            txt.println("4. RESULTADOS (mm)");
            txt.println(String.format("%-20s %9s %8s %8s %9s %8s  %s",
                    "Parâmetro", "Nominal", "Tol +", "Tol -", "Obtido", "Erro", "Conformidade"));
            for (Medicao m : medicoes) {
                txt.println(String.format("%-20s %9s %8s %8s %9s %8s  %s",
                        m.getParametro(), numero(m.getValorNominal()), numero(m.getToleranciaMais()),
                        numero(m.getToleranciaMenos()), numero(m.getValorObtido()), numero(m.getErro()), m.getStatus()));
            }
            txt.println();

            txt.println("5. INCERTEZA DE MEDIÇÃO");
            txt.println(String.format(BRASIL, "%.3f mm (k = %.2f)", primeira.getIncerteza(), primeira.getFatorK()));
            txt.println();

            txt.println("6. RESULTADO DA CALIBRAÇÃO");
            txt.println(resultadoFinal(medicoes) + ": " + (medicoes.size() - reprovadas) + " de " + medicoes.size()
                    + " parâmetros dentro da tolerância");
            txt.println();

            txt.println("Técnico executante: " + primeira.getTecnico().getNome());
            txt.println();
            txt.println("______________________________");
            txt.println("Signatário autorizado");
        }
        return arquivo;
    }

    private static String padrao(String codigo) {
        String digitos = Saneamento.codigoPadrao(codigo);
        if (digitos.length() == 6) {
            return digitos.substring(0, 3) + "." + digitos.substring(3);
        }
        return codigo;
    }

    private static String dataCalibracao(String data) {
        String dia = LocalDate.parse(data.substring(0, 10)).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        if (data.length() > 10) {
            return dia + " às " + data.substring(11, 16);
        }
        return dia;
    }
}
