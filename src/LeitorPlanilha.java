import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class LeitorPlanilha {

    private HashMap<String, String> celulas = new HashMap<>();

    public LeitorPlanilha(String caminho, String nomeAba) throws Exception {
        if (!new File(caminho).isFile()) {
            throw new Exception("o arquivo não foi encontrado");
        }
        try (ZipFile zip = new ZipFile(caminho)) {
            ArrayList<String> textos = lerTextos(zip);
            Document aba = lerXml(zip, acharAba(zip, nomeAba));

            NodeList lista = aba.getElementsByTagName("c");
            for (int i = 0; i < lista.getLength(); i++) {
                Element celula = (Element) lista.item(i);
                String tipo = celula.getAttribute("t");
                NodeList valores = celula.getElementsByTagName("v");
                String valor = null;

                if (tipo.equals("inlineStr")) {
                    valor = celula.getTextContent();
                } else if (valores.getLength() > 0) {
                    valor = valores.item(0).getTextContent();
                    if (tipo.equals("s")) {
                        valor = textos.get(Integer.parseInt(valor));
                    }
                }

                if (valor != null) {
                    celulas.put(celula.getAttribute("r"), valor);
                }
            }
        } catch (ZipException e) {
            throw new Exception("o arquivo não é uma planilha .xlsx válida");
        }
    }

    public String getCelula(String endereco) {
        return celulas.get(endereco);
    }

    private ArrayList<String> lerTextos(ZipFile zip) throws Exception {
        ArrayList<String> textos = new ArrayList<>();
        if (zip.getEntry("xl/sharedStrings.xml") == null) {
            return textos;
        }
        NodeList itens = lerXml(zip, "xl/sharedStrings.xml").getElementsByTagName("si");
        for (int i = 0; i < itens.getLength(); i++) {
            textos.add(itens.item(i).getTextContent());
        }
        return textos;
    }

    private String acharAba(ZipFile zip, String nomeAba) throws Exception {
        String idAba = null;
        NodeList abas = lerXml(zip, "xl/workbook.xml").getElementsByTagName("sheet");
        for (int i = 0; i < abas.getLength(); i++) {
            Element aba = (Element) abas.item(i);
            if (aba.getAttribute("name").equals(nomeAba)) {
                idAba = aba.getAttribute("r:id");
            }
        }
        if (idAba == null) {
            throw new Exception("a planilha não tem a aba " + nomeAba);
        }

        NodeList ligacoes = lerXml(zip, "xl/_rels/workbook.xml.rels").getElementsByTagName("Relationship");
        for (int i = 0; i < ligacoes.getLength(); i++) {
            Element ligacao = (Element) ligacoes.item(i);
            if (ligacao.getAttribute("Id").equals(idAba)) {
                return "xl/" + ligacao.getAttribute("Target");
            }
        }
        throw new Exception("não foi possível abrir a aba " + nomeAba);
    }

    private Document lerXml(ZipFile zip, String nomeArquivo) throws Exception {
        ZipEntry entrada = zip.getEntry(nomeArquivo);
        if (entrada == null) {
            throw new Exception("a planilha está incompleta (falta " + nomeArquivo + ")");
        }
        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        try (InputStream entradaXml = zip.getInputStream(entrada)) {
            return fabrica.newDocumentBuilder().parse(entradaXml);
        }
    }
}
