package com.eva.evaluationens.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eva.evaluationens.entities.Semestre;

public interface SemestreRepository extends JpaRepository<Semestre, String>{
	@Query("select sem from  Semestre sem    where sem.codeSemestre like :x")
    public Semestre semById(@Param("x") String codeSem);

}
