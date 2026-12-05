package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Conversao de datas entre o texto exibido na tela (dd/MM/aaaa) e o LocalDate.
 */
public final class DataUtil {
    /** "uuuu" com ResolverStyle.STRICT rejeita datas inexistentes, como 31/02/2026. */
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DataUtil() {
    }

    public static String formatar(LocalDate data) {
        return data == null ? "" : FORMATO.format(data);
    }

    /** @throws DateTimeParseException se o texto nao for uma data valida no formato dd/MM/aaaa */
    public static LocalDate converter(String texto) {
        return LocalDate.parse(texto, FORMATO);
    }
}
