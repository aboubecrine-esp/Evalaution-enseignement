package com.eva.evaluationens.entities;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class ScoreEm implements Serializable{
	@Id
	private String codeEm;
	private String titreEM;
	private float score ;
	
	public ScoreEm() {
		super();
		// TODO Auto-generated constructor stub
	}
	public ScoreEm(String codeEm,String titreEm,float score) {
		super();
		this.codeEm=codeEm;
		this.score=score;
		this.titreEM=titreEm;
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
	public float getScore() {
		return score;
	}
	public void setScore(float score) {
		this.score = score;
	}
	
	  @Override public String toString() { return "score de " + codeEm +"est : " + score ; }

	
}
