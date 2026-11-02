import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
}
