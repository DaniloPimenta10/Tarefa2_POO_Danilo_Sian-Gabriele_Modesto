package aplicacao;

import dao.SistemaDAO;
import excecao.DadoInvalidoException;
import excecao.EntradaInvalidaException;
import excecao.FimDaEntradaException;
import excecao.PersistenciaException;
import excecao.ItemNaoEncontradoException;
import excecao.SistemaException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import model.Aluno;
import model.Area;
import model.Concluinte;
import model.Curso;
import model.Ingressante;
import model.Sistema;

/**
 * Classe com as rotinas de entrada e saída do projeto
 * @author Hilario Seibel Junior, Gabriele Maria Modesto Luciano e Danilo Sian Pimenta
 */
public class Entrada {

    public static Scanner abrirEntrada() {
        for (String nome : new String[] { "entrada.txt", "input.txt" }) {
            try {
                return new Scanner(new FileInputStream(nome)).useLocale(Locale.US);
            } catch (FileNotFoundException e) {
                // tenta o próximo nome; se nenhum existir, usa o teclado
            }
        }
        return new Scanner(System.in).useLocale(Locale.US);
    }

    public static void fecharEntrada(Scanner input) {
        input.close();
    }

    public static String lerLinha(String msg, Scanner input) throws FimDaEntradaException {
        System.out.print(msg);
        try {
            return input.nextLine();
        } catch (NoSuchElementException e) {
            throw new FimDaEntradaException();
        }
    }

    public static int lerInteiro(String msg, Scanner input) throws FimDaEntradaException, EntradaInvalidaException {
        String linha = Entrada.lerLinha(msg, input);
        try {
            return Integer.parseInt(linha.trim());
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("Entrada inválida! Digite um número inteiro.");
        }
    }

    private static double lerDouble(String msg, Scanner input) throws FimDaEntradaException, EntradaInvalidaException {
        String linha = Entrada.lerLinha(msg, input);
        try {
            return Double.parseDouble(linha.trim());
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("Entrada inválida! Digite um número decimal válido (ex: 7.5).");
        }
    }

    /** Grava os dados; se falhar, avisa mas não derruba o programa nem desfaz o cadastro em memória. */
    private static void persistir(Sistema s, SistemaDAO dao) {
        try {
            dao.salvar(s);
        } catch (PersistenciaException e) {
            System.out.println("Aviso: " + e.getMessage() + " Os dados desta execução podem não ser mantidos.\n");
        }
    }

    public static int menu(Scanner input) throws FimDaEntradaException {
        String msg = "*********************\n" +
                "Escolha uma opção:\n" +
                "1) Cadastro\n" +
                "2) Relatórios\n" +
                "0) Sair\n" +
                "*********************\n\n";

        while (true) {
            try {
                int op = Entrada.lerInteiro(msg, input);
                if (op >= 0 && op <= 2) {
                    return op;
                }
                System.out.println("Opção inválida. Tente novamente.\n");
            } catch (EntradaInvalidaException e) {
                System.out.println("Erro: " + e.getMessage() + "\n");
            }
        }
    }

    public static void menu_cadastro(Sistema s, SistemaDAO dao, Scanner input) throws FimDaEntradaException {
        String msg = "*********************\n" +
                "1) Cadastrar Área\n" +
                "2) Cadastrar Curso\n" +
                "3) Cadastrar Aluno Ingressante\n" +
                "4) Cadastrar Aluno Concluinte\n" +
                "5) Cadastrar Resposta de Questionário\n" +
                "6) Cadastrar Resultado de Prova\n" +
                "0) Voltar\n" +
                "*********************\n\n";

        while (true) {
            try {
                int op = Entrada.lerInteiro(msg, input);
                if (op == 0) {
                    return;
                }
                switch (op) {
                    case 1:
                        Entrada.cadArea(s, dao, input);
                        break;
                    case 2:
                        Entrada.cadCurso(s, dao, input);
                        break;
                    case 3:
                        Entrada.cadIngressante(s, dao, input);
                        break;
                    case 4:
                        Entrada.cadConcluinte(s, dao, input);
                        break;
                    case 5:
                        Entrada.cadResposta(s, dao, input);
                        break;
                    case 6:
                        Entrada.cadProva(s, dao, input);
                        break;
                    default:
                        System.out.println("Opção inválida. Tente novamente.\n");
                        continue; // opção inexistente: continua neste menu
                }
                break; // como na Atividade 2: operação concluída volta ao menu principal
            } catch (SistemaException e) {
                System.out.println("Erro: " + e.getMessage() + "\n");
            }
        }
    }

    public static void cadArea(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        String nome = Entrada.lerLinha("Digite o nome da área: \n", input);
        String codigo = Entrada.lerLinha("Digite o código da área: \n", input);

        s.cadastrarArea(new Area(nome, codigo));
        Entrada.persistir(s, dao);
        System.out.println("Área cadastrada com sucesso!\n ");
    }

    public static void cadCurso(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        String nome = Entrada.lerLinha("Digite o nome do curso: \n", input);
        String codigo = Entrada.lerLinha("Digite o código do curso: \n\n", input);

        Entrada.exibirAreas(s);
        String codArea = Entrada.lerLinha("Digite o código da área do curso: \n\n", input);

        Area area = s.obterArea(codArea);

        s.cadastrarCurso(new Curso(codigo, nome), area);
        Entrada.persistir(s, dao);
        System.out.println("Curso cadastrado com sucesso!\n");
    }

    public static void cadIngressante(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        String nome = Entrada.lerLinha("Digite o nome do ingressante: \n", input);
        String matricula = Entrada.lerLinha("Digite a matrícula do ingressante: \n", input);
        int semestre = Entrada.lerInteiro("Digite o semestre de ingresso: \n", input);

        Curso curso = Entrada.lerCurso(s, input);

        s.cadastrarAluno(new Ingressante(nome, matricula, semestre), curso);
        Entrada.persistir(s, dao);
        System.out.println("Aluno ingressante cadastrado com sucesso!\n");
    }

    public static void cadConcluinte(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        String nome = Entrada.lerLinha("Digite o nome do concluinte: \n", input);
        String matricula = Entrada.lerLinha("Digite a matrícula do concluinte: \n", input);

        Curso curso = Entrada.lerCurso(s, input);

        s.cadastrarAluno(new Concluinte(nome, matricula), curso);
        Entrada.persistir(s, dao);
        System.out.println("Aluno concluinte cadastrado com sucesso!\n");
    }

    public static void cadResposta(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        System.out.println("Alunos cadastrados: ");
        for (Aluno a : s.getAlunos()) {
            if (!a.isQuestionarioRespondido()) {
                System.out.println(a);
            }
        }

        String matricula = Entrada.lerLinha("Digite a matrícula do aluno que respondeu ao questionário: \n\n", input);
        Aluno aluno = s.obterAluno(matricula);

        aluno.cadastrarResposta();
        Entrada.persistir(s, dao);
        System.out.println("Resposta cadastrada com sucesso!\n");
    }

    public static void cadProva(Sistema s, SistemaDAO dao, Scanner input) throws SistemaException, FimDaEntradaException {
        System.out.println("Concluintes cadastrados:\n");
        for (Aluno a : s.getAlunos()) {
            if (a instanceof Concluinte) {
                Concluinte c = (Concluinte) a;
                if (!c.isPresente()) {
                    System.out.println(c);
                }
            }
        }

        String matricula = Entrada.lerLinha("Digite a matrícula do aluno que realizou a prova: \n", input);
        double n1 = Entrada.lerDouble("Digite o valor da nota de formação geral: \n", input);
        double n2 = Entrada.lerDouble("Digite o valor da nota de conhecimentos específicos: \n\n", input);

        Aluno aluno = s.obterAluno(matricula);
        if (!(aluno instanceof Concluinte)) {
            throw new DadoInvalidoException("O aluno informado não é concluinte.");
        }

        ((Concluinte) aluno).cadastrarProva(n1, n2);
        Entrada.persistir(s, dao);
        System.out.println("Prova cadastrada com sucesso!\n");
    }

    public static void menu_relatorio(Sistema s, Scanner input) throws FimDaEntradaException {
        String msg = "*********************\n" +
                "1) Listar Resultados por Conceito\n" +
                "2) Listar Resultados por Área\n" +
                "3) Listar Alunos Irregulares\n" +
                "0) Voltar\n" +
                "*********************\n\n";

        while (true) {
            try {
                int op = Entrada.lerInteiro(msg, input);
                if (op == 0) {
                    return;
                }
                switch (op) {
                    case 1:
                        Entrada.relConceito(s, input);
                        break;
                    case 2:
                        Entrada.relArea(s, input);
                        break;
                    case 3:
                        Entrada.relIrregulares(s);
                        break;
                    default:
                        System.out.println("Opção inválida. Tente novamente.\n");
                        continue; // opção inexistente: continua neste menu
                }
                break; // como na Atividade 2: operação concluída volta ao menu principal
            } catch (SistemaException e) {
                System.out.println("Erro: " + e.getMessage() + "\n");
            }
        }
    }

    public static void relConceito(Sistema s, Scanner input) throws SistemaException, FimDaEntradaException {
        int conceito = Entrada.lerInteiro("Digite o conceito desejado (1 a 5): \n", input);
        List<Curso> cursos = s.cursosPorConceito(conceito);
        Entrada.imprimirResultadosConceito(s, conceito, cursos);
    }

    public static void relArea(Sistema s, Scanner input) throws FimDaEntradaException {
        Entrada.exibirAreas(s);
        String nomeArea = Entrada.lerLinha("Digite o nome da área: \n", input);
        Area area = s.buscarAreaNome(nomeArea);
        List<Curso> cursos = s.cursosPorArea(nomeArea);
        Entrada.imprimirResultadosArea(area, nomeArea, cursos);
    }

    public static void relIrregulares(Sistema s) {
        List<Aluno> alunos = s.alunosIrregulares();
        Entrada.imprimirIrregulares(s, alunos);
    }

    public static void imprimirResultadosConceito(Sistema s, int conceito, List<Curso> cursos) {
        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso com conceito " + conceito + " foi encontrado.\n");
            return;
        }
        System.out.println("Cursos com conceito " + conceito + ":");

        for (Curso c : cursos) {
            Area area = s.areaDoCurso(c);
            System.out.println(Entrada.descreverCurso(c) + " - Área: " + Entrada.descreverArea(area));
        }
    }

    public static void imprimirResultadosArea(Area area, String nomeArea, List<Curso> cursos) {
        if (area == null || cursos.isEmpty()) {
            System.out.println("Nenhum curso na área " + nomeArea + " foi encontrado.");
            return;
        }
        System.out.println("Conceitos dos cursos da área " + Entrada.descreverArea(area) + ":");
        for (Curso c : cursos) {
            System.out.printf(Locale.US, "%s - Média: %.2f - Conceito: %d%n",
                    Entrada.descreverCurso(c), c.calcularMedia(), c.calcularConceito());
        }
    }

    public static void imprimirIrregulares(Sistema s, List<Aluno> alunos) {
        System.out.println("Alunos irregulares com o ENADE: \n");
        for (Aluno a : alunos) {
            Curso curso = s.cursoAluno(a);
            System.out.println(a + " - CURSO: " + Entrada.descreverCurso(curso));
        }
    }

    private static String descreverArea(Area a) {
        return a.getNome() + " (" + a.getCodigo() + ")";
    }

    private static String descreverCurso(Curso c) {
        return c.getNome() + " (" + c.getCodigo() + ")";
    }

    private static void exibirAreas(Sistema s) {
        System.out.println("Áreas cadastradas: \n");
        for (Area a : s.getAreas()) {
            System.out.println(Entrada.descreverArea(a) + "\n");
        }
    }

    private static Curso lerCurso(Sistema s, Scanner input) throws ItemNaoEncontradoException, FimDaEntradaException {
        System.out.println("Cursos cadastrados: \n");
        for (Curso c : s.getCursos()) {
            System.out.println(Entrada.descreverCurso(c));
        }
        String codigo = Entrada.lerLinha("Digite o código do curso do aluno: \n", input);
        return s.obterCurso(codigo);
    }
}