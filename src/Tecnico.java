public class Tecnico {

    private int id;
    private String nome;
    private String turno;
    private String setor;

    public Tecnico(int id, String nome, String turno, String setor) {
        this.id = id;
        this.nome = nome;
        this.turno = turno;
        this.setor = setor;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTurno() {
        return turno;
    }

    public String getSetor() {
        return setor;
    }
}
