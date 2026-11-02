import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EquipamentoDAO {

    public void salvar(Equipamento equipamento) {
        String sql = "INSERT OR IGNORE INTO equipamento (id_equipamento, codigo_instrumento, "
                + "denominacao, fabricante, id_padrao_mmc) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipamento.getId());
            stmt.setString(2, equipamento.getCodigo());
            stmt.setString(3, equipamento.getDenominacao());
            stmt.setString(4, equipamento.getFabricante());
            stmt.setString(5, equipamento.getPadraoMmc());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao salvar equipamento: " + e.getMessage());
        }
    }
}
