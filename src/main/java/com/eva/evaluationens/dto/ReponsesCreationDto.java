package com.eva.evaluationens.dto;

import java.util.ArrayList;
import java.util.List;

import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Reponse;

public class ReponsesCreationDto {
	private List<Reponse> reponses;
	private Long matricule;
	
	private String codeem;
	
	
	public Long getMatricule() {
		return matricule;
	}

	public void setMatricule(Long matricule) {
		this.matricule = matricule;
	}

	public String getCodeem() {
		return codeem;
	}

	public void setCodeem(String codeem) {
		this.codeem = codeem;
	}

	public List<Reponse> getReponses() {
		return reponses;
	}

	public void setReponses(List<Reponse> reponses) {
		this.reponses = reponses;
	}

	public ReponsesCreationDto(List<Reponse> reponses) {
		this.reponses = reponses;
	}

	public ReponsesCreationDto() {
		this.reponses = new ArrayList<>();
	}

	public void addReponse(Reponse rep) {
		this.reponses.add(rep);
	}
}
