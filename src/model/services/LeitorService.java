package model.services;

import model.dao.LeitorDao;
import model.entities.Leitor;

import java.util.List;

public class LeitorService {
    private final LeitorDao leitorDao;

    public LeitorService(LeitorDao leitorDao){
        this.leitorDao = leitorDao;
    }

    public void cadastrar(Leitor leitor){
        leitorDao.insert(leitor);
    }

    public void atualizar(Leitor leitor){
        buscarPorId(leitor.getId());
        leitorDao.update(leitor);
    }

    public void desativar(Long id){
        buscarPorId(id);
        leitorDao.updateSituacao(id, false);
    }

    public void ativar(Long id){
        buscarPorId(id);
        leitorDao.updateSituacao(id, true);
    }

    public Leitor buscarPorId(Long id){
        Leitor leitor = leitorDao.findById(id);

        if (leitor == null) {
            throw new IllegalArgumentException("Não foi encontrado registro com id %d!".formatted(id));
        }

        return leitor;
    }

    public List<Leitor> listarTodos(){
        return leitorDao.findAll();
    }
}
