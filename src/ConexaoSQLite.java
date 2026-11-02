import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoSQLite {

    public static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:schulz.db");
        Statement stmt = conn.createStatement();
        stmt.execute("PRAGMA foreign_keys = ON");
        stmt.close();
        return conn;
    }

    public static void criarTabelas() {
        String sqlTecnico = "CREATE TABLE IF NOT EXISTS tecnico_solicitante ("
                + "id_tecnico INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome_tecnico TEXT NOT NULL, "
                + "turno TEXT, "
                + "solicitante_setor TEXT NOT NULL)";

        String sqlEquipamento = "CREATE TABLE IF NOT EXISTS equipamento ("
                + "id_equipamento INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "codigo_instrumento TEXT NOT NULL UNIQUE, "
                + "denominacao TEXT NOT NULL, "
                + "fabricante TEXT NOT NULL DEFAULT 'Não consta', "
                + "id_padrao_mmc TEXT NOT NULL)";

        String sqlMedicao = "CREATE TABLE IF NOT EXISTS medicao ("
                + "id_medicao INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_equipamento INTEGER NOT NULL, "
                + "id_tecnico INTEGER NOT NULL, "
                + "numero_certificado TEXT NOT NULL, "
                + "data_calibracao TEXT NOT NULL, "
                + "parametro_avaliado TEXT NOT NULL, "
                + "valor_nominal REAL NOT NULL, "
                + "tolerancia_mais REAL NOT NULL, "
                + "tolerancia_menos REAL NOT NULL, "
                + "medida_1 REAL NOT NULL, "
                + "medida_2 REAL NOT NULL, "
                + "valor_obtido REAL NOT NULL, "
                + "erro REAL NOT NULL, "
                + "status_conformidade TEXT NOT NULL CHECK (status_conformidade IN ('APROVADO', 'REPROVADO')), "
                + "incerteza_expandida REAL, "
                + "fator_k REAL, "
                + "FOREIGN KEY (id_equipamento) REFERENCES equipamento(id_equipamento) ON DELETE CASCADE, "
                + "FOREIGN KEY (id_tecnico) REFERENCES tecnico_solicitante(id_tecnico) ON DELETE RESTRICT)";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlTecnico);
            stmt.execute(sqlEquipamento);
            stmt.execute(sqlMedicao);
        } catch (SQLException e) {
            System.out.println("Erro ao criar as tabelas: " + e.getMessage());
        }
    }
}
