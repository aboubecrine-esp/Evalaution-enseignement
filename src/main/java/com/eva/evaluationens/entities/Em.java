package com.eva.evaluationens.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.springframework.format.annotation.DateTimeFormat;

@Entity
public class Em implements Serializable {
	@Id
	private String codeEm;
	private String titreEM;
	//private String pole;
	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "codedpt")
	private Departement Dep;
	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn( name="cedeSemestre" )
	private Semestre semestre;
	private boolean lance=false;
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private Date date;
	private Float score;
	
	/*
	 * @OneToMany(targetEntity = Reponse.class,mappedBy = "codeEm") private
	 * List<Reponse> rep=new ArrayList<Reponse>();
	 */
	
	public Float getScore() {
		return score;
	}

	public void setScore(Float score) {
		this.score = score;
	}
	
	public boolean isLance() {
		return lance;
	}

	public void setLance(boolean lance) {
		this.lance = lance;
	}

	public Em() {
		super();
	}

	public Em(String codeEm, String titreEM, Departement dep, Semestre semestre) {
		super();
		this.codeEm = codeEm;
		this.titreEM = titreEM;
		this.Dep = dep;
		this.semestre = semestre;
	}

	public String getCodeEm() {
		return codeEm;
	}

	public void setCodeEm(String codeEm) {
		this.codeEm = codeEm;
	}

	public String getTitreEM() {
		return titreEM;
	}

	public void setTitreEM(String titreEM) {
		this.titreEM = titreEM;
	}

	/*
	 * public String getPole() { return pole; }
	 * 
	 * public void setPole(String pole) { this.pole = pole; }
	 */
	public Departement getDep() {
		return Dep;
	}

	public void setDep(Departement dep) {
		Dep = dep;
	}

	public Semestre getSemestre() {
		return semestre;
	}

	public void setSemestre(Semestre semestre) {
		this.semestre = semestre;
	}

	/*
	 * @Override public String toString() { return "Em [codeEm=" + codeEm +
	 * ", titreEM=" + titreEM + ", Dep=" + Dep + ", semestre=" + semestre + "]"; }
	 */

	
	  @Override public String toString() { return "" + codeEm + "date : "+date; }

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}
	 
	
}
