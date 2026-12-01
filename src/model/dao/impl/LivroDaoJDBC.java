package model.dao.impl;

import db.DB;
import db.DbException;
import model.dao.LivroDao;
import model.entities.Livro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroDaoJDBC implements LivroDao {
    private final Connection connection;

    public LivroDaoJDBC(Connection connection){
        this.connection = connection;
    }

    @Override
    public void insert(Livro livro) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "INSERT INTO books "
                            + "(title, author, isbn, category, publication_year, total_copies, available_copies) "
                            + "VALUES "
                            + "(?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            preparedStatement.setString(1, livro.getTitulo());
            preparedStatement.setString(2, livro.getAutor());
            preparedStatement.setString(3, livro.getCodigoISBN());
            preparedStatement.setString(4, livro.getCategoria());
            preparedStatement.setInt(5, livro.getAnoPublicacao());
            preparedStatement.setInt(6, livro.getTotalCopias());
            preparedStatement.setInt(7, livro.getCopiasDisponiveis());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                resultSet = preparedStatement.getGeneratedKeys();
                if(resultSet.next()){
                    Long id = resultSet.getLong(1);
                    livro.setId(id);
                }
            }else{
                throw new DbException("Unexpected error! No rows affected");
            }

        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void update(Livro livro) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "UPDATE books "
                    + "SET title = ?, author = ?, isbn = ?, category = ?, publication_year = ?, total_copies = ?, available_copies = ? "
                    + "WHERE id = ?"
            );

            preparedStatement.setString(1, livro.getTitulo());
            preparedStatement.setString(2, livro.getAutor());
            preparedStatement.setString(3, livro.getCodigoISBN());
            preparedStatement.setString(4, livro.getCategoria());
            preparedStatement.setInt(5, livro.getAnoPublicacao());
            preparedStatement.setInt(6, livro.getTotalCopias());
            preparedStatement.setInt(7, livro.getCopiasDisponiveis());
            preparedStatement.setLong(8, livro.getId());

            preparedStatement.executeUpdate();
        }catch (SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void updateSituacao(Long id, boolean ativo) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement("UPDATE books SET active = ? where id = ?");
            preparedStatement.setBoolean(1, ativo);
            preparedStatement.setLong(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected == 0){
                throw new DbException("Livro não encontrado com id: %d".formatted(id));
            }
        } catch (SQLException e) {
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void updateCopiaDisponiveis(Long id, int qtd) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement("UPDATE books SET available_copies = ? WHERE id = ?");
            preparedStatement.setInt(1, qtd);
            preparedStatement.setLong(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected == 0){
                throw new DbException("Livro com id %d não encontrado!".formatted(id));
            }
        }catch (SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            preparedStatement = connection.prepareStatement(
                    "SELECT EXISTS (SELECT 1 FROM books WHERE isbn = ?)"
            );

            preparedStatement.setString(1, isbn);
            resultSet = preparedStatement.executeQuery();

            if(resultSet.next()){
                return resultSet.getBoolean(1);
            }

            return false;
        } catch (SQLException e) {
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public Livro findById(Long id) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "SELECT * FROM books WHERE id = ?"
            );

            preparedStatement.setLong(1, id);
            resultSet = preparedStatement.executeQuery();

            if(resultSet.next()){
                Livro livro = instantiateLivro(resultSet);
                return livro;
            }
            return null;
        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally{
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public List<Livro> findAll() {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "SELECT * FROM books ORDER BY id"
            );
            resultSet = preparedStatement.executeQuery();

            List<Livro> livros = new ArrayList<>();

            while(resultSet.next()){
                Livro livro = instantiateLivro(resultSet);
                livros.add(livro);
            }

            return livros;
        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    private Livro instantiateLivro(ResultSet resultSet) throws SQLException {
        Livro livro = new Livro();

        livro.setId(resultSet.getLong("id"));
        livro.setTitulo(resultSet.getString("title"));
        livro.setAutor(resultSet.getString("author"));
        livro.setCodigoISBN(resultSet.getString("isbn"));
        livro.setCategoria(resultSet.getString("category"));
        livro.setAnoPublicacao(resultSet.getInt("publication_year"));
        livro.setTotalCopias(resultSet.getInt("total_copies"));
        livro.setCopiasDisponiveis(resultSet.getInt("available_copies"));
        livro.setSituacao(resultSet.getBoolean("active"));

        return livro;
    }
}
