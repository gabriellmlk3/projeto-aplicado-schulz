import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class TecnicoDAO {

    public void salvar(Tecnico tecnico) {
        String sql = "INSERT OR IGNORE INTO tecnico_solicitante (id_tecnico, nome_tecnico, turno, solicitante_setor) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tecnico.getId());
            stmt.setString(2, tecnico.getNome());
            stmt.setString(3, tecnico.getTurno());
            stmt.setString(4, tecnico.getSetor());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao salvar técnico: " + e.getMessage());
        }
    }

    public Tecnico inserir(String nome, String turno, String setor) {
        String sql = "INSERT INTO tecnico_solicitante (nome_tecnico, turno, solicitante_setor) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            stmt.setString(2, turno);
            stmt.setString(3, setor);
            stmt.executeUpdate();

            Statement consulta = conn.createStatement();
            ResultSet rs = consulta.executeQuery("SELECT last_insert_rowid()");
            int id = rs.getInt(1);
            consulta.close();
            return new Tecnico(id, nome, turno, setor);
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar técnico: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Tecnico> listar() {
        ArrayList<Tecnico> tecnicos = new ArrayList<>();
        String sql = "SELECT * FROM tecnico_solicitante ORDER BY id_tecnico";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tecnicos.add(new Tecnico(
                        rs.getInt("id_tecnico"),
                        rs.getString("nome_tecnico"),
                        rs.getString("turno"),
                        rs.getString("solicitante_setor")));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar técnicos: " + e.getMessage());
        }
        return tecnicos;
    }
}
