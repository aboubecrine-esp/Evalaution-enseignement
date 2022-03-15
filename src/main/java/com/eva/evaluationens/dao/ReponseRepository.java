package com.eva.evaluationens.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Reponse;

public interface ReponseRepository extends JpaRepository<Reponse, Long>{

	@Query("select rep from  Reponse rep where rep.matriculEt like :x")
	public List<Reponse>  ListReponseByET(@Param("x") Etudiant mat);
	@Query("select r from  Reponse r where r.codeEm like :em")
	public List<Reponse> chercherReponseByEm(@Param("em") Em em);
}
