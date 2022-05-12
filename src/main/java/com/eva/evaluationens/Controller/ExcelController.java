package com.eva.evaluationens.Controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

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
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;
import com.eva.evaluationens.helper.CryptageHelper;
import com.eva.evaluationens.helper.DownloadQuestion;
import com.eva.evaluationens.helper.DownloadScores;
import com.eva.evaluationens.helper.EtudiantsExporter;
import com.eva.evaluationens.helper.ExcelUploader;
import com.eva.evaluationens.helper.ReponseExcelExporter;
import com.eva.evaluationens.services.ExcelService;
@Controller
public class ExcelController {
	private String fileLocation;
	// Excel

		@Autowired
		ExcelService fileService;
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
				
		@PostMapping("/Admin/uploadFileEtudiant")
		public String uploadFileEtudiant (Model model, @RequestParam("file") MultipartFile file)throws IOException {
			String message = "";

			if (ExcelUploader.hasExcelFormat(file)) {
				
					fileService.saveExcelEtudiant(file);

					message = "Uploaded the file successfully: " + file.getOriginalFilename();
					model.addAttribute("Message", message);
					return "excel";
			}
					

			message = "Please upload an excel file!";
			model.addAttribute("Message", message);
			return "excel";
		}
		@PostMapping("/Admin/uploadFileEm")
		public String uploadFileEm (Model model, @RequestParam("file") MultipartFile file)throws IOException {
			String message = "";

			if (ExcelUploader.hasExcelFormat(file)) {
				
					fileService.saveExcelEm(file);

					message = "Uploaded the file successfully: " + file.getOriginalFilename();
					model.addAttribute("Message", message);
					return "excel";
			}
					

			message = "Please upload an excel file!";
			model.addAttribute("Message", message);
			return "excel";
		}
		@GetMapping("/tutorials")
		public ResponseEntity<List<Etudiant>> getAllTutorials() {
			try {
				List<Etudiant> tutorials = fileService.getAllTutorials();

				if (tutorials.isEmpty()) {
					return new ResponseEntity<>(HttpStatus.NO_CONTENT);
				}

				return new ResponseEntity<>(tutorials, HttpStatus.OK);
			} catch (Exception e) {
				return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}
		// finExcel
		/*@GetMapping("/Admin/download/reponses.xlsx/{codeem}")
	    public void downloadCsv(HttpServletResponse response,@PathVariable(name = "codeem") String codeem) throws IOException {
	        response.setContentType("application/octet-stream");
	        response.setHeader("Content-Disposition", "attachment; filename=reponses.xlsx");
	        List<Reponse> reps = reponseRepository.chercherreponseByEm(em.emByIdEm(codeem));
	        ByteArrayInputStream stream = ReponseExcelExporter.ReponseListToExcelFile(reps);
	        IOUtils.copy(stream, response.getOutputStream());
	    }*/
		
		
		@GetMapping("/Admin/download/reponsesQuestion.xlsx/{codeem}")
	    public void downloadRepons(HttpServletResponse response,@PathVariable(name = "codeem") String codeem) throws IOException {
	        response.setContentType("application/octet-stream");
	        String s=codeem;
	        response.setHeader("Content-Disposition", "attachment; filename=\"" +s + "."+"xlsx"+"\"");
	      //  \"" +s + "."+"xlsx"+"\""
	       // filename=\"" +s + "."+"xlsx"+"\"");
	        //List<Reponse> reps = reponseRepository.chercherreponseByEm(em.emByIdEm(codeem));
	    
	    	List<Question> qsts = questionRepository.findAll();
			List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
			Em ElementModule = new Em();
			ElementModule = emRepository.FindById(codeem);
		
			List<Reponse> listreponses = new ArrayList<Reponse>();
			listreponses = reponseRepository.chercherReponseByEm(ElementModule);
            for(Reponse reponse : listreponses) reponse.setRep(CryptageHelper.decrypteMSG(reponse.getRep()));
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
			
			
			float score = 0;
			for(int i=0;i<listquestiondto.size();i++ ) {
				score+=listquestiondto.get(i).getScoreQs();
			}
			
			
			score=score/(cfOui*listquestiondto.size()*nbrEleves);
			score*=100;
			
	        
	        
	        
	        
	        
	        
	        
	        
	        /*
	        
	        
	        List<Question> qsts = questionRepository.findAll();
			List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
			Em ElementModule = new Em();
			ElementModule = emRepository.FindById(codeem);
		
			List<Reponse> listreponses = new ArrayList<Reponse>();
			listreponses = reponseRepository.chercherReponseByEm(ElementModule);
		
			String oui ="oui";
			for (Question q : qsts) {
				if (q.getCategid().getId() != 7) {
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
					Qdto.setNbNon(nbNon);
					Qdto.setNbOui(nbOui);
					Qdto.setNbPlutoOui(nbPlutoOui);
					Qdto.setNbPlutotNon(nbPlutoNon);
					Qdto.setQuestion(q.getQuestion());
					Qdto.setCodeem(codeem);
					Qdto.setCategid(q.getCategid());
					listquestiondto.add(Qdto);
				}

			}
			
			*/
			
	        ByteArrayInputStream stream = DownloadQuestion.ReponseListToExcelFile(listquestiondto,score);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
	    
	    @GetMapping("/Admin/downloadouvert/reponsesOuvert.xlsx/{codeem}")
	    public void downloadOuvertCsv(HttpServletResponse response,@PathVariable(name = "codeem") String codeem) throws IOException {
	        response.setContentType("application/octet-stream");
	        String s=codeem;
	        response.setHeader("Content-Disposition", "attachment; filename=\"" + s + "Ouvert."+"xlsx"+"\"");
	        List<Reponse> reps = reponseRepository.chercherReponseByEm(em.emByIdEm(codeem));
	        List<Question> QuestionOuvert= new ArrayList<Question>();
            for(Reponse reponse : reps) reponse.setRep(CryptageHelper.decrypteMSG(reponse.getRep()));

	        QuestionOuvert.addAll(questionRepository.listquestionparCategorie((long) 7));
	       
	        // Creating data rows for each reponse
	        List<Reponse> rOuvert= new ArrayList<Reponse>();

	        for (Question q: QuestionOuvert) {
	        	List<Reponse> rO= new ArrayList<Reponse>();
	        	rO=listReponse(q,codeem);
	        	rOuvert.addAll(rO);
	        	
	        }
	        ByteArrayInputStream stream = ReponseExcelExporter.ReponseListToExcelFile(rOuvert,QuestionOuvert);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
		
		public List<Reponse> listReponse(Question q,String codeem){
			List<Reponse> RepOverts= new ArrayList<Reponse>();
			for (Reponse r: reponseRepository.chercherReponseByEm(em.emByIdEm(codeem))) {
				if (r.getIdQuestion().equals(q))
					RepOverts.add(r);
			}
			return RepOverts;
		
		}
		
		
		// finExcel
		
		
		@GetMapping("/Admin/download/etudiantsNonEva.xlsx/{codeem}")
	    public void downloadCsv(HttpServletResponse response ,@PathVariable(name = "codeem") String codeem) throws IOException {
	        response.setContentType("application/octet-stream");
	        String s=codeem;
	        response.setHeader("Content-Disposition", "attachment; filename=\"" + s + "Etudiants."+"xlsx"+"\"");
	        //response.setHeader("Content-Disposition", "attachment; filename=customers.xlsx");
	        Em em=new Em();
			em= emRepository.emByIdEm(codeem);
			List<Reponse> reps=new ArrayList<Reponse>();
			reps = reponseRepository.chercherReponseByEm(em);
			List<Etudiant> ets=new ArrayList<Etudiant>();
			ets=etudiantRepository.listEtudiantparSem(em.getSemestre());
			List<Etudiant> etsNoRep=new ArrayList<Etudiant>();
			List<Etudiant> etsRep=new ArrayList<Etudiant>();
			List<Etudiant> etsDep=new ArrayList<Etudiant>();
			
			for(Reponse r: reps) {
				if(etsRep.contains(r.getMatriculEt())==false) {
					etsRep.add(r.getMatriculEt());
				}
			}
			if (em.getDep()!=null) {
				for(Etudiant e: ets) {
					if (e.getDep()== em.getDep()) {
						etsDep.add(e);
					}
				}
				for(Etudiant e: etsDep) {
						if (etsRep.contains(e)==false) {
							etsNoRep.add(e);
						}
					}
					
				}
			
			
			else {
				for(Etudiant e: ets) {
					if (etsRep.contains(e)==false) {
						etsNoRep.add(e);
					}
				}
			}
	        /*List<Etudiant> etudiants= new ArrayList<Etudiant>();
	         * em=emRepository.emByIdEm(codeem);
	        if (em.getDep()!=null) {
	        	etudiants=etudiantRepository.listEtudiantparDep(em.getDep());
	        }
	        else {
	        	etudiants=etudiantRepository.listEtudiantparSem(em.getSemestre());
	        }
	        */
	        
	        ByteArrayInputStream stream = EtudiantsExporter.EtudiantsListToExcelFile(etsNoRep);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
		
		
		
		
		
		
		
		
		
		
		@GetMapping("/Admin/download/etudiantsNonEvaTot.xlsx")
	    public void downloadCsv(HttpServletResponse response) throws IOException {
	        response.setContentType("application/octet-stream");
	        response.setHeader("Content-Disposition", "attachment; filename=\""+ "EtudiantsNonEvaluer."+"xlsx"+"\"");
	        
	        List<Em> ems;
			List<Em> emsDpt;
			List<Em> emsTr;
			List<Reponse> reps;
	        List<Etudiant> ets=new ArrayList<Etudiant>();
			List<Em> emNoRepByEtu;
			List<Em> emRepByEtu;
	        ets=etudiantRepository.findAll();
	        
	        Map<Etudiant,List<Em>> emNonEvaByEtu= new LinkedHashMap<Etudiant,List<Em>>();
	        Map<Etudiant,String> emNonEvaByEtu2= new HashMap<Etudiant,String>();
	        String noneva;
			for(Etudiant e:ets) {
				ems=new ArrayList<Em>();
				emsDpt=new ArrayList<Em>();
				emsTr=new ArrayList<Em>();
				emsDpt=emRepository.ListEm(e.getMatricule());
				emsTr=emRepository.ListEmtransversal(e.getMatricule());
				ems.addAll(emsDpt);
				ems.addAll(emsTr);
				//System.out.println(ems);
				emNoRepByEtu=new ArrayList<Em>();
				emRepByEtu=new ArrayList<Em>();
				for(Em em:ems) {
					reps=new ArrayList<Reponse>();
					reps=reponseRepository.chercherReponseByEm(em);
					//if(!reps.isEmpty()) if()
					for(Reponse r: reps) {
						if(r.getMatriculEt().getMatricule()==e.getMatricule()) {
							emRepByEtu.add(em);
							break;
						}
					}
				}
				for(Em emo:ems) 
					if(!emRepByEtu.contains(emo))emNoRepByEtu.add(emo);
				
				noneva ="";
				for(Em em2:emNoRepByEtu) {
					noneva +=" "+em2.getCodeEm() +"     ";
				}
				emNonEvaByEtu.put(e, emNoRepByEtu);
				emNonEvaByEtu2.put(e, noneva);

				
			}
	        
	        ByteArrayInputStream stream = EtudiantsExporter.EtudiantsNonEvaListToExcelFile(emNonEvaByEtu);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		

		
		
		
		
		
		@GetMapping("/Admin/download/scores.xlsx/{codeDpt}")
	    public void downloadRepons1(HttpServletResponse response , @PathVariable(name = "codeDpt") String codeDpt) throws IOException{{
	        response.setContentType("application/octet-stream");
	        response.setHeader("Content-Disposition", "attachment; filename=\" " + codeDpt +"AxesScores"+".xlsx"+"\"");
	        //  \"" +s + "."+"xlsx"+"\""
	        // filename=\"" +s + "."+"xlsx"+"\"");
	      
	        
	        
	        Map<Categorie,ArrayList<Integer>> categoQsScoreList  ;
	        Map<Categorie,Float> categoScore ;	        
	        
	        Map<Categorie,Map<Em,Float>> axeEmScore = new HashMap<Categorie,Map<Em,Float>>() ;
	      //  Map<Em,Float> emScore=new HashMap<Em,Float>();
	        Departement dpt = departementRepository.dptByIdDep(codeDpt) ;
	        
	        
			List<Question> qsts = questionRepository.findAll();
			List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
			Em ElementModule = new Em();
			List<Reponse> listreponses = new ArrayList<Reponse>();
			
			List<Em> listEm = new ArrayList<Em>();
            listEm=dpt.getEm();
            String codeem;
            
            for(int index=0;index<listEm.size();index++) {
            
			ElementModule = listEm.get(index);
			codeem = ElementModule.getCodeEm();
			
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
					Qdto.setCodeem(codeem);
					Qdto.setCategid(q.getCategid());
	                Qdto.setScoreQs(score1);
					listquestiondto.add(Qdto);
					
				
					categoQsScoreList.get(q.getCategid()).add(score1);
					
				}

				
			}

			// calcul de score des categories
			
			for(Categorie axe : categoQsScoreList.keySet()) {
				if(!axeEmScore.containsKey(axe))
			        	axeEmScore.put(axe, new HashMap<Em,Float>());
				 float  somme = 0  ;
			   
			   for(int i=0;i<categoQsScoreList.get(axe).size();i++) {
				somme += categoQsScoreList.get(axe).get(i) ;   
			   }
				
			   float scoreAxe =somme/( categoQsScoreList.get(axe).size()*nbrEleves*cfOui  ); 
			   scoreAxe *=100 ;
			   categoScore.put(axe, scoreAxe);
			   
			   axeEmScore.get(axe).put(ElementModule, scoreAxe);
			   
			   
			   System.out.println("scoreAxe :" + axe + "; " + scoreAxe );
			}
			/*
			//score total d'un element de module
			float score = 0;
			for(int k=0;k<listquestiondto.size();k++ ) {
				score+=listquestiondto.get(k).getScoreQs();
			}
			
			
			score=score/(cfOui*listquestiondto.size()*nbrEleves);
			score*=100;
			System.out.println("score  " + codeem + " : " + score );
			emScore.put(ElementModule, score);
			
	        */
	        
	        
	        
            }
	        
	        
	   
		    ByteArrayInputStream stream = DownloadScores.ReponseListToExcelFile( listEm, axeEmScore);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
	    
		
		}
		
		
		
		
		@GetMapping("/Admin/download/scoresTc.xlsx/{semes}")
	    public void downloadScoreAxeTrans(HttpServletResponse response , @PathVariable(name = "semes") String semes) throws IOException{{
	        response.setContentType("application/octet-stream");
	        response.setHeader("Content-Disposition", "attachment; filename=\" "  +"AxesScores"+"TC"+ semes +".xlsx"+"\"");
	        //  \"" +s + "."+"xlsx"+"\""
	        // filename=\"" +s + "."+"xlsx"+"\"");
	      
	        
	        
	        Map<Categorie,ArrayList<Integer>> categoQsScoreList  ;
	        Map<Categorie,Float> categoScore ;	        
	        
	        Map<Categorie,Map<Em,Float>> axeEmScore = new HashMap<Categorie,Map<Em,Float>>() ;
	        //Map<Em,Float> emScore=new LinkedHashMap<Em,Float>();
	        
	        
	        
	        
			List<Question> qsts = questionRepository.findAll();
			List<QuestionDto> listquestiondto = new ArrayList<QuestionDto>();
			Em ElementModule = new Em();
			List<Reponse> listreponses = new ArrayList<Reponse>();
			
			Semestre sem= new Semestre();
	    	sem= semestreRepository.semById(semes);
	    	List<Em> listEm = emRepository.ListEmTrans(sem);
	    	
			//List<Em> listEm = new ArrayList<Em>();
            //listEm=dpt.getEm();
            String codeem;
        
            for(int index=0;index<listEm.size();index++) {
            
			ElementModule = listEm.get(index);
			codeem = ElementModule.getCodeEm();
			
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
					//System.out.println(nbrEleves);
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
				if(!axeEmScore.containsKey(axe))
			        	axeEmScore.put(axe, new HashMap<Em,Float>());
				 float  somme = 0  ;
			   
			   for(int i=0;i<categoQsScoreList.get(axe).size();i++) {
				somme += categoQsScoreList.get(axe).get(i) ;   
			   }
				
			   float scoreAxe =somme/( categoQsScoreList.get(axe).size()*nbrEleves*cfOui ); 
			   scoreAxe *=100 ;
			   categoScore.put(axe, scoreAxe);
			   
			   axeEmScore.get(axe).put(ElementModule, scoreAxe);
			   //System.out.println("scoreAxe :" + axe + "; " + scoreAxe );
			}
			
			/*
			//score total d'un element de module
			float score = 0;
			for(int i=0;i<listquestiondto.size();i++ ) {
				score+=listquestiondto.get(i).getScoreQs();
			}
			
			
			score=score/(cfOui*listquestiondto.size()*nbrEleves);
			score*=100;
			System.out.println("score  " + codeem + " : " + score );
			emScore.put(ElementModule, score);
	        */
	        
	        
            }
	        
	        
	   
		    ByteArrayInputStream stream = DownloadScores.ReponseListToExcelFile( listEm, axeEmScore);
	        IOUtils.copy(stream, response.getOutputStream());
	    }
	    
		
		}
		
		
}
		

