import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class TelaPrincipal extends JFrame {

    private JTextField campoArquivo = new JTextField(38);
    private JTextField campoSetor = new JTextField("Usinagem I", 14);
    private JComboBox<String> comboCertificados = new JComboBox<>();
    private JComboBox<String> comboFiltro = new JComboBox<>(new String[] {"Todas", "Aprovadas", "Reprovadas"});
    private DefaultTableModel modelo = new DefaultTableModel(new String[] {
        "Parâmetro", "Nominal", "Tol +", "Tol -", "Medida 1", "Medida 2", "Obtido", "Erro", "Status"
    }, 0) {
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private JTable tabela = new JTable(modelo);
    private JLabel labelResultado = new JLabel();
    private JTextArea areaLog = new JTextArea(8, 70);
    private MedicaoDAO medicaoDAO = new MedicaoDAO();
    private boolean carregando = false;

    public TelaPrincipal() {
        setTitle("Schulz - Certificados de Calibração");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);

        JButton botaoEscolher = new JButton("Escolher planilha...");
        JButton botaoImportar = new JButton("Importar e sanear");
        JButton botaoCertificado = new JButton("Gerar certificado");
        campoArquivo.setEditable(false);

        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha1.add(new JLabel("1. Relatório da MMC:"));
        linha1.add(campoArquivo);
        linha1.add(botaoEscolher);

        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha2.add(new JLabel("2. Setor solicitante:"));
        linha2.add(campoSetor);
        linha2.add(botaoImportar);

        JPanel linha3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha3.add(new JLabel("3. Certificado:"));
        linha3.add(comboCertificados);
        linha3.add(new JLabel("Mostrar:"));
        linha3.add(comboFiltro);
        linha3.add(botaoCertificado);

        JPanel topo = new JPanel(new GridLayout(3, 1));
        topo.add(linha1);
        topo.add(linha2);
        topo.add(linha3);

        areaLog.setEditable(false);
        areaLog.setLineWrap(true);

        JPanel baixo = new JPanel(new BorderLayout());
        baixo.add(labelResultado, BorderLayout.NORTH);
        baixo.add(new JScrollPane(areaLog), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(baixo, BorderLayout.SOUTH);

        botaoEscolher.addActionListener(e -> escolherArquivo());
        botaoImportar.addActionListener(e -> importar());
        botaoCertificado.addActionListener(e -> gerarCertificado());
        comboCertificados.addActionListener(e -> mostrarCertificado());
        comboFiltro.addActionListener(e -> mostrarCertificado());

        areaLog.setText("Escolha o relatório da MMC (.xlsx), confira o setor solicitante e clique em Importar e sanear.");
        atualizarCertificados(null);
    }

    private void escolherArquivo() {
        JFileChooser escolha = new JFileChooser();
        escolha.setFileFilter(new FileNameExtensionFilter("Planilhas do Excel (*.xlsx)", "xlsx"));
        if (escolha.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            campoArquivo.setText(escolha.getSelectedFile().getAbsolutePath());
        }
    }

    private void importar() {
        if (campoArquivo.getText().isEmpty()) {
            areaLog.setText("Escolha o relatório da MMC antes de importar.");
            return;
        }
        ImportadorPlanilha importador = new ImportadorPlanilha();
        importador.importar(campoArquivo.getText(), campoSetor.getText());
        areaLog.setText(String.join("\n", importador.getLog()));
        atualizarCertificados(importador.getNumeroCertificado());
    }

    private void atualizarCertificados(String selecionar) {
        carregando = true;
        comboCertificados.removeAllItems();
        for (String numero : medicaoDAO.listarCertificados()) {
            comboCertificados.addItem(numero);
        }
        if (selecionar != null) {
            comboCertificados.setSelectedItem(selecionar);
        }
        carregando = false;
        mostrarCertificado();
    }

    private void mostrarCertificado() {
        if (carregando) {
            return;
        }
        modelo.setRowCount(0);
        String numero = (String) comboCertificados.getSelectedItem();
        if (numero == null) {
            labelResultado.setText("Nenhum certificado no banco ainda.");
            return;
        }

        ArrayList<Medicao> medicoes = medicaoDAO.listar(numero);
        String filtro = (String) comboFiltro.getSelectedItem();
        int reprovadas = 0;
        for (Medicao m : medicoes) {
            if (m.getStatus().equals("REPROVADO")) {
                reprovadas++;
            }
            if (filtro.equals("Aprovadas") && !m.getStatus().equals("APROVADO")) {
                continue;
            }
            if (filtro.equals("Reprovadas") && !m.getStatus().equals("REPROVADO")) {
                continue;
            }
            modelo.addRow(new Object[] {
                m.getParametro(),
                GeradorCertificado.numero(m.getValorNominal()),
                GeradorCertificado.numero(m.getToleranciaMais()),
                GeradorCertificado.numero(m.getToleranciaMenos()),
                GeradorCertificado.numero(m.getMedida1()),
                GeradorCertificado.numero(m.getMedida2()),
                GeradorCertificado.numero(m.getValorObtido()),
                GeradorCertificado.numero(m.getErro()),
                m.getStatus()
            });
        }

        labelResultado.setText("Certificado " + numero + " - equipamento " + medicoes.get(0).getEquipamento().getCodigo()
                + ": " + (medicoes.size() - reprovadas) + " aprovadas, " + reprovadas + " reprovadas. Resultado: "
                + GeradorCertificado.resultadoFinal(medicoes));
    }

    private void gerarCertificado() {
        String numero = (String) comboCertificados.getSelectedItem();
        if (numero == null) {
            areaLog.setText("Importe um relatório da MMC antes de gerar o certificado.");
            return;
        }
        try {
            File arquivo = GeradorCertificado.gerar(medicaoDAO.listar(numero));
            areaLog.setText("Certificado " + numero + " salvo em:\n" + arquivo.getAbsolutePath());
        } catch (Exception e) {
            areaLog.setText("Erro ao gerar o certificado: " + e.getMessage());
        }
    }
}
