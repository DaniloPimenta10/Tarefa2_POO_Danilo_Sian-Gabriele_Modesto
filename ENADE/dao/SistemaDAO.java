package dao;

import excecao.PersistenciaException;
import java.util.List;
import model.Sistema;

/** Contrato de persistência do sistema. Quem usa só conhece a interface, não o formato do arquivo. */
public interface SistemaDAO {

    /** Grava todo o estado do sistema. */
    void salvar(Sistema s) throws PersistenciaException;

    /**
     * Reconstrói o estado salvo dentro do sistema informado.
     * @return mensagens sobre linhas que não puderam ser lidas (lista vazia se tudo certo)
     */
    List<String> carregar(Sistema s) throws PersistenciaException;
}
