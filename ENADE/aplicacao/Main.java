package aplicacao;

import dao.SistemaDAO;
import dao.SistemaDAOArquivoTexto;
import excecao.FimDaEntradaException;
import excecao.PersistenciaException;
import java.util.List;
import java.util.Scanner;
import model.Sistema;

public class Main {
    public static void main(String[] args) {
        Scanner input = Entrada.abrirEntrada();
        Sistema s = new Sistema();
        SistemaDAO dao = new SistemaDAOArquivoTexto("dados.txt");

        try {
            List<String> problemas = dao.carregar(s);
            for (String p : problemas) {
                System.out.println("Aviso ao carregar dados: " + p);
            }
        } catch (PersistenciaException e) {
            System.out.println("Aviso: " + e.getMessage() + " O sistema iniciará sem os dados salvos.");
        }

        try {
            int op = Entrada.menu(input);

            while (op != 0) {
                switch (op) {
                    case 1:
                        Entrada.menu_cadastro(s, dao, input);
                        break;
                    case 2:
                        Entrada.menu_relatorio(s, input);
                        break;
                }
                op = Entrada.menu(input);
            }
        } catch (FimDaEntradaException e) {
            System.out.println("\nFim da entrada de dados. Encerrando o programa.");
        } finally {
            Entrada.fecharEntrada(input);
        }
    }
}
