package excecao;

/** Código de área, código de curso ou matrícula já cadastrados. */
public class IdentificadorDuplicadoException extends SistemaException {
    public IdentificadorDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
