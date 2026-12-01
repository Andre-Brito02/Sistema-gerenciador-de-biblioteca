package model.dao;

import db.DB;
import model.dao.impl.EmprestimoDaoJDBC;
import model.dao.impl.LeitorDaoJDBC;
import model.dao.impl.LivroDaoJDBC;

import java.sql.Connection;

public class DaoFactory {
    public static LivroDao createLivroDao(Connection connection){
        return new LivroDaoJDBC(connection);
    }

    public static LeitorDao createLeitorDao(Connection connection){
        return new LeitorDaoJDBC(connection);
    }

    public static EmprestimoDao createEmprestimoDao(Connection connection){
        return new EmprestimoDaoJDBC(connection);
    }
}
