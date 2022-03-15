package com.eva.evaluationens.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;

public interface DepartementRepository extends JpaRepository<Departement, String>{
	@Query("select dp from  Departement dp    where dp.Codedpt like :x")
    public Departement dptByIdDep(@Param("x") String code);

}
