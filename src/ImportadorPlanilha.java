import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ImportadorPlanilha {

    static final double INCERTEZA = 0.002;
    static final double FATOR_K = 2.23;

    private ArrayList<String> log = new ArrayList<>();
    private String numeroCertificado;

    public ArrayList<String> getLog() {
        return log;
    }

    public String getNumeroCertificado() {
        return numeroCertificado;
    }

    public boolean importar(String caminho, String setorDigitado) {
        log.clear();
        numeroCertificado = null;

        String setor = Saneamento.limparTexto(setorDigitado);
        if (setor == null) {
            log.add("ERRO: informe o setor solicitante.");
            return false;
        }

        LeitorPlanilha planilha;
        try {
            planilha = new LeitorPlanilha(caminho, "Report");
        } catch (Exception e) {
            log.add("ERRO: não foi possível ler a planilha: " + e.getMessage() + ".");
            return false;
        }

        if (!"Measurement Plan".equals(Saneamento.limparTexto(planilha.getCelula("B4")))
                || !"Characteristic".equals(Saneamento.limparTexto(planilha.getCelula("A13")))) {
            log.add("ERRO: a planilha não está no formato do relatório da MMC (Calypso).");
            return false;
        }

        String plano = Saneamento.limparTexto(planilha.getCelula("B5"));
        LocalDate data = Saneamento.lerData(planilha.getCelula("D5"));
        LocalTime hora = Saneamento.lerHora(planilha.getCelula("D8"));
        String metrologista = Saneamento.limparTexto(planilha.getCelula("B11"));
        String mmc = Saneamento.codigoPadrao(planilha.getCelula("D11"));

        if (plano == null || data == null || hora == null || metrologista == null || mmc.isEmpty()) {
            log.add("ERRO RH-05: falta plano, data, hora, metrologista ou MMC no cabeçalho. Lote rejeitado.");
            return false;
        }
        if (data.isAfter(LocalDate.now())) {
            log.add("ERRO RH-19: a data da medição (" + data + ") está no futuro. Lote rejeitado.");
            return false;
        }

        String codigo = Saneamento.codigoInstrumento(plano);
        if (!codigo.equals(plano)) {
            log.add("AVISO RH-24: o plano \"" + plano + "\" é de teste. Foi usado o código " + codigo + ".");
        }

        Equipamento equipamento = new EquipamentoDAO().buscarPorCodigo(codigo);
        if (equipamento == null) {
            log.add("ERRO RH-25: o equipamento " + codigo + " não está cadastrado. Lote rejeitado.");
            return false;
        }
        if (!mmc.equals(Saneamento.codigoPadrao(equipamento.getPadraoMmc()))) {
            log.add("ERRO RN-10: a medição foi feita na MMC " + mmc + ", mas o padrão cadastrado do equipamento é "
                    + equipamento.getPadraoMmc() + ". Lote rejeitado.");
            return false;
        }

        Tecnico tecnico = acharTecnico(metrologista, setor);
        if (tecnico == null) {
            log.add("ERRO RH-22: o metrologista \"" + metrologista + "\" não está cadastrado. Lote rejeitado.");
            return false;
        }

        String dataCalibracao = data + " " + hora;
        MedicaoDAO medicaoDAO = new MedicaoDAO();
        String jaImportado = medicaoDAO.buscarCertificado(equipamento.getId(), dataCalibracao);
        if (jaImportado != null) {
            log.add("ERRO RH-30: este relatório já foi importado no certificado " + jaImportado + ". Nada foi gravado.");
            numeroCertificado = jaImportado;
            return false;
        }

        ArrayList<Integer> bloco1 = new ArrayList<>();
        ArrayList<Integer> bloco2 = new ArrayList<>();
        int linha = 14;
        while (linhaTemDados(planilha, linha)) {
            bloco1.add(linha);
            linha++;
        }
        while (linha < 1000 && !linhaTemDados(planilha, linha)) {
            linha++;
        }
        while (linhaTemDados(planilha, linha)) {
            bloco2.add(linha);
            linha++;
        }
        boolean sobrouLinha = false;
        for (int resto = linha; resto < 1000; resto++) {
            if (linhaTemDados(planilha, resto)) {
                sobrouLinha = true;
            }
        }
        if (bloco1.isEmpty() || bloco2.isEmpty() || sobrouLinha) {
            log.add("ERRO RH-28: a planilha precisa ter exatamente dois blocos de medição. Lote rejeitado.");
            return false;
        }

        String numero = medicaoDAO.proximoNumero(LocalDate.now().getYear());
        ArrayList<Medicao> medicoes = new ArrayList<>();

        for (int linha1 : bloco1) {
            String nome = Saneamento.nomeCaracteristica(planilha.getCelula("A" + linha1));
            if (nome == null) {
                log.add("REJEITADA RH-04 (linha " + linha1 + "): característica sem nome.");
                continue;
            }

            Integer linha2 = acharNoBloco(planilha, bloco2, nome);
            if (linha2 == null) {
                log.add("REJEITADA RH-29: " + nome + " não aparece na segunda medição.");
                continue;
            }

            Double medida1 = Saneamento.lerNumero(planilha.getCelula("B" + linha1));
            Double medida2 = Saneamento.lerNumero(planilha.getCelula("B" + linha2));
            Double nominal = Saneamento.lerNumero(planilha.getCelula("C" + linha1));
            Double toleranciaMais = Saneamento.lerNumero(planilha.getCelula("D" + linha1));
            Double toleranciaMenos = Saneamento.lerNumero(planilha.getCelula("E" + linha1));

            if (medida1 == null || medida2 == null || nominal == null || toleranciaMais == null || toleranciaMenos == null) {
                log.add("REJEITADA RH-04: " + nome + " tem campo vazio ou inválido (linhas " + linha1 + " e " + linha2 + ").");
                continue;
            }
            if (toleranciaMais < 0) {
                log.add("REJEITADA RH-10: " + nome + " tem tolerância superior negativa.");
                continue;
            }
            if (toleranciaMais + Math.abs(toleranciaMenos) == 0) {
                log.add("REJEITADA RH-11: " + nome + " não tem faixa de tolerância.");
                continue;
            }
            if (toleranciaMenos > 0) {
                log.add("AVISO RH-09: a tolerância inferior de " + nome + " veio positiva e foi usada como negativa.");
            }
            if (toleranciaMais > 1 || Math.abs(toleranciaMenos) > 1) {
                log.add("AVISO RH-14: " + nome + " tem tolerância acima de 1 mm. Confira.");
            }
            conferirDesvio(planilha, linha1);
            conferirDesvio(planilha, linha2);

            medicoes.add(new Medicao(0, equipamento, tecnico, numero, dataCalibracao, nome, nominal,
                    toleranciaMais, -Math.abs(toleranciaMenos), medida1, medida2, INCERTEZA, FATOR_K));
        }

        if (medicoes.isEmpty()) {
            log.add("ERRO: nenhuma característica válida. Lote rejeitado.");
            return false;
        }

        if (!medicaoDAO.salvarLote(medicoes)) {
            log.add("ERRO: não foi possível gravar as medições no banco. Nada foi gravado.");
            return false;
        }

        int reprovadas = 0;
        for (Medicao medicao : medicoes) {
            if (medicao.getStatus().equals("REPROVADO")) {
                reprovadas++;
            }
        }
        numeroCertificado = numero;
        log.add("OK: " + medicoes.size() + " características gravadas no certificado " + numero + " ("
                + (medicoes.size() - reprovadas) + " aprovadas e " + reprovadas + " reprovadas).");
        return true;
    }

    private Tecnico acharTecnico(String nome, String setor) {
        TecnicoDAO tecnicoDAO = new TecnicoDAO();
        Tecnico cadastro = null;
        for (Tecnico tecnico : tecnicoDAO.listar()) {
            if (Saneamento.mesmaPessoa(tecnico.getNome(), nome)) {
                if (tecnico.getSetor().equalsIgnoreCase(setor)) {
                    return tecnico;
                }
                cadastro = tecnico;
            }
        }
        if (cadastro == null) {
            return null;
        }
        return tecnicoDAO.inserir(cadastro.getNome(), cadastro.getTurno(), setor);
    }

    private boolean linhaTemDados(LeitorPlanilha planilha, int linha) {
        String[] colunas = {"A", "B", "C", "D", "E", "F"};
        for (String coluna : colunas) {
            if (Saneamento.limparTexto(planilha.getCelula(coluna + linha)) != null) {
                return true;
            }
        }
        return false;
    }

    private Integer acharNoBloco(LeitorPlanilha planilha, ArrayList<Integer> bloco, String nome) {
        for (int linha : bloco) {
            String outro = Saneamento.nomeCaracteristica(planilha.getCelula("A" + linha));
            if (outro != null && Saneamento.chaveTexto(outro).equals(Saneamento.chaveTexto(nome))) {
                return linha;
            }
        }
        return null;
    }

    private void conferirDesvio(LeitorPlanilha planilha, int linha) {
        Double medido = Saneamento.lerNumero(planilha.getCelula("B" + linha));
        Double nominal = Saneamento.lerNumero(planilha.getCelula("C" + linha));
        Double desvio = Saneamento.lerNumero(planilha.getCelula("F" + linha));
        if (medido != null && nominal != null && desvio != null && Math.abs(desvio - (medido - nominal)) > 0.0000001) {
            log.add("AVISO RH-13 (linha " + linha + "): a coluna Deviation não bate com Actual - Nominal. O erro foi recalculado.");
        }
    }
}
