package com.eva.evaluationens.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dto.EmDto;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Reponse;

@Service
public class EmService {
	@Autowired
	ReponseRepository reponseRepository;
	@Autowired
	EtudiantRepository etudiantRepository;
	
	public List<EmDto> emsDto(List<Em> ems){
		List<EmDto> emDto = new ArrayList<EmDto>();
		for (Em em : ems) {
			EmDto emd = new EmDto();
			int repRecu = 0;
			int repAtt = 0;
			double pourcentage=0;
			emd.setCodeEm(em.getCodeEm());
			emd.setTitreEM(em.getTitreEM());
			emd.setDep(em.getDep());
			emd.setSemestre(em.getSemestre());
		
			List<Reponse> listreponses = new ArrayList<Reponse>();
			listreponses = reponseRepository.chercherReponseByEm(em);
			HashSet<Etudiant> listEtudiantRepRecu = new HashSet<Etudiant>();
			for (Reponse rep : listreponses) {
				listEtudiantRepRecu.add(rep.getMatriculEt());
			}
			repRecu = listEtudiantRepRecu.size();
			emd.setNbRepRecu(repRecu);
			if (em.getDep() != null) {
				List<Etudiant> listEtudiantRepAt = new ArrayList<Etudiant>();
				listEtudiantRepAt = etudiantRepository.listEtudiantparEmSpecia(em.getCodeEm());
				repAtt = listEtudiantRepAt.size();
				emd.setNbRepAtt(repAtt);
			}
			
			if (em.getDep() == null) {
				List<Etudiant> listEtudiantRepAt = new ArrayList<Etudiant>();
				listEtudiantRepAt = etudiantRepository.listEtudiantparEmTra(em.getCodeEm());
				repAtt = listEtudiantRepAt.size();
				emd.setNbRepAtt(repAtt);
			}
			if(repAtt!=0) {
			pourcentage=(repRecu*100)/repAtt;
			}
			pourcentage = Double.parseDouble(String.format("%.3f", pourcentage));
			String s=String.valueOf(pourcentage);  
			s=s+"%";
			emd.setPourcentage(s);
			emDto.add(emd);
		}
		return emDto;
		
	}
}
