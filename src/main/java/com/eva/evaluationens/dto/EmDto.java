package com.eva.evaluationens.dto;

import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Semestre;

public class EmDto {
	
	
		private String codeEm;
		private String titreEM;
		private Departement dep;
		private Semestre semestre;
		private String pourcentage;
		private int nbRepRecu;
		private int nbRepAtt;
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
		public Departement getDep() {
			return dep;
		}
		public void setDep(Departement dep) {
			this.dep = dep;
		}
		public Semestre getSemestre() {
			return semestre;
		}
		public void setSemestre(Semestre semestre) {
			this.semestre = semestre;
		}
	
		
		
		
		public String getPourcentage() {
			return pourcentage;
		}
		public void setPourcentage(String pourcentage) {
			this.pourcentage = pourcentage;
		}
		
		public EmDto() {
			super();
		}
		public int getNbRepRecu() {
			return nbRepRecu;
		}
		public void setNbRepRecu(int nbRepRecu) {
			this.nbRepRecu = nbRepRecu;
		}
		public int getNbRepAtt() {
			return nbRepAtt;
		}
		public void setNbRepAtt(int nbRepAtt) {
			this.nbRepAtt = nbRepAtt;
		}
		public EmDto(String codeEm, String titreEM, Departement dep, Semestre semestre, String pourcentage,
				int nbRepRecu, int nbRepAtt) {
			super();
			this.codeEm = codeEm;
			this.titreEM = titreEM;
			this.dep = dep;
			this.semestre = semestre;
			this.pourcentage = pourcentage;
			this.nbRepRecu = nbRepRecu;
			this.nbRepAtt = nbRepAtt;
		}
	
	
}
