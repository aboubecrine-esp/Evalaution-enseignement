package com.eva.evaluationens.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;

public interface EtudiantRepository extends JpaRepository<Etudiant ,Long>{
	@Query("select e from Etudiant e where e.email like :x")
	public List<Etudiant> chercheEtudiants(@Param("x") String eml );
	@Query("select e from Etudiant e where e.matricule like :x")
	public List<Etudiant> chercheEtudiantsbymat(@Param("x") Long mat );
	@Query("select e from Etudiant e where e.matricule like :x")
	public Etudiant FindById(@Param("x") Long mat );
	@Query("select e from Etudiant e where e.email like :email")
	public Etudiant chercherEtudiantByEmail(@Param("email") String email);
	@Query("select et from   Etudiant et ,Em em  where et.Dep=em.Dep and et.semestre=em.semestre and em.codeEm like :codeEm")
	public List<Etudiant> listEtudiantparEmSpecia(@Param("codeEm") String codeEm);
	@Query("select et from   Etudiant et ,Em em  where em.Dep=null and et.semestre=em.semestre  and em.codeEm like :codeEm")
	public List<Etudiant> listEtudiantparEmTra(@Param("codeEm") String codeEm);
	@Query("select et from   Etudiant et  where et.Dep like :dpt")
	public List<Etudiant> listEtudiantparDep(@Param("dpt") Departement dpt);
	@Query("select et from   Etudiant et  where et.semestre like :sem")
	public List<Etudiant> listEtudiantparSem(@Param("sem") Semestre sem);
	@Query("select et from   Etudiant et  where et.semestre like :sem")
	public List<Etudiant> listEtudiantparDepSem(@Param("sem") Semestre sem);
	
	
	}
