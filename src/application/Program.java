package application;

import db.DB;
import model.dao.DaoFactory;
import model.dao.EmprestimoDao;
import model.dao.LeitorDao;
import model.dao.LivroDao;
import model.entities.Emprestimo;
import model.entities.Leitor;
import model.entities.Livro;
import model.services.EmprestimoService;
import model.services.LeitorService;
import model.services.LivroService;

import java.sql.Connection;
import java.util.List;

public class Program {
    static void main() {
        Connection connection = DB.getConnection();
        try{
            LivroDao livroDao = DaoFactory.createLivroDao(connection);
            LeitorDao leitorDao = DaoFactory.createLeitorDao(connection);
            EmprestimoDao emprestimoDao = DaoFactory.createEmprestimoDao(connection);

            LivroService livroService = new LivroService(livroDao);
            LeitorService leitorService = new LeitorService(leitorDao);
            EmprestimoService emprestimoService = new EmprestimoService(emprestimoDao, leitorService, livroService, connection);

            List<Livro> livros = livroService.listarTodos();
            List<Leitor> leitores = leitorService.listarTodos();
            List<Emprestimo> emprestimos = emprestimoService.listarTodos();

            int opcao;
            do{
                IO.println("\nOpções");
                IO.println("1 - Livro");
                IO.println("2 - Leitor");
                IO.println("3 - Empréstimo");
                IO.println("0 - Sair");

                opcao = Integer.parseInt(IO.readln("Digite uma opção: "));

                switch (opcao){
                    case 1 -> {
                        menuOpcoesLivroELeitor();
                        int segundaOpcao = Integer.parseInt(IO.readln("Digite uma opção: "));
                        switch (segundaOpcao){
                            case 1 -> {
                                Livro novoLivro = cadastrarLivro();
                                livroService.cadastrar(novoLivro);
                                IO.println("===== Novo livro cadastrado! =====");
                                livros = livroService.listarTodos();
                            }

                            case 2 ->{
                                livros = livroService.listarTodos();
                                imprimeIdETituloLivro(livros);
                                try{
                                    long id = Long.parseLong(IO.readln("Digite o id do registro desejado: "));
                                    Livro livro = livroService.buscarPorId(id);

                                    if(!livro.getSituacao()){
                                        livroService.ativar(id);
                                        IO.println("===== Status do livro com id %d alterado para ativo! =====".formatted(id));
                                        livros = livroService.listarTodos();
                                    }else{
                                        IO.println("===== O livro já se encontra ativo =====");
                                    }
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 3 -> {
                                livros = livroService.listarTodos();
                                imprimeIdETituloLivro(livros);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Livro livro = livroService.buscarPorId(id);

                                    if(livro.getSituacao()){
                                        livroService.desativar(id);
                                        IO.println("===== Status do livro com id %d alterado para desativado! =====".formatted(id));
                                        livros = livroService.listarTodos();
                                    }else{
                                        IO.println("===== O livro já se encontra inativo! =====");
                                    }
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 4 ->{
                                livros = livroService.listarTodos();
                                imprimeIdETituloLivro(livros);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Livro livro = livroService.buscarPorId(id);
                                    IO.println(livro);
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 5 -> {
                                livros = livroService.listarTodos();
                                imprimeListaLivros(livros);
                            }
                        }
                    }

                    case 2 -> {
                        menuOpcoesLivroELeitor();
                        int segundaOpcao = Integer.parseInt(IO.readln("Digite uma opção: "));
                        switch (segundaOpcao){
                            case 1 -> {
                                Leitor novoLeitor = cadastrarLeitor();
                                leitorService.cadastrar(novoLeitor);
                                IO.println("===== Novo leitor cadastrado! =====");
                                leitores = leitorService.listarTodos();
                            }

                            case 2 ->{
                                leitores = leitorService.listarTodos();
                                imprimeIdENomeLeitor(leitores);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Leitor leitor = leitorService.buscarPorId(id);

                                    if(!leitor.getSituacaoCadastro()){
                                        leitorService.ativar(id);
                                        IO.println("===== Status do leitor com id %d alterado para ativo! =====".formatted(id));
                                        leitores = leitorService.listarTodos();
                                    }else{
                                        IO.println("===== O leitor já se encontra ativo! =====");
                                    }
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 3 -> {
                                leitores = leitorService.listarTodos();
                                imprimeIdENomeLeitor(leitores);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Leitor leitor = leitorService.buscarPorId(id);

                                    if(leitor.getSituacaoCadastro()){
                                        leitorService.desativar(id);
                                        IO.println("===== Status do leitor com id %d alterado para desativado! =====".formatted(id));
                                        leitores = leitorService.listarTodos();
                                    }else{
                                        IO.println("===== O leitor já se encontra inativo! =====");
                                    }
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 4 ->{
                                leitores = leitorService.listarTodos();
                                imprimeIdENomeLeitor(leitores);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Leitor leitor = leitorService.buscarPorId(id);
                                    IO.println(leitor);
                                }catch(IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 5 -> {
                                leitores = leitorService.listarTodos();
                                imprimeListaLeitores(leitores);
                            }
                        }
                    }

                    case 3 -> {
                        menuOpcoesEmprestimo();
                        int segundaOpcao = Integer.parseInt(IO.readln("\nDigite uma opção: "));
                        switch (segundaOpcao){
                            case 1 -> {
                                try {
                                    livros = livroService.listarTodos();
                                    leitores = leitorService.listarTodos();
                                    Emprestimo novoEmprestimo = cadastrarEmprestimo(livroService, leitorService, livros, leitores);
                                    emprestimoService.cadastrar(novoEmprestimo);

                                    IO.println("===== Novo empréstimo cadastrado! =====");
                                    emprestimos = emprestimoService.listarTodos();
                                } catch (IllegalArgumentException | IllegalStateException e) {
                                    IO.println(e.getMessage());
                                }
                            }

                            case 2 -> {
                                emprestimos = emprestimoService.listarTodos();
                                imprimeIdLeitorELivro(emprestimos);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Emprestimo emprestimo = emprestimoService.buscarPorId(id);
                                    emprestimoService.renovaDataDeVencimento(id, emprestimo.getDataVencimento().plusDays(14));
                                    IO.println("===== Empréstimo de id " + id + " renovado! =====");
                                    emprestimos = emprestimoService.listarTodos();
                                }catch (IllegalArgumentException | IllegalStateException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 3 -> {
                                emprestimos = emprestimoService.listarTodos();
                                imprimeIdLeitorELivro(emprestimos);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    emprestimoService.devolucao(id);
                                    livros = livroService.listarTodos();
                                    IO.println("===== Empréstimo de id " + id + " devolvido! =====");
                                }catch (IllegalArgumentException | IllegalStateException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 4 -> {
                                emprestimos = emprestimoService.listarTodos();
                                imprimeIdLeitorELivro(emprestimos);
                                try{
                                    long id = Long.parseLong(IO.readln("\nDigite o id do registro desejado: "));
                                    Emprestimo emprestimo = emprestimoService.buscarPorId(id);
                                    IO.println(emprestimo);
                                }catch (IllegalArgumentException e){
                                    IO.println(e.getMessage());
                                }
                            }

                            case 5 -> {
                                emprestimos = emprestimoService.listarTodos();
                                imprimeListaEmprestimos(emprestimos);
                            }
                        }
                    }

                    case 0 -> IO.println("Saindo...");
                }
            }while (opcao != 0);
        }finally {
            DB.closeConnection();
        }
    }

    public static Leitor cadastrarLeitor(){
        String nome = IO.readln("\nInforme o nome do leitor: ");
        String email = IO.readln("Informe o email do leitor: ");
        String telefone = IO.readln("Informe o telefone do leitor: ");
        return  new Leitor(null, nome, email, telefone);
    }

    public static Livro cadastrarLivro(){
        String titulo = IO.readln("\nInforme o título do livro: ");
        String autor = IO.readln("Informe o autor do livro: ");
        String codigoISBN = IO.readln("Informe o código ISBN do livro: ");
        String categoria = IO.readln("Informe a categoria do livro: ");
        Integer anoPublicacao = Integer.parseInt(IO.readln("Informe o ano de publicação do livro: "));

        Livro livro = new Livro(null, titulo, autor, codigoISBN, categoria, anoPublicacao);

        Integer totalCopias = Integer.parseInt(IO.readln("Informe a quantidade total de cópias do livro: "));
        Integer copiasDisponiveis = Integer.parseInt(IO.readln("Informe a quantidade disponíveis de cópias do livro: "));

        livro.setTotalCopias(totalCopias);
        livro.setCopiasDisponiveis(copiasDisponiveis);

        return livro;
    }

    public static Emprestimo cadastrarEmprestimo(LivroService livroService, LeitorService leitorService, List<Livro> livros, List<Leitor> leitores){
        imprimeIdETituloLivro(livros);
        long idLivro = Long.parseLong(IO.readln("\nDigite o id do livro: "));
        Livro livro = livroService.buscarPorId(idLivro);

        imprimeIdENomeLeitor(leitores);
        long idLeitor = Long.parseLong(IO.readln("\nDigite o id do leitor: "));
        Leitor leitor = leitorService.buscarPorId(idLeitor);

        return new Emprestimo(null, leitor, livro);
    }

    public static void menuOpcoesLivroELeitor(){
        IO.println("\nMenu de opções:");
        IO.println("1 - Cadastrar");
        IO.println("2 - Ativação");
        IO.println("3 - Desativação");
        IO.println("4 - Buscar por id");
        IO.println("5 - Listar todos");
    }

    public static void menuOpcoesEmprestimo(){
        IO.println("\nMenu de opções:");
        IO.println("1 - Cadastrar");
        IO.println("2 - Renovar empréstimo");
        IO.println("3 - Devolver ");
        IO.println("4 - Buscar por id");
        IO.println("5 - Listar todos");
    }

    public static void imprimeListaLivros(List<Livro> livros){
        IO.println();
        for(Livro livro: livros){
            IO.println(livro);
        }
    }

    public static void imprimeListaLeitores(List<Leitor> leitores){
        IO.println();
        for(Leitor leitor: leitores){
            IO.println(leitor);
        }
    }

    public static void imprimeListaEmprestimos(List<Emprestimo> emprestimos){
        IO.println();
        for(Emprestimo emprestimo: emprestimos){
            IO.println(emprestimo);
        }
    }

    public static void imprimeIdETituloLivro(List<Livro> livros){
        IO.println();
        for(Livro livro : livros){
            IO.println("id: " + livro.getId() + ", título: " + livro.getTitulo());
        }
    }

    public static void imprimeIdENomeLeitor(List<Leitor> leitores){
        IO.println();
        for(Leitor leitor: leitores){
            IO.println("id: " + leitor.getId() + ", nome: " + leitor.getNome());
        }
    }

    public static void imprimeIdLeitorELivro(List<Emprestimo> emprestimos) {
        IO.println();

        for (Emprestimo emprestimo : emprestimos) {
            IO.println(
                    "ID: " + emprestimo.getId()
                            + ", leitor: " + emprestimo.getLeitor().getNome()
                            + ", livro: " + emprestimo.getLivro().getTitulo()
            );
        }
    }
}