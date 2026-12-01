package model.dao.impl;

import db.DB;
import db.DbException;
import model.dao.EmprestimoDao;
import model.entities.Emprestimo;
import model.entities.Leitor;
import model.entities.Livro;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDaoJDBC implements EmprestimoDao {
    private final Connection connection;

    public EmprestimoDaoJDBC(Connection connection){
        this.connection = connection;
    }

    @Override
    public void insert(Emprestimo emprestimo) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "INSERT INTO loans "
                    + "(reader_id, book_id, loan_date, due_date, return_date) "
                    + "VALUES "
                    + "(?, ?, ?, ?, ?) ",
                    Statement.RETURN_GENERATED_KEYS
            );

            preparedStatement.setLong(1, emprestimo.getLeitor().getId());
            preparedStatement.setLong(2, emprestimo.getLivro().getId());
            preparedStatement.setObject(3, emprestimo.getDataEmprestimo());
            preparedStatement.setObject(4, emprestimo.getDataVencimento());
            preparedStatement.setObject(5, emprestimo.getDataLivroRetornou());

            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected > 0){
                ResultSet resultSet = preparedStatement.getGeneratedKeys();
                if(resultSet.next()){
                    Long id = resultSet.getLong(1);
                    emprestimo.setId(id);
                }
                DB.closeResultSet(resultSet);
            }else{
                throw new DbException("Unexpected error! No rows affected");
            }
        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void renewDueDate(Long id, LocalDate newDueDate) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement(
              "UPDATE loans "
              + "SET due_date = ? "
              + "WHERE id = ?"
            );

            preparedStatement.setObject(1, newDueDate);
            preparedStatement.setLong(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new DbException(
                        "Empréstimo com id %d não encontrado!".formatted(id)
                );
            }
        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void updateReturnDate(Long id, LocalDate returnDate) {
        PreparedStatement st = null;

        try {
            st = connection.prepareStatement(
                    "UPDATE loans SET return_date = ? WHERE id = ?"
            );

            st.setDate(1, java.sql.Date.valueOf(returnDate));
            st.setLong(2, id);

            st.executeUpdate();
        }
        catch (SQLException e) {
            throw new DbException("Erro ao atualizar a data de devolução." + e);
        }
        finally {
            DB.closeStatement(st);
        }
    }

    @Override
    public Emprestimo findById(Long id) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = connection.prepareStatement(
                    "SELECT " +
                            "l.id AS loan_id, " +
                            "l.reader_id AS loan_reader_id, " +
                            "l.book_id AS loan_book_id, " +
                            "l.loan_date, " +
                            "l.due_date, " +
                            "l.return_date, " +

                            "r.id AS reader_id, " +
                            "r.name AS reader_name, " +
                            "r.email AS reader_email, " +
                            "r.phone AS reader_phone, " +
                            "r.registration_date, " +
                            "r.active AS reader_active, " +

                            "b.id AS book_id, " +
                            "b.title AS book_title, " +
                            "b.author AS book_author, " +
                            "b.isbn AS book_isbn, " +
                            "b.category AS book_category, " +
                            "b.publication_year, " +
                            "b.total_copies, " +
                            "b.available_copies, " +
                            "b.active AS book_active " +

                            "FROM loans l " +
                            "INNER JOIN readers r ON l.reader_id = r.id " +
                            "INNER JOIN books b ON l.book_id = b.id " +
                            "WHERE l.id = ?"
            );

            preparedStatement.setLong(1, id);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                Livro livro = instantiateLivro(resultSet);
                Leitor leitor = instantiateLeitor(resultSet);
                Emprestimo emprestimo = instantiateEmprestimo(resultSet);
                emprestimo.setLivro(livro);
                emprestimo.setLeitor(leitor);
                return emprestimo;
            }
            return null;
        }catch (SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public List<Emprestimo> findAll() {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "SELECT " +
                            "l.id AS loan_id, " +
                            "l.reader_id AS loan_reader_id, " +
                            "l.book_id AS loan_book_id, " +
                            "l.loan_date, " +
                            "l.due_date, " +
                            "l.return_date, " +

                            "r.id AS reader_id, " +
                            "r.name AS reader_name, " +
                            "r.email AS reader_email, " +
                            "r.phone AS reader_phone, " +
                            "r.registration_date, " +
                            "r.active AS reader_active, " +

                            "b.id AS book_id, " +
                            "b.title AS book_title, " +
                            "b.author AS book_author, " +
                            "b.isbn AS book_isbn, " +
                            "b.category AS book_category, " +
                            "b.publication_year, " +
                            "b.total_copies, " +
                            "b.available_copies, " +
                            "b.active AS book_active " +

                            "FROM loans l " +
                            "INNER JOIN readers r ON l.reader_id = r.id " +
                            "INNER JOIN books b ON l.book_id = b.id"
            );

            resultSet = preparedStatement.executeQuery();
            List<Emprestimo> emprestimos = new ArrayList<>();

            while (resultSet.next()){
                Livro livro = instantiateLivro(resultSet);
                Leitor leitor = instantiateLeitor(resultSet);
                Emprestimo emprestimo = instantiateEmprestimo(resultSet);
                emprestimo.setLivro(livro);
                emprestimo.setLeitor(leitor);
                emprestimos.add(emprestimo);
            }
            return emprestimos;
        }catch (SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    private Livro instantiateLivro(ResultSet resultSet) throws SQLException {
        Livro livro = new Livro();

        livro.setId(resultSet.getLong("book_id"));
        livro.setTitulo(resultSet.getString("book_title"));
        livro.setAutor(resultSet.getString("book_author"));
        livro.setCodigoISBN(resultSet.getString("book_isbn"));
        livro.setCategoria(resultSet.getString("book_category"));
        livro.setAnoPublicacao(resultSet.getInt("publication_year"));
        livro.setTotalCopias(resultSet.getInt("total_copies"));
        livro.setCopiasDisponiveis(resultSet.getInt("available_copies"));
        livro.setSituacao(resultSet.getBoolean("book_active"));

        return livro;
    }

    private Leitor instantiateLeitor(ResultSet resultSet) throws SQLException {
        Leitor leitor = new Leitor();

        leitor.setId(resultSet.getLong("reader_id"));
        leitor.setNome(resultSet.getString("reader_name"));
        leitor.setEmail(resultSet.getString("reader_email"));
        leitor.setTelefone(resultSet.getString("reader_phone"));
        leitor.setDataRegistro(resultSet.getObject("registration_date", LocalDate.class));
        leitor.setSituacaoCadastro(resultSet.getBoolean("reader_active"));

        return leitor;
    }

    private Emprestimo instantiateEmprestimo(ResultSet resultSet) throws SQLException {
        Emprestimo emprestimo = new Emprestimo();

        emprestimo.setId(resultSet.getLong("loan_id"));
        emprestimo.setDataEmprestimo(resultSet.getObject("loan_date", LocalDate.class));
        emprestimo.setDataVencimento(resultSet.getObject("due_date", LocalDate.class));
        emprestimo.setDataLivroRetornou(resultSet.getObject("return_date", LocalDate.class));

        return emprestimo;
    }
}
