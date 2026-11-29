import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

    public Equipamento buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM equipamento WHERE codigo_instrumento = ?";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Equipamento(
                        rs.getInt("id_equipamento"),
                        rs.getString("codigo_instrumento"),
                        rs.getString("denominacao"),
                        rs.getString("fabricante"),
                        rs.getString("id_padrao_mmc"));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar equipamento: " + e.getMessage());
        }
        return null;
    }
}
