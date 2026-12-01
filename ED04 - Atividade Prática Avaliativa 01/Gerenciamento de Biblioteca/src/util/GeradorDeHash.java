package util;

/**
 * Utilitario de linha de comando para gerar o hash de uma senha.
 * Serve para cadastrar novos usuarios diretamente no banco com INSERT.
 *
 * Uso: java util.GeradorDeHash minhaSenha
 */
public class GeradorDeHash {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java util.GeradorDeHash <senha>");
            return;
        }
        System.out.println(SenhaUtil.gerarHash(args[0]));
    }
}
