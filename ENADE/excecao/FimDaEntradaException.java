package excecao;

/**
 * A entrada (teclado ou arquivo redirecionado) acabou. Não estende SistemaException de
 * propósito: os menus não devem capturá-la; quem encerra o programa é o Main.
 */
public class FimDaEntradaException extends RuntimeException {
    public FimDaEntradaException() {
        super("Fim da entrada de dados.");
    }
}
