package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Gera e confere hashes de senha usando PBKDF2 com HMAC-SHA256 e salt aleatorio.
 *
 * O texto guardado no banco tem o formato:  iteracoes:salt:hash  (salt e hash em Base64).
 * Como o salt e aleatorio, a mesma senha gera hashes diferentes a cada chamada.
 */
public final class SenhaUtil {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 65_536;
    private static final int TAMANHO_SALT_EM_BYTES = 16;
    private static final int TAMANHO_HASH_EM_BITS = 256;
    private static final String SEPARADOR = ":";
    private static final int PARTES_DO_HASH_ARMAZENADO = 3;

    private SenhaUtil() {
    }

    public static String gerarHash(String senha) {
        byte[] salt = gerarSalt();
        byte[] hash = calcularHash(senha, salt, ITERACOES);

        return ITERACOES + SEPARADOR
                + Base64.getEncoder().encodeToString(salt) + SEPARADOR
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean senhaConfere(String senha, String hashArmazenado) {
        String[] partes = hashArmazenado.split(SEPARADOR);
        if (partes.length != PARTES_DO_HASH_ARMAZENADO) {
            return false;
        }

        int iteracoes = Integer.parseInt(partes[0]);
        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);
        byte[] hashCalculado = calcularHash(senha, salt, iteracoes);

        // isEqual compara em tempo constante, evitando ataques de temporizacao.
        return MessageDigest.isEqual(hashEsperado, hashCalculado);
    }

    private static byte[] gerarSalt() {
        byte[] salt = new byte[TAMANHO_SALT_EM_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] calcularHash(String senha, byte[] salt, int iteracoes) {
        char[] caracteres = senha.toCharArray();
        PBEKeySpec especificacao = new PBEKeySpec(caracteres, salt, iteracoes, TAMANHO_HASH_EM_BITS);

        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Nao foi possivel gerar o hash da senha.", e);
        } finally {
            especificacao.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}
