package excecao;

/** Área, curso ou aluno inexistente. */
public class ItemNaoEncontradoException extends SistemaException {
    public ItemNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
