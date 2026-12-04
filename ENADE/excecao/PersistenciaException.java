package excecao;

/** Problema ao ler ou gravar o arquivo de persistência. */
public class PersistenciaException extends SistemaException {
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
