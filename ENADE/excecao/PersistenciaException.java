package excecao;

/** Problema ao ler ou gravar o arquivo de persistência. */
public class PersistenciaException extends SistemaException {
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa);
    }
}
