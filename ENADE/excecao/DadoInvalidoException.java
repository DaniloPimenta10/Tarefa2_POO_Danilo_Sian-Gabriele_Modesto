package excecao;

/** Valor fora do permitido: nota fora de 0..10, conceito fora de 1..5, campo vazio, etc. */
public class DadoInvalidoException extends SistemaException {
    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
