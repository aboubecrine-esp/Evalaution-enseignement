package com.eva.evaluationens.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Semestre;

public interface Emrepository extends JpaRepository<Em, String>{
	@Query("select em from  Em em  ,  Etudiant et  where et.Dep=em.Dep and et.semestre=em.semestre and et.matricule like :x")
	public List<Em> ListEm(@Param("x") Long mat);
	
	@Query("select em from  Em em  ,  Etudiant et  where em.Dep=null and et.semestre=em.semestre  and et.matricule like :x")
	public List<Em> ListEmtransversal(@Param("x") Long mat);
	
	@Query("select em from  Em em    where em.codeEm like :x")
    public Em emByIdEm(@Param("x") String codeEm);
	
	@Query("select em from Em em where em.codeEm like :x")
	public Em FindById(@Param("x") String codeEm );
	
	@Query("select em from  Em em where em.Dep.Codedpt like :x")
	public List<Em> ListEmDptem(@Param("x") String codedpt);

@Query("select em from  Em em where em.Dep like :x")
public List<Em> ListEmDpt(@Param("x") Departement codedpt);

@Query("select em from  Em em where em.Dep=null and em.semestre like :x")
public List<Em> ListEmTrans(@Param("x") Semestre sem);

@Query("select em from  Em em where  em.semestre like :x")
public List<Em> ListEmParSemestre(@Param("x") Semestre sem);

@Query("select em from  Em em where  em.Dep like :dpt and em.semestre like :x")
public List<Em> ListEmParDepSemestre(@Param("dpt") Departement depart,@Param("x") Semestre sem);

@Query("select em from  Em em where  em.lance= TRUE")
public List<Em> ListEmLance();

@Query("select em from  Em em where  em.lance= FALSE")
public List<Em> ListEmNonLance();

@Query("select em from  Em em where  em.codeEm like 'ST%' and em.semestre like :x")
public List<Em> ListEmStSemestre(@Param("x") Semestre sem);

@Query("select em from  Em em where  em.codeEm like 'HE%' and em.semestre like :x")
public List<Em> ListEmHESemestre(@Param("x") Semestre sem);
}
