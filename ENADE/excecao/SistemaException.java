package excecao;

/** Erro de uso do sistema (dado inválido, duplicado, inexistente...). Tratado nos menus. */
public class SistemaException extends RuntimeException {
    public SistemaException(String mensagem) {
        super(mensagem);
    }
}
