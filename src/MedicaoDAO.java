import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MedicaoDAO {

    public void salvar(Medicao medicao) {
        String sql = "INSERT INTO medicao (id_equipamento, id_tecnico, numero_certificado, data_calibracao, "
                + "parametro_avaliado, valor_nominal, tolerancia_mais, tolerancia_menos, medida_1, medida_2, "
                + "valor_obtido, erro, status_conformidade, incerteza_expandida, fator_k) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, medicao.getEquipamento().getId());
            stmt.setInt(2, medicao.getTecnico().getId());
            stmt.setString(3, medicao.getNumeroCertificado());
            stmt.setString(4, medicao.getDataCalibracao());
            stmt.setString(5, medicao.getParametro());
            stmt.setDouble(6, medicao.getValorNominal());
            stmt.setDouble(7, medicao.getToleranciaMais());
            stmt.setDouble(8, medicao.getToleranciaMenos());
            stmt.setDouble(9, medicao.getMedida1());
            stmt.setDouble(10, medicao.getMedida2());
            stmt.setDouble(11, medicao.getValorObtido());
            stmt.setDouble(12, medicao.getErro());
            stmt.setString(13, medicao.getStatus());
            stmt.setDouble(14, medicao.getIncerteza());
            stmt.setDouble(15, medicao.getFatorK());
            stmt.executeUpdate();
            System.out.println("Medição salva: " + medicao.getParametro() + " (" + medicao.getStatus() + ")");
        } catch (SQLException e) {
            System.out.println("Erro ao salvar medição: " + e.getMessage());
        }
    }

    public void atualizar(Medicao medicao) {
        String sql = "UPDATE medicao SET medida_1 = ?, medida_2 = ?, valor_obtido = ?, erro = ?, "
                + "status_conformidade = ? WHERE id_medicao = ?";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, medicao.getMedida1());
            stmt.setDouble(2, medicao.getMedida2());
            stmt.setDouble(3, medicao.getValorObtido());
            stmt.setDouble(4, medicao.getErro());
            stmt.setString(5, medicao.getStatus());
            stmt.setInt(6, medicao.getId());
            stmt.executeUpdate();
            System.out.println("Medição atualizada: " + medicao.getParametro() + " (" + medicao.getStatus() + ")");
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar medição: " + e.getMessage());
        }
    }

    public ArrayList<Medicao> listar(String numeroCertificado) {
        ArrayList<Medicao> medicoes = new ArrayList<>();

        String sql = "SELECT m.*, t.nome_tecnico, t.turno, t.solicitante_setor, "
                + "e.codigo_instrumento, e.denominacao, e.fabricante, e.id_padrao_mmc "
                + "FROM medicao m "
                + "JOIN tecnico_solicitante t ON m.id_tecnico = t.id_tecnico "
                + "JOIN equipamento e ON m.id_equipamento = e.id_equipamento "
                + "WHERE m.numero_certificado = ? "
                + "ORDER BY m.id_medicao";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numeroCertificado);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Tecnico tecnico = new Tecnico(
                        rs.getInt("id_tecnico"),
                        rs.getString("nome_tecnico"),
                        rs.getString("turno"),
                        rs.getString("solicitante_setor"));

                Equipamento equipamento = new Equipamento(
                        rs.getInt("id_equipamento"),
                        rs.getString("codigo_instrumento"),
                        rs.getString("denominacao"),
                        rs.getString("fabricante"),
                        rs.getString("id_padrao_mmc"));

                Medicao medicao = new Medicao(
                        rs.getInt("id_medicao"),
                        equipamento,
                        tecnico,
                        rs.getString("numero_certificado"),
                        rs.getString("data_calibracao"),
                        rs.getString("parametro_avaliado"),
                        rs.getDouble("valor_nominal"),
                        rs.getDouble("tolerancia_mais"),
                        rs.getDouble("tolerancia_menos"),
                        rs.getDouble("medida_1"),
                        rs.getDouble("medida_2"),
                        rs.getDouble("incerteza_expandida"),
                        rs.getDouble("fator_k"));

                medicoes.add(medicao);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar medições: " + e.getMessage());
        }

        return medicoes;
    }
}
