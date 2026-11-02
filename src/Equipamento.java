public class Equipamento {

    private int id;
    private String codigo;
    private String denominacao;
    private String fabricante;
    private String padraoMmc;

    public Equipamento(int id, String codigo, String denominacao, String fabricante, String padraoMmc) {
        this.id = id;
        this.codigo = codigo;
        this.denominacao = denominacao;
        this.fabricante = fabricante;
        this.padraoMmc = padraoMmc;
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDenominacao() {
        return denominacao;
    }

    public String getFabricante() {
        return fabricante;
    }

    public String getPadraoMmc() {
        return padraoMmc;
    }
}
