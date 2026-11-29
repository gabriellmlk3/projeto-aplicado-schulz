import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Saneamento {

    private static final String[] SENTINELAS = {
        "-", "---", "----", "-----", "------", "00/00/0000", "Não consta", "Não informado", "Não se aplica"
    };

    public static String limparTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpo = texto.trim().replaceAll("\\s+", " ");
        if (limpo.isEmpty()) {
            return null;
        }
        for (String sentinela : SENTINELAS) {
            if (limpo.equalsIgnoreCase(sentinela)) {
                return null;
            }
        }
        return limpo;
    }

    public static Double lerNumero(String texto) {
        String limpo = limparTexto(texto);
        if (limpo == null) {
            return null;
        }
        limpo = limpo.replace("mm", "").replace("µm", "").replace("°", "").replace(" ", "");
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate lerData(String texto) {
        Double serial = lerNumero(texto);
        if (serial != null) {
            return LocalDate.of(1899, 12, 30).plusDays((long) Math.floor(serial));
        }
        String limpo = limparTexto(texto);
        if (limpo == null) {
            return null;
        }
        try {
            if (limpo.contains("/")) {
                return LocalDate.parse(limpo.substring(0, 10), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            }
            return LocalDate.parse(limpo.substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalTime lerHora(String texto) {
        Double fracao = lerNumero(texto);
        if (fracao != null) {
            long segundos = Math.round((fracao - Math.floor(fracao)) * 86400) % 86400;
            return LocalTime.ofSecondOfDay(segundos);
        }
        String limpo = limparTexto(texto);
        if (limpo == null) {
            return null;
        }
        try {
            return LocalTime.parse(limpo.length() > 8 ? limpo.substring(0, 8) : limpo);
        } catch (Exception e) {
            return null;
        }
    }

    public static String nomeCaracteristica(String texto) {
        String limpo = limparTexto(texto);
        if (limpo == null) {
            return null;
        }
        return limpo.toUpperCase(new Locale("pt", "BR"));
    }

    public static String chaveTexto(String texto) {
        String chave = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "");
        return chave.toUpperCase().replaceAll("\\s+", " ").trim();
    }

    public static String chaveNome(String nome) {
        String chave = chaveTexto(nome).replaceAll("[^A-Z ]", " ").replaceAll("\\s+", " ").trim();
        chave = (" " + chave + " ").replace(" JR ", " JUNIOR ");
        return chave.trim();
    }

    public static boolean mesmaPessoa(String nome1, String nome2) {
        String[] partes1 = chaveNome(nome1).split(" ");
        String[] partes2 = chaveNome(nome2).split(" ");
        return partes1[0].equals(partes2[0]) && partes1[partes1.length - 1].equals(partes2[partes2.length - 1]);
    }

    public static String codigoInstrumento(String plano) {
        String codigo = limparTexto(plano);
        codigo = codigo.replace("_TESTE", "").replace("TESTE - ", "").replace(".PRG", "");
        return codigo.trim();
    }

    public static String codigoPadrao(String codigo) {
        String limpo = limparTexto(codigo);
        if (limpo == null) {
            return "";
        }
        return limpo.replaceAll("[^0-9]", "");
    }
}
