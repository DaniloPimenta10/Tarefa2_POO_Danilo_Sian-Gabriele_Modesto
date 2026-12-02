package aplicacao;

import dao.SistemaDAO;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Locale;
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

    /**
     * Se houver um arquivo input.txt na pasta em que o projeto está sendo executado,
     * define que o Scanner vai ler deste arquivo e não do teclado.
     * Se o arquivo não existir, define que o Scanner vai ler da entrada padrão (teclado)
     * NÃO ALTERE O ESTE CODIGO!!!!
     * @return Um objeto da classe Scanner de onde a entrada será lida
     */
    
    public static Scanner abrirEntrada() {
        Scanner input = null;
        try {
            // Se houver um arquivo input.txt, o Scanner vai ler dele.
            input = new Scanner(new FileInputStream("input.txt")).useLocale(Locale.US);
        } catch (FileNotFoundException e) {
            // Caso contrário, vai ler do teclado.
            // Locale.US para que o Java sempre leia double com "pontos" ao invés de "vírgulas"
            input = new Scanner(System.in).useLocale(Locale.US);
        }
        finally {
            return input;
        }
    }

    /**
     * Fecha o Scanner antes de sair do programa.
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     */
    public static void fecharEntrada(Scanner input) {
        input.close();
    }

    /**
     * Faz a leitura de uma linha inteira
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return Uma String contendo a linha que foi lida
     */
    public static String lerLinha(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma e retorna esta linha
        System.out.print(msg);
        String linha = input.nextLine();
        return linha;
    }

    /**
     * Faz a leitura de um número inteiro
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return O número digitado pelo usuário convertido para int
     */
    public static int lerInteiro(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma linha contendo um inteiro e retorna este inteiro
        String linha = Entrada.lerLinha(msg, input);
        return Integer.parseInt(linha);
    }

    /**
     * Faz a leitura de um double
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return O número digitado pelo usuário convertido para double
     */
    private static double lerDouble(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma linha contendo um double e retorna este double
        String linha = Entrada.lerLinha(msg, input);
        return Double.parseDouble(linha);
    }

    /**
     * Imprime o menu principal, lê a opção escolhida pelo usuário e retorna a opção selecionada.
     * @return Inteiro contendo a opção escolhida pelo usuário
     */
    public static int menu(Scanner input) {
        // Imprime o menu principal, lê a opção escolhida pelo usuário e retorna a opção selecionada.
        String msg = "*********************\n" +
                "Escolha uma opção:\n" +
                "1) Cadastro\n" +
                "2) Relatórios\n" +
                "0) Sair\n" +
                "*********************\n\n";

        int op = Entrada.lerInteiro(msg, input);

        while (op < 0 || op > 2) {
            System.out.println("Opção inválida. Tente novamente: ");
            op = Entrada.lerInteiro(msg, input);
        }

        return op;
    }

    public static void menu_cadastro(Sistema s, Scanner input) {
        String msg = "*********************\n" +
                "1) Cadastrar Área\n" +
                "2) Cadastrar Curso\n" +
                "3) Cadastrar Aluno Ingressante\n" +
                "4) Cadastrar Aluno Concluinte\n" +
                "5) Cadastrar Resposta de Questionário\n" +
                "6) Cadastrar Resultado de Prova\n" +
                "0) Voltar\n" + 
                "*********************\n\n";

        int op = Entrada.lerInteiro(msg, input);

        if (op == 0) return;

        switch(op) {
            case 1:
                Entrada.cadArea(s, input);
                break;
            case 2:
                Entrada.cadCurso(s, input);
                break;
            case 3:
                Entrada.cadIngressante(s, input);
                break;
            case 4:
                Entrada.cadConcluinte(s, input);
                break;
            case 5:
                Entrada.cadResposta(s, input);
                break;
            case 6:
                Entrada.cadProva(s, input);
                break;
            default:
                System.out.println("Opção Inválida.");
        }

    }

    public static void cadArea(Sistema s, Scanner input) {
        String nome = Entrada.lerLinha("Digite o nome da área: \n", input);
        String codigo = Entrada.lerLinha("Digite o código da área: \n", input);

        s.cadastrarArea(new Area(nome, codigo));
        SistemaDAO.salvar(s);
        System.out.println("Área cadastrada com sucesso!\n ");
    }

    public static void cadCurso(Sistema s, Scanner input) {
        String nome = Entrada.lerLinha("Digite o nome do curso: \n", input);
        String codigo = Entrada.lerLinha("Digite o código do curso: \n\n", input);

        Entrada.exibirAreas(s);
        String codArea = Entrada.lerLinha("Digite o código da área do curso: \n\n", input);

        Area area = s.buscarAreaCodigo(codArea);
        if (area == null) {
            System.out.println("Área não encontrada.\n");
            return;
        }

        s.cadastrarCurso(new Curso(codigo, nome), area);
        SistemaDAO.salvar(s);
        System.out.println("Curso cadastrado com sucesso!\n");
    }

    public static void cadIngressante(Sistema s, Scanner input) {
        String nome = Entrada.lerLinha("Digite o nome do ingressante: \n", input);
        String matricula = Entrada.lerLinha("Digite a matrícula do ingressante: \n", input);
        int semestre = Entrada.lerInteiro("Digite o semestre de ingresso: \n", input);

        Curso curso = Entrada.lerCurso(s, input);
        if (curso == null) {
            System.out.println("Curso não encontrado.\n");
            return;
        }

        s.cadastrarAluno(new Ingressante(nome, matricula, semestre), curso);
        SistemaDAO.salvar(s);
        System.out.println("Aluno ingressante cadastrado com sucesso!\n");
    }

    public static void cadConcluinte(Sistema s, Scanner input) {
        String nome = Entrada.lerLinha("Digite o nome do concluinte: \n", input);
        String matricula = Entrada.lerLinha("Digite a matrícula do concluinte: \n", input);

        Curso curso = Entrada.lerCurso(s, input);
        if (curso == null) {
            System.out.println("Curso não encontrado.\n");
            return;
        }

        s.cadastrarAluno(new Concluinte(nome, matricula), curso);
        SistemaDAO.salvar(s);
        System.out.println("Aluno concluinte cadastrado com sucesso!\n");
    }

    public static void cadResposta(Sistema s, Scanner input) {
        System.out.println("Alunos cadastrados: ");
        for (Aluno a : s.getAlunos()) {
            if (!a.isQuestionarioRespondido()) {
                System.out.println(a);
            }
        }

        String matricula = Entrada.lerLinha("Digite a matrícula do aluno que respondeu ao questionário: \n\n", input);
        Aluno aluno = s.buscarAluno(matricula);
        if (aluno == null) {
            System.out.println("Aluno não encontrado. \n");
            return;
        }

        aluno.cadastrarResposta();
        SistemaDAO.salvar(s);
        System.out.println("Resposta cadastrada com sucesso!");
    }

    public static void cadProva(Sistema s, Scanner input) {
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

        Aluno aluno = s.buscarAluno(matricula);
        if (aluno instanceof Concluinte) {
            ((Concluinte) aluno).cadastrarProva(n1, n2);
            SistemaDAO.salvar(s);
            System.out.println("Prova cadastrada com sucesso!\n");
        } else {
            System.out.println("Concluinte não encontrado.\n");
        }
    }

    public static void menu_relatorio(Sistema s, Scanner input) {
        String msg = "*********************\n" +
                "1) Listar Resultados por Conceito\n" +
                "2) Listar Resultados por Área\n" +
                "3) Listar Alunos Irregulares\n" +
                "0) Voltar\n" + 
                "*********************\n\n";

        int op = Entrada.lerInteiro(msg, input);

        if (op == 0) return;

        switch(op) {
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
                System.out.println("Opção Inválida.");
        }
    }

    public static void relConceito(Sistema s, Scanner input) {
        int conceito = Entrada.lerInteiro("Digite o conceito desejado (1 a 5): \n", input);
        List<Curso> cursos = s.cursosPorConceito(conceito);
        Entrada.imprimirResultadosConceito(s, conceito, cursos);
    }

    public static void relArea(Sistema s, Scanner input) {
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
        System.out.println("Cursos com conceito " + conceito + ": ");

        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso com conceito " + conceito + " encontrado. \n");
            return;
        }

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
        System.out.println("Conceitos dos cursos da área " + Entrada.descreverArea(area) + ": \n");
        for (Curso c : cursos) {
            System.out.printf(Locale.US, "%s - Média: %.2f - Conceito: %d%n%n",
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
        return c.getNome() + "(" + c.getCodigo() + ")";
    }

    private static void exibirAreas(Sistema s) {
        System.out.println("Áreas cadastradas: \n");
        for (Area a : s.getAreas()) {
            System.out.println(Entrada.descreverArea(a) + "\n");
        }
    }

    private static Curso lerCurso(Sistema s, Scanner input) {
        System.out.println("Cursos cadastrados: \n");
        for (Curso c : s.getCursos()) {
            System.out.println(Entrada.descreverCurso(c));
        }
        String codigo = Entrada.lerLinha("Digite o código do curso do aluno: \n", input);
        return s.buscarCurso(codigo);
    }
}