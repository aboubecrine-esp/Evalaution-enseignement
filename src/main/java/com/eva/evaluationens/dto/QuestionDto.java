package com.eva.evaluationens.dto;

import com.eva.evaluationens.entities.Categorie;

public class QuestionDto {
	private int nbOui;
	private int nbPlutoOui;
	private int nbNon;
	private int nbPlutotNon;
	private String Question;
	private String codeem;
	private Categorie categid;
	private String rep;
	private int scoreQs;
	public String getRep() {
		return rep;
	}

	public void setRep(String rep) {
		this.rep = rep;
	}

	
	public Categorie getCategid() {
		return categid;
	}

	public void setCategid(Categorie categid) {
		this.categid = categid;
	}

	public String getCodeem() {
		return codeem;
	}

	public void setCodeem(String codeem) {
		this.codeem = codeem;
	}

	public int getNbOui() {
		return nbOui;
	}

	public void setNbOui(int nbOui) {
		this.nbOui = nbOui;
	}

	public int getNbPlutoOui() {
		return nbPlutoOui;
	}

	public void setNbPlutoOui(int nbPlutoOui) {
		this.nbPlutoOui = nbPlutoOui;
	}

	public int getNbNon() {
		return nbNon;
	}

	public void setNbNon(int nbNon) {
		this.nbNon = nbNon;
	}

	public int getNbPlutotNon() {
		return nbPlutotNon;
	}

	public void setNbPlutotNon(int nbPlutotNon) {
		this.nbPlutotNon = nbPlutotNon;
	}

	public String getQuestion() {
		return Question;
	}

	public void setQuestion(String question) {
		Question = question;
	}

	public QuestionDto(int nbOui, int nbPlutoOui, int nbNon, int nbPlutotNon, String question) {
		super();
		this.nbOui = nbOui;
		this.nbPlutoOui = nbPlutoOui;
		this.nbNon = nbNon;
		this.nbPlutotNon = nbPlutotNon;
		Question = question;
	}

	public QuestionDto() {
		super();
	}

	public int getScoreQs() {
		return scoreQs;
	}

	public void setScoreQs(int scoreQs) {
		this.scoreQs = scoreQs;
	}

}
