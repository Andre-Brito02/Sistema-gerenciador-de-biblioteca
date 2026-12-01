package model.dao.impl;

import db.DB;
import db.DbException;
import model.dao.LeitorDao;
import model.entities.Leitor;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LeitorDaoJDBC implements LeitorDao {
    private final Connection connection;

    public LeitorDaoJDBC(Connection connection){
        this.connection = connection;
    }

    @Override
    public void insert(Leitor leitor) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "INSERT INTO readers "
                    + "(name, email, phone, registration_date, active) "
                    + "VALUES "
                    + "(?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            preparedStatement.setString(1, leitor.getNome());
            preparedStatement.setString(2, leitor.getEmail());
            preparedStatement.setString(3, leitor.getTelefone());
            preparedStatement.setObject(4, leitor.getDataRegistro());
            preparedStatement.setBoolean(5, leitor.getSituacaoCadastro());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet resultSet = preparedStatement.getGeneratedKeys();
                if(resultSet.next()){
                    Long id = resultSet.getLong(1);
                    leitor.setId(id);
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
    public void update(Leitor leitor) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement(
                    "UPDATE readers "
                    + "SET name = ?, email = ?, phone = ?, registration_date = ?, active = ? "
                    + "WHERE id = ?"
            );

            preparedStatement.setString(1, leitor.getNome());
            preparedStatement.setString(2, leitor.getEmail());
            preparedStatement.setString(3, leitor.getTelefone());
            preparedStatement.setObject(4, leitor.getDataRegistro());
            preparedStatement.setBoolean(5, leitor.getSituacaoCadastro());
            preparedStatement.setLong(6, leitor.getId());

            preparedStatement.executeUpdate();
        }catch(SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }

    @Override
    public void updateSituacao(Long id, boolean ativo) {
        PreparedStatement preparedStatement = null;

        try{
            preparedStatement = connection.prepareStatement("UPDATE readers SET active = ? WHERE id = ?");

            preparedStatement.setBoolean(1, ativo);
            preparedStatement.setLong(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected == 0){
                throw new DbException("Leitor não encontrado com id: %d".formatted(id));
            }
        } catch (SQLException e) {
            throw new DbException(e.getMessage());
        }finally {
            DB.closeStatement(preparedStatement);
        }
    }


    @Override
    public Leitor findById(Long id) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement("SELECT * FROM readers WHERE id = ?");
            preparedStatement.setLong(1, id);
            resultSet = preparedStatement.executeQuery();

            if(resultSet.next()){
                Leitor leitor = instantiateLeitor(resultSet);
                return leitor;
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
    public List<Leitor> findAll() {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            preparedStatement = connection.prepareStatement("SELECT * FROM readers ORDER BY id");
            resultSet = preparedStatement.executeQuery();

            List<Leitor> leitores = new ArrayList<>();

            while(resultSet.next()){
                Leitor leitor = instantiateLeitor(resultSet);
                leitores.add(leitor);
            }

            return leitores;
        }catch (SQLException e){
            throw new DbException(e.getMessage());
        }finally {
            DB.closeResultSet(resultSet);
            DB.closeStatement(preparedStatement);
        }
    }

    private Leitor instantiateLeitor(ResultSet resultSet) throws SQLException{
            Leitor leitor = new Leitor();
            leitor.setId(resultSet.getLong("id"));
            leitor.setNome(resultSet.getString("name"));
            leitor.setEmail(resultSet.getString("email"));
            leitor.setTelefone(resultSet.getString("phone"));
            leitor.setDataRegistro(resultSet.getObject("registration_date", LocalDate.class));
            leitor.setSituacaoCadastro(resultSet.getBoolean("active"));
            return leitor;
    }
}
