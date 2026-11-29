import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MedicaoDAO {

    public boolean salvarLote(ArrayList<Medicao> medicoes) {
        String sql = "INSERT INTO medicao (id_equipamento, id_tecnico, numero_certificado, data_calibracao, "
                + "parametro_avaliado, valor_nominal, tolerancia_mais, tolerancia_menos, medida_1, medida_2, "
                + "valor_obtido, erro, status_conformidade, incerteza_expandida, fator_k) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            try {
                for (Medicao medicao : medicoes) {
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
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro ao salvar as medições, nada foi gravado: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro ao conectar no banco: " + e.getMessage());
        }
        return false;
    }

    public String buscarCertificado(int idEquipamento, String dataCalibracao) {
        String sql = "SELECT numero_certificado FROM medicao WHERE id_equipamento = ? AND data_calibracao = ?";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEquipamento);
            stmt.setString(2, dataCalibracao);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("numero_certificado");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao procurar a calibração: " + e.getMessage());
        }
        return null;
    }

    public String proximoNumero(int ano) {
        String sql = "SELECT numero_certificado FROM medicao WHERE numero_certificado LIKE ?";
        int maior = 0;

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%/" + ano);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String numero = rs.getString("numero_certificado");
                int sequencia = Integer.parseInt(numero.substring(0, numero.indexOf("/")));
                if (sequencia > maior) {
                    maior = sequencia;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao gerar o número do certificado: " + e.getMessage());
        }
        return String.format("%05d/%d", maior + 1, ano);
    }

    public ArrayList<String> listarCertificados() {
        ArrayList<String> numeros = new ArrayList<>();
        String sql = "SELECT DISTINCT numero_certificado FROM medicao ORDER BY numero_certificado DESC";

        try (Connection conn = ConexaoSQLite.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                numeros.add(rs.getString("numero_certificado"));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar os certificados: " + e.getMessage());
        }
        return numeros;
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
