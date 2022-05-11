package com.eva.evaluationens.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.math3.linear.QRDecomposition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.eva.evaluationens.dao.CategorieRepository;
import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.ScoreEmRepository;
import com.eva.evaluationens.dto.*;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.ScoreEm;
import com.eva.evaluationens.helper.CryptageHelper;
import com.eva.evaluationens.helper.ScoreCalculater;


@Controller
@RequestMapping(value = "/Admin")
public class QuestionController {
	@Autowired
	DepartementRepository departementRepository;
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
		@RequestMapping(value = "/Indexquestion")
	private String Index(Model model) {
		List<Question> qsts = questionRepository.findAll();
		model.addAttribute("questions", qsts);
		return "questions";
	}

	@RequestMapping(value = "/BilanquestionParEm/{codeem}", method = RequestMethod.GET)
	private String Blan(Model model, @PathVariable(name = "codeem") String codeem) {
		List<Question> qsts = questionRepository.findAll();
		List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
		Em ElementModule = new Em();
		ElementModule = emRepository.FindById(codeem);
		model.addAttribute("codeem", codeem);
		model.addAttribute("titreEM", ElementModule.getTitreEM());
		List<Reponse> listreponses = new ArrayList<Reponse>();
		listreponses = reponseRepository.chercherReponseByEm(ElementModule);
		for(Reponse rep:listreponses) rep.setRep(CryptageHelper.decrypteMSG(rep.getRep()));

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

		// calcul de score des categories
		
		for(Categorie axe : categoQsScoreList.keySet()) {
		   float  somme = 0  ;
		   
		   for(int i=0;i<categoQsScoreList.get(axe).size();i++) {
			somme += categoQsScoreList.get(axe).get(i) ;   
		   }
			
		   float scoreAxe =somme/( categoQsScoreList.get(axe).size()*nbrEleves*cfOui  ); 
		   scoreAxe *=100 ;
		   categoScore.put(axe, scoreAxe);
		   System.out.println("scoreAxe :" + axe + "; " + scoreAxe );
		}
		
		
		
	
		
		
		model.addAttribute("listquestiondto", listquestiondto);
		// model.addAttribute("questions", qsts);
		List<Categorie> listCateg = categorieRepository.findAll();

		float score = 0;
		for(int i=0;i<listquestiondto.size();i++ ) {
			score+=listquestiondto.get(i).getScoreQs();
		}
		
		
		score=score/(cfOui*listquestiondto.size()*nbrEleves);
		score*=100;
		System.out.println("le score est : "+listquestiondto.size());

		
		model.addAttribute("scoreem",score);
		model.addAttribute("categ", listCateg);

		return "Bilanquestion";
	}
	@RequestMapping(value = "/BilanquestionParEmOuvert/{codeem}", method = RequestMethod.GET)
	private String BlanQuestionOuvert(Model model, @PathVariable(name = "codeem") String codeem) {
		List<Question> qsts = questionRepository.findAll();
		List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
		Em ElementModule = new Em();
		ElementModule = emRepository.FindById(codeem);
		model.addAttribute("codeem", codeem);
		model.addAttribute("titreEM", ElementModule.getTitreEM());
		List<Reponse> listreponses = new ArrayList<Reponse>();
		listreponses = reponseRepository.chercherReponseByEm(ElementModule);
		for(Reponse rep:listreponses) rep.setRep(CryptageHelper.decrypteMSG(rep.getRep()));

		String oui ="oui";
		for (Reponse r : listreponses) {
		for (Question q : qsts) {
			if (q.getCategid().getTitrecatg() == "ouvert") {
				
					String rep=r.getRep();
					if (r.getIdQuestion().getQuestion() == q.getQuestion()) {
						QuestionDto Qdto = new QuestionDto();
						
						Qdto.setRep(r.getRep());
						Qdto.setQuestion(q.getQuestion());
						Qdto.setCodeem(codeem);
						Qdto.setCategid(q.getCategid());
						listquestiondto.add(Qdto);
					}
				}
			 	
			}

		}
		
	
		
		
		
		
		model.addAttribute("listquestiondto", listquestiondto);
		List<Categorie> listCateg = categorieRepository.findAll();
  /*      List<Integer> listInt = new ArrayList<>();
        listInt.add(scoreEm);*/
		model.addAttribute("categ", listCateg);
	    
		
		return "Bilanquestion";
	}
}
