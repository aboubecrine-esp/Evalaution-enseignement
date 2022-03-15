package com.eva.evaluationens.helper;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.eva.evaluationens.dao.CategorieRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.ScoreEmRepository;
import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;

public class ScoreCalculater {
	@Autowired
	private ScoreEmRepository scoreemrepository;
	@Autowired
	private QuestionRepository questionRepository;
	@Autowired
	private Emrepository emRepository;
	@Autowired
	private EtudiantRepository etudiantRepository;
	@Autowired
	private ReponseRepository reponseRepository;
	@Autowired
	private CategorieRepository categorieRepository;
       private Departement Dpt; 
	   private List<Categorie> listCategorie ;
	   private List<Em> listEm ;
   
	   public ScoreCalculater(Departement Dpt) {
		   this.Dpt=Dpt;
		   listEm =  Dpt.getEm();
		   
		  listCategorie = categorieRepository.findAll();
	   }

	public Departement getDpt() {
		return Dpt;
	}

	public void setDpt(Departement dpt) {
		Dpt = dpt;
	}

	public List<Categorie> getListCategorie() {
		return listCategorie;
	}

	public void setListCategorie(List<Categorie> listCategorie) {
		this.listCategorie = listCategorie;
	}

	public List<Em> getListEm() {
		return listEm;
	}

	public void setListEm(List<Em> listEm) {
		this.listEm = listEm;
	}
        
	   
	// get score categorie
	
	public Map<Em,Float> getAxeScore(Categorie axe){
		Map<Em,Float> map = new HashMap<Em,Float>();
		for(int j=0;j<listEm.size();j++) {
			
		
		List<Question> qsts = questionRepository.findAll();
		List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
		Em ElementModule = new Em();
		ElementModule = listEm.get(j);
		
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
				System.out.println(nbrEleves);
				score1=nbOui*cfOui+nbPlutoOui*cfPOui+nbPlutoNon*cfPNon ;
				
				Qdto.setNbNon(nbNon);
				Qdto.setNbOui(nbOui);
				Qdto.setNbPlutoOui(nbPlutoOui);
				Qdto.setNbPlutotNon(nbPlutoNon);
				Qdto.setQuestion(q.getQuestion());
				Qdto.setCodeem(ElementModule.getCodeEm());
				Qdto.setCategid(q.getCategid());
                Qdto.setScoreQs(score1);
				listquestiondto.add(Qdto);
				
			
				categoQsScoreList.get(q.getCategid()).add(score1);
				
			}

			
		}

		// calcul de score des categories
		
		
		   float  somme = 0  ;
		   
		   for(int i=0;i<categoQsScoreList.get(axe).size();i++) 
			somme += categoQsScoreList.get(axe).get(i) ;   
		   
			
		   float scoreAxe =somme/( categoQsScoreList.get(axe).size()*nbrEleves*cfOui  ); 
		   scoreAxe *=100 ;
		   categoScore.put(axe, scoreAxe);
		
		   map.put(ElementModule, scoreAxe);
		}
		
		return map;
			}
	
// calcul de score total des em
	
	public Map<Em,Float> getEmScore(){
		Map<Em,Float> map = new HashMap<Em,Float>();
		
		Map<Em,Float> map2 = new HashMap<Em,Float>();

        float score =0;
		for(int j=0;j<listEm.size();j++) {
			score=0;
              for(int i=0;i<listCategorie.size();i++) {
            	 map2=this.getAxeScore(listCategorie.get(i));
            	 score+=map2.get(listEm.get(j));
              }
            score /= 6;
            map.put(listEm.get(j), score);
		}
		
		return map;

		}	

	 public float scoreTotal() {
		 float score=0;
			Map<Em,Float> map = this.getEmScore();

			for(Em em:map.keySet()) score += map.get(em);
			score /= map.keySet().size();
			
		 return score;
	} 
}
