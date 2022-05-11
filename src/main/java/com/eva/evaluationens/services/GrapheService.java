package com.eva.evaluationens.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;

@Service
public class GrapheService {
	@Autowired
	private QuestionRepository questionRepository;
	@Autowired
	private ReponseRepository reponseRepository;
	@Autowired
	DepartementRepository departementRepository;
	@Autowired
	private Emrepository emrepository;
	
	
	public Float calculScoreEm(Em ElementModule) throws IOException {
	    String codeem;
		codeem = ElementModule.getCodeEm();
		List<Question> qsts = questionRepository.findAll();
		List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
		List<Reponse> listreponses = new ArrayList<Reponse>();
		listreponses = reponseRepository.chercherReponseByEm(ElementModule);

		int nbrEleves = 1;
		int nbrEleves2 =1;

	    int cfOui = 3;
	    int cfPOui=2;
	    int cfPNon=1; 
	    int cfNon=0;
	    
	    int score1;
		String oui ="oui";
	  // pour chaque categorie on associe la liste de scores des question(qs)s.
		
		Map<Categorie,ArrayList<Integer>> categoQsScoreList = new HashMap<Categorie,ArrayList<Integer>>() ;
		
		//pour chaque categorie on associe son score
		Map<Categorie,Float> categoScore = new HashMap<Categorie,Float>() ;

		
		for (Question q : qsts) {
			if (q.getCategid().getId() != 7) {
		       
				if(!categoQsScoreList.keySet().contains(q.getCategid()))
					categoQsScoreList.put(q.getCategid(), new ArrayList<Integer>());
			
				QuestionDto Qdto = new QuestionDto();
				int nbOui = 0;
				int nbPlutoOui = 0;
				int nbNon = 0;
				int nbPlutoNon = 0;
		
				for (Reponse r : listreponses) {
					String rep=r.getRep();
					if (r.getIdQuestion().getQuestion() == q.getQuestion()) {
						
						if (rep.equals(oui)) {
							nbOui++;
						}
						if (rep.equals("non")) {
							nbNon++;
						}
						if (rep.equals("plutôt non")) {
							nbPlutoNon++;
						}
						if (rep.equals("Plutôt oui")) {
							nbPlutoOui++;
						}
						
					}
				}
				nbrEleves2 = nbNon+nbOui+nbPlutoNon+nbPlutoOui ; 
				if(nbrEleves2!=0)nbrEleves = nbrEleves2 ;
				score1=nbOui*cfOui+nbPlutoOui*cfPOui+nbPlutoNon*cfPNon ;
				
				Qdto.setNbNon(nbNon);
				Qdto.setNbOui(nbOui);
				Qdto.setNbPlutoOui(nbPlutoOui);
				Qdto.setNbPlutotNon(nbPlutoNon);
				Qdto.setQuestion(q.getQuestion());
				Qdto.setCodeem(codeem);
				Qdto.setCategid(q.getCategid());
	            Qdto.setScoreQs(score1);
				listquestiondto.add(Qdto);
				
			
				categoQsScoreList.get(q.getCategid()).add(score1);
				
			}

			
		}


		float score = 0;
		for(int j=0;j<listquestiondto.size();j++ ) {
			score+=listquestiondto.get(j).getScoreQs();
		}
		
		
		score=score/(cfOui*listquestiondto.size()*nbrEleves);
		score*=100;
		ElementModule.setScore(score);
		return score;
		
	     }

		
	
	public Float qualiteGlobaledep(Departement dpt,Semestre semestre) throws IOException {
		
		Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
		Float qualiteGlobale=0f;
		 List<Em> listEm = new ArrayList<Em>();
	     listEm=emrepository.ListEmParDepSemestre(dpt, semestre);
	     for(int index=0;index<listEm.size();index++) {
	    	 Score_em.put(listEm.get(index).getCodeEm(), calculScoreEm(listEm.get(index)));
	     }
	     for(float x :Score_em.values()) {
	    	 qualiteGlobale+=x;
	     }
	     qualiteGlobale=qualiteGlobale/Score_em.values().size();
	     
	     return qualiteGlobale;
	}
	
public Float qualiteGlobaleTrans(Semestre semestre) throws IOException {
		
		Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
		Float qualiteGlobale=0f;
		 List<Em> listEm = new ArrayList<Em>();
	     listEm=emrepository.ListEmTrans(semestre);
	     for(int index=0;index<listEm.size();index++) {
	    	 Score_em.put(listEm.get(index).getCodeEm(), calculScoreEm(listEm.get(index)));
	     }
	     for(float x :Score_em.values()) {
	    	 qualiteGlobale+=x;
	     }
	     qualiteGlobale=qualiteGlobale/Score_em.values().size();
	     
	     return qualiteGlobale;
	}

public Float qualiteGlobaleST(Semestre semestre) throws IOException {
	
	Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
	Float qualiteGlobale=0f;
	 List<Em> listEm = new ArrayList<Em>();
     listEm=emrepository.ListEmStSemestre(semestre);
     for(int index=0;index<listEm.size();index++) {
    	 Score_em.put(listEm.get(index).getCodeEm(), calculScoreEm(listEm.get(index)));
     }
     for(float x :Score_em.values()) {
    	 qualiteGlobale+=x;
     }
     qualiteGlobale=qualiteGlobale/Score_em.values().size();
     
     return qualiteGlobale;
}

public Float qualiteGlobaleHE(Semestre semestre) throws IOException {
	
	Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
	Float qualiteGlobale=0f;
	 List<Em> listEm = new ArrayList<Em>();
     listEm=emrepository.ListEmHESemestre(semestre);
     for(int index=0;index<listEm.size();index++) {
    	 Score_em.put(listEm.get(index).getCodeEm(), calculScoreEm(listEm.get(index)));
     }
     for(float x :Score_em.values()) {
    	 qualiteGlobale+=x;
     }
     qualiteGlobale=qualiteGlobale/Score_em.values().size();
     
     return qualiteGlobale;
}
	
public Float qualiteGlobaleSemestre(Semestre semestre) throws IOException {
		
		Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
		Float qualiteGlobale=0f;
		 List<Em> listEm = new ArrayList<Em>();
	     listEm=emrepository.ListEmParSemestre(semestre);
	     for(int index=0;index<listEm.size();index++) {
	    	 Score_em.put(listEm.get(index).getCodeEm(), calculScoreEm(listEm.get(index)));
	     }
	     for(float x :Score_em.values()) {
	    	 qualiteGlobale+=x;
	     }
	     qualiteGlobale=qualiteGlobale/Score_em.values().size();
	     
	     return qualiteGlobale;
	}
	
		
	     
	}
	

