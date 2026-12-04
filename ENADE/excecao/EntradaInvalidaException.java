package excecao;

/** O usuário digitou algo que não pode ser convertido (ex.: texto onde era esperado um número). */
public class EntradaInvalidaException extends SistemaException {
    public EntradaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
