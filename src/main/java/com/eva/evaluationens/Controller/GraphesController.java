package com.eva.evaluationens.Controller;

import java.lang.Math;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.eva.evaluationens.dao.CategorieRepository;
import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.SemestreRepository;
import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;
import com.eva.evaluationens.services.GrapheService;

@Controller
public class GraphesController {
	@Autowired
	DepartementRepository dptR;
	@Autowired
	private Emrepository em;
	@Autowired
	private DepartementRepository departementRepository;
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
	@Autowired
	private SemestreRepository semestreRepository;
	@Autowired
	GrapheService grapheservice;
	
	
	@GetMapping("/Admin/BilanquestionParEm/graphes/{Codedpt}")
	public String graphe(Model model,@PathVariable(name = "Codedpt") String codedpt) throws IOException{
		Map<String,Map<String,Integer>> qualiteDepSemestre=new LinkedHashMap<String, Map<String,Integer>>();
		List<Semestre> semestres=new ArrayList<Semestre>();
		semestres=semestreRepository.findAll();
		List<Em> listEm = new ArrayList<Em>();
		Departement dpt = dptR.dptByIdDep(codedpt) ;
		boolean isSemestre1=false;
		float score;
		for(int i=0;i<semestres.size();i++) {
			Map<String, Integer> Score_em = new LinkedHashMap<String, Integer>();
			listEm=emRepository.ListEmParDepSemestre(dpt,semestres.get(i));
			String codeSemestre=semestres.get(i).getCodeSemestre();
			if(codeSemestre.equals("S1")) isSemestre1=true;
			for(int index=0;index<listEm.size();index++) {
		 		score=grapheservice.calculScoreEm(listEm.get(index));
		 		Score_em.put(listEm.get(index).getCodeEm(),Math.round(score));
		 		
		 	     }
			qualiteDepSemestre.put(codeSemestre, Score_em);
		}
		model.addAttribute("codeDpt", codedpt);
		model.addAttribute("isSemestre1", isSemestre1);
		int cont=1;
		for(String sem:qualiteDepSemestre.keySet()) {	
			model.addAttribute("sem"+cont, sem);
			model.addAttribute("sem"+cont+"Keys",qualiteDepSemestre.get(sem).keySet());
			model.addAttribute("sem"+cont+"Values",qualiteDepSemestre.get(sem).values());
			cont++;
		}
		return "graphes";
	}
	
/*	
@GetMapping("/Admin/BilanquestionParEm/graphes/{Codedpt}")
public String graphe(Model model,@PathVariable(name = "Codedpt") String codedpt){
	
	Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
	Semestre semestre=new Semestre();
	
	 Departement dpt = dptR.dptByIdDep(codedpt) ;
	 List<Em> listEm = new ArrayList<Em>();
     listEm=dpt.getEm();
     String codeem;
	
     Em ElementModule=new Em();
	
	
	
	
     for(int index=0;index<listEm.size();index++) {
    	 ElementModule = listEm.get(index);
    	 //semstre
    	 semestre=ElementModule.getSemestre();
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
			System.out.println(nbrEleves);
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
	
	Score_em.put(codeem, score);
	
     }

	
	
     ArrayList<String> affiche_codept= new ArrayList();     
     affiche_codept.add(codedpt);
     ArrayList<String> seme= new ArrayList();     
     seme.add(semestre.getCodeSemestre());
	
	model.addAttribute("keySet", Score_em.keySet());
	model.addAttribute("values", Score_em.values());
	model.addAttribute("codeDpt", affiche_codept);
	model.addAttribute("codeSm", seme);
	return "graphes";
}

*/

@GetMapping("/Admin/BilanquestionParEm/histo/{semes}")
public String histogrammeTrans(Model model,@PathVariable(name = "semes") String semes){
	
	Map<String, Integer> Score_em = new LinkedHashMap<String, Integer>();
	
	Semestre sem= new Semestre();
	sem= semestreRepository.semById(semes);
	List<Em> listEm = emRepository.ListEmTrans(sem);
	
	
     String codeem;
	
     Em ElementModule=new Em();
	
	
	
	
     for(int index=0;index<listEm.size();index++) {
    	 ElementModule = listEm.get(index);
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
			System.out.println(nbrEleves);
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
	for(int i=0;i<listquestiondto.size();i++ ) {
		score+=listquestiondto.get(i).getScoreQs();
	}
	
	
	score=score/(cfOui*listquestiondto.size()*nbrEleves);
	score*=100;
	
	Score_em.put(codeem, Math.round(score));
	
     }
	
	
	
	
	
	
	
	
	
	
    
     
     ArrayList<String> seme= new ArrayList();     
     seme.add(semes);
	
	model.addAttribute("keySet", Score_em.keySet());
	model.addAttribute("values", Score_em.values());
	model.addAttribute("codeSm", seme);
	return "histo";
}



@GetMapping("/Admin/BilanquestionParEm/Radar/{CodeEm}")
public String radar(Model model,@PathVariable(name = "CodeEm") String Codeem) {
	 Map<Categorie,ArrayList<Integer>> categoQsScoreList  ;
     Map<Categorie,Float> categoScore ;	        
     
     //Map<Categorie,Map<Em,Float>> axeEmScore = new HashMap<Categorie,Map<Em,Float>>() ;
     //Map<Categorie,Float> axeEmScore = new HashMap<Categorie,Float>() ;
     
     
		List<Question> qsts = questionRepository.findAll();
		List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
		Em ElementModule = new Em();
		List<Reponse> listreponses = new ArrayList<Reponse>();
		ElementModule= em.FindById(Codeem);
		
		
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
		
		 categoQsScoreList = new HashMap<Categorie,ArrayList<Integer>>() ;
		
		//pour chaque categorie on associe son score
		  categoScore = new HashMap<Categorie,Float>() ;

		
		
		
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
				Qdto.setCodeem(Codeem);
				Qdto.setCategid(q.getCategid());
             Qdto.setScoreQs(score1);
				listquestiondto.add(Qdto);
				
			
				categoQsScoreList.get(q.getCategid()).add(score1);
				
			}

			
		}

		// calcul de score des categories
		
		for(Categorie axe : categoQsScoreList.keySet()) {
			
			 float  somme = 0  ;
		   
		   for(int i=0;i<categoQsScoreList.get(axe).size();i++) {
			somme += categoQsScoreList.get(axe).get(i) ;   
		   }
			
		   float scoreAxe =somme/( categoQsScoreList.get(axe).size()*nbrEleves*cfOui  ); 
		   scoreAxe *=100 ; 
		   categoScore.put(axe, scoreAxe);
		   
		   
		}
		
		
         ArrayList<String> affiche_codeem= new ArrayList();  
         affiche_codeem.add(Codeem);
         
        
         ArrayList<String> categs= new ArrayList();  
         ArrayList<Float> scores= new ArrayList();  
      
        Long categid=(long) 1;
      
        
        while(categid<7) {
        	 
            for(Categorie categ:categoScore.keySet()) {
            	 if (categ.getId() == categid) {
            		 categs.add(categ.getTitrecatg());
            		 scores.add(categoScore.get(categ));
            	 }
            	 
             }
        	 
            categid++;
         }
         
         
         
         
		model.addAttribute("categoScore", scores);
		model.addAttribute("Categories", categs);
		model.addAttribute("codeEm", affiche_codeem);
     
	return "Radar";
}



}
