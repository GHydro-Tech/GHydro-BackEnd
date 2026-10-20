package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.ExecucaoManejo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Collection;

@Repository
public interface ExecucaoManejoRepository extends JpaRepository<ExecucaoManejo, Long>{
    List<ExecucaoManejo> findAllByPlantioSetorPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);
}
