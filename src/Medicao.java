public class Medicao {

    private int id;
    private Equipamento equipamento;
    private Tecnico tecnico;
    private String numeroCertificado;
    private String dataCalibracao;
    private String parametro;
    private double valorNominal;
    private double toleranciaMais;
    private double toleranciaMenos;
    private double medida1;
    private double medida2;
    private double valorObtido;
    private double erro;
    private String status;
    private double incerteza;
    private double fatorK;

    public Medicao(int id, Equipamento equipamento, Tecnico tecnico, String numeroCertificado,
            String dataCalibracao, String parametro, double valorNominal, double toleranciaMais,
            double toleranciaMenos, double medida1, double medida2, double incerteza, double fatorK) {
        this.id = id;
        this.equipamento = equipamento;
        this.tecnico = tecnico;
        this.numeroCertificado = numeroCertificado;
        this.dataCalibracao = dataCalibracao;
        this.parametro = parametro;
        this.valorNominal = valorNominal;
        this.toleranciaMais = toleranciaMais;
        this.toleranciaMenos = toleranciaMenos;
        this.medida1 = medida1;
        this.medida2 = medida2;
        this.incerteza = incerteza;
        this.fatorK = fatorK;
        calcular();
    }

    public void calcular() {
        valorObtido = (medida1 + medida2) / 2;
        erro = Math.abs(valorObtido - valorNominal);

        double limiteInferior = valorNominal + toleranciaMenos;
        double limiteSuperior = valorNominal + toleranciaMais;

        if (valorObtido >= limiteInferior && valorObtido <= limiteSuperior) {
            status = "APROVADO";
        } else {
            status = "REPROVADO";
        }
    }

    public void setMedidas(double medida1, double medida2) {
        this.medida1 = medida1;
        this.medida2 = medida2;
        calcular();
    }

    public int getId() {
        return id;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public String getNumeroCertificado() {
        return numeroCertificado;
    }

    public String getDataCalibracao() {
        return dataCalibracao;
    }

    public String getParametro() {
        return parametro;
    }

    public double getValorNominal() {
        return valorNominal;
    }

    public double getToleranciaMais() {
        return toleranciaMais;
    }

    public double getToleranciaMenos() {
        return toleranciaMenos;
    }

    public double getMedida1() {
        return medida1;
    }

    public double getMedida2() {
        return medida2;
    }

    public double getValorObtido() {
        return valorObtido;
    }

    public double getErro() {
        return erro;
    }

    public String getStatus() {
        return status;
    }

    public double getIncerteza() {
        return incerteza;
    }

    public double getFatorK() {
        return fatorK;
    }
}
