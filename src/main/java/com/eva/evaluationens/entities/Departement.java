package com.eva.evaluationens.entities;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class Departement implements Serializable {
	@Id
	private String Codedpt;
	private String titreDpt;
	private String pole;
	//private Map<Semestre, Float> qualiteGlobale;
	@OneToMany(mappedBy = "Dep")
	List<Em> em;

	public List<Em> getEm() {
		return em;
	}

	public String getCodedpt() {
		return Codedpt;
	}

	public void setCodedpt(String codedpt) {
		Codedpt = codedpt;
	}

	public String getTitreDpt() {
		return titreDpt;
	}

	public void setTitreDpt(String titreDpt) {
		this.titreDpt = titreDpt;
	}

	public Departement(String codedpt, String titreDpt) {
		super();
		
		Codedpt = codedpt;
		this.titreDpt = titreDpt;
	}

	public Departement() {
		super();
		
	}
	
	public String getPole() {
		return pole;
	}

	public void setPole(String pole) {
		this.pole = pole;
	}

	@Override
	public String toString() {
		return "" + Codedpt;
	}
	/*
	public Map<Semestre, Float> getQualiteGlobale() {
		return qualiteGlobale;
	}

	public void setQualiteGlobale(Map<Semestre, Float> qualiteGlobale) {
		this.qualiteGlobale = qualiteGlobale;
	}
	public void addQualiteGlobale(Semestre semestre,Float score) {
		this.qualiteGlobale.put(semestre, score);
	}*/
	
}
