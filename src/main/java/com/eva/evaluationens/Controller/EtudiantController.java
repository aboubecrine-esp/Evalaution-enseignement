package com.eva.evaluationens.Controller;

import java.lang.Math;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ConcurrentTaskScheduler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.eva.evaluationens.dao.AppUserRepository;
import com.eva.evaluationens.dao.CategorieRepository;
import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.SemestreRepository;
import com.eva.evaluationens.dto.EmDto;
import com.eva.evaluationens.dto.PasswordUpdate;
import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.dto.ReponsesCreationDto;
import com.eva.evaluationens.entities.AppUser;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;

import com.eva.evaluationens.services.EmService;

import com.eva.evaluationens.helper.CryptageHelper;

import com.eva.evaluationens.services.EmailSenderService;
import com.eva.evaluationens.services.ExcelService;
import com.eva.evaluationens.services.GrapheService;
import com.google.gson.Gson;

import net.minidev.json.JSONObject;

@RequestMapping(value = "/")
@Controller
public class EtudiantController {
	@Autowired
	private EtudiantRepository etudiantRepository;
	@Autowired
	private DepartementRepository departementRepository;
	@Autowired
	private SemestreRepository semestreRepository;
	@Autowired
	private Emrepository emrepository;
	@Autowired
	private QuestionRepository questionRepository;
	@Autowired
	private CategorieRepository categorieRepository;
	@Autowired
	private ReponseRepository reponseRepository;
	
	@Autowired
	private AppUserRepository appUserRepository;
	@Autowired
	private EmailSenderService senderService;
	@Autowired
	GrapheService grapheservice;
	// Excel

	@Autowired
	ExcelService fileService;
	@Autowired
	EmService emService;
	private static String VIRGULE =",";

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	
	

	/*@RequestMapping(value = "/Admin")
	private String Home() {
		return "home";
	}*/
	
	//New Etudiant features
	
	@GetMapping("/EtudiantDejaEvaluer")
	public String EtDejEva(Model model, Principal principal) {

		String email = principal.getName();
		Etudiant etudiant = new Etudiant();
		etudiant = etudiantRepository.chercherEtudiantByEmail(email);
		
		AppUser user=appUserRepository.findByEmail(email);
		if(!user.isStatus()) {
			
		return "redirect:changePass";
		}
		
		
		Long keyword = etudiant.getMatricule();
		List<Etudiant> listeEtudiant = etudiantRepository.chercheEtudiantsbymat(keyword);
		if (listeEtudiant.size() == 0) {

			model.addAttribute("error", "Etudiant inexistant");

			return "redirect:ajouterReponse";
		}
		List<Em> listem = new ArrayList<Em>();
		listem = emrepository.ListEm(keyword);
		List<Em> listemtra = new ArrayList<Em>();
		listemtra = emrepository.ListEmtransversal(keyword);

		Etudiant et = etudiantRepository.FindById(keyword);
		//evaluated
				List<Em> listemEvalu= new ArrayList<Em>();
				List<Em> listemtraEvalu =new ArrayList<Em>();
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listemtra.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listemtra.remove(rep.getCodeEm());
				listemtraEvalu.add(rep.getCodeEm());
				
			}
			
		}
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listem.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listem.remove(rep.getCodeEm());
				listemEvalu.add(rep.getCodeEm());
				
			}
			
		}
		List<Em> listem1 = new ArrayList<Em>();
		List<Em> listemtra1 = new ArrayList<Em>();
		for(Em elm:listem) {
			if(elm.isLance() ) {
				
				listem1.add(elm);
				
			}
			
		}
		for(Em elm:listemtra) {
			if(elm.isLance() ) {
				
				listemtra1.add(elm);
				
			}
			
		}
		model.addAttribute("etudiant", listeEtudiant.get(0));
		model.addAttribute("listeEM", listem1);
		model.addAttribute("listeEMtra", listemtra1);
		model.addAttribute("listeEMEva", listemEvalu);
		model.addAttribute("listeEMtraEva", listemtraEvalu);
		model.addAttribute("matricule", keyword);
		



		String Message = " ";
		if (listem.isEmpty() && listemtra.isEmpty()) {
			 Message = "Merci vous avez evaluez touts les Elements module .";

		}
		model.addAttribute("Message",Message);
		model.addAttribute("matricule", keyword);

		return "EtudinatDejaEvaluer";
	}
	
	
	
	
	//////////////////////return "home" ancien Front testFrontEnd
	@RequestMapping(value = "/Admin")
	private String Home(Model model/*, @Param(value = "dpts") List<Departement> dpts*/) {
		List<Departement> dpts= departementRepository.findAll();
		//List<Semestre> semes= semestreRepository.findAll();
		model.addAttribute("dpts", dpts);
		//model.addAttribute("semes", semes);
		
		List<Semestre> semestres=new ArrayList<Semestre>();
		List<String> sem=new ArrayList<String>();
		semestres=semestreRepository.findAll();
		for(int i=0;i<semestres.size();i++) {
			sem.add(semestres.get(i).getCodeSemestre());
		}
		//System.out.println(sem);
		model.addAttribute("semestres", sem);
		return "home";

	}


	@RequestMapping(value = "/Admin/Etudiant/Index")
	private String Index(Model model) {
		List<Etudiant> etd = etudiantRepository.findAll();
		model.addAttribute("etudiants", etd);
		return "etudiants";
	}

	/*
	 * @GetMapping("/Etudiant/ajouterReponse") public String ajoutReponse() { return
	 * "AjoutReponse"; }
	 */

	@GetMapping("/Etudiant")
	public String search(Model model, Principal principal) {

		String email = principal.getName();
		Etudiant etudiant = new Etudiant();
		etudiant = etudiantRepository.chercherEtudiantByEmail(email);
		
		AppUser user=appUserRepository.findByEmail(email);
		if(!user.isStatus()) {
			
		return "redirect:changePassFirst";
		}
		
		
		Long keyword = etudiant.getMatricule();
		List<Etudiant> listeEtudiant = etudiantRepository.chercheEtudiantsbymat(keyword);
		if (listeEtudiant.size() == 0) {

			model.addAttribute("error", "Etudiant inexistant");

			return "redirect:ajouterReponse";
		}
		List<Em> listem = new ArrayList<Em>();
		listem = emrepository.ListEm(keyword);
		List<Em> listemtra = new ArrayList<Em>();
		listemtra = emrepository.ListEmtransversal(keyword);

		Etudiant et = etudiantRepository.FindById(keyword);
		//evaluated
				List<Em> listemEvalu= new ArrayList<Em>();
				List<Em> listemtraEvalu =new ArrayList<Em>();
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listemtra.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listemtra.remove(rep.getCodeEm());
				listemtraEvalu.add(rep.getCodeEm());
				
			}
			
		}
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listem.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listem.remove(rep.getCodeEm());
				listemEvalu.add(rep.getCodeEm());
				
			}
			
		}
		List<Em> listem1 = new ArrayList<Em>();
		List<Em> listemtra1 = new ArrayList<Em>();
		for(Em elm:listem) {
			if(elm.isLance() ) {
				
				listem1.add(elm);
				
			}
			
		}
		for(Em elm:listemtra) {
			if(elm.isLance() ) {
				
				listemtra1.add(elm);
				
			}
			
		}
		model.addAttribute("etudiant", listeEtudiant.get(0));
		model.addAttribute("listeEM", listem1);
		model.addAttribute("listeEMtra", listemtra1);
		model.addAttribute("listeEMEva", listemEvalu);
		model.addAttribute("listeEMtraEva", listemtraEvalu);
		model.addAttribute("matricule", keyword);
		



		String Message = " ";
		if (listem.isEmpty() && listemtra.isEmpty()) {
			 Message = "Merci vous avez evaluez touts les Elements module .";

		}
		model.addAttribute("Message",Message);
		model.addAttribute("matricule", keyword);

		return "EtudiantNavigationVertical";
	}
	
	
	
	@GetMapping("/Etudiant/EmDejaEvaluées")
	public String EmDejaEvaluées(Model model, Principal principal) {

		String email = principal.getName();
		Etudiant etudiant = new Etudiant();
		etudiant = etudiantRepository.chercherEtudiantByEmail(email);
		
		AppUser user=appUserRepository.findByEmail(email);
		if(!user.isStatus()) {
			
		return "redirect:changePass";
		}
		
		
		Long keyword = etudiant.getMatricule();
		List<Etudiant> listeEtudiant = etudiantRepository.chercheEtudiantsbymat(keyword);
		if (listeEtudiant.size() == 0) {

			model.addAttribute("error", "Etudiant inexistant");

			return "redirect:ajouterReponse";
		}
		List<Em> listem = new ArrayList<Em>();
		listem = emrepository.ListEm(keyword);
		List<Em> listemtra = new ArrayList<Em>();
		listemtra = emrepository.ListEmtransversal(keyword);

		Etudiant et = etudiantRepository.FindById(keyword);
		//evaluated
				List<Em> listemEvalu= new ArrayList<Em>();
				List<Em> listemtraEvalu =new ArrayList<Em>();
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listemtra.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listemtra.remove(rep.getCodeEm());
				listemtraEvalu.add(rep.getCodeEm());
				
			}
			
		}
		for(Reponse rep :reponseRepository.ListReponseByET(et)) {
			if(listem.contains(rep.getCodeEm()) /*&& rep.getMatriculEt().getMatricule()==keyword */) {
				
				listem.remove(rep.getCodeEm());
				listemEvalu.add(rep.getCodeEm());
				
			}
			
		}
		List<Em> listem1 = new ArrayList<Em>();
		List<Em> listemtra1 = new ArrayList<Em>();
		for(Em elm:listem) {
			if(elm.isLance() ) {
				
				listem1.add(elm);
				
			}
			
		}
		for(Em elm:listemtra) {
			if(elm.isLance() ) {
				
				listemtra1.add(elm);
				
			}
			
		}
		model.addAttribute("etudiant", listeEtudiant.get(0));

		model.addAttribute("listeEMEva", listemEvalu);
		model.addAttribute("listeEMtraEva", listemtraEvalu);
		model.addAttribute("matricule", keyword);
		



		String Message = " ";
		if (listem.isEmpty() && listemtra.isEmpty()) {
			 Message = "Merci vous avez evaluez touts les Elements de modules .";

		}
		model.addAttribute("Message",Message);
		model.addAttribute("matricule", keyword);

		//return "listeDepEtudiant";
		return "EMSDejaEvaluerFront2" ;
	}
	@RequestMapping(value = "/Etudiant/formulaireq/{codeem}", method = RequestMethod.GET)
	public String formulaireq(Model model,Principal principal,@PathVariable(name = "codeem") String codeem) {
		Boolean eva=true;
		String email=principal.getName();
		Long keyword=Long.parseLong(email.split("@")[0]);
		Em em=new Em();
		em=emrepository.emByIdEm(codeem);
		List<Etudiant> listEtudParEm;
		if(em.getDep()==null) {
			listEtudParEm = etudiantRepository.listEtudiantparEmTra(codeem);
			}
		else {
			listEtudParEm = etudiantRepository.listEtudiantparEmSpecia(codeem);}

		if(listEtudParEm.contains(etudiantRepository.FindById(keyword))) {
		ReponsesCreationDto ReponsesForm = new ReponsesCreationDto();

		for (Question q : questionRepository.findAll()) {
			Reponse reponse = new Reponse();
			reponse.setIdQuestion(q);
			reponse.setMatriculEt(etudiantRepository.FindById(keyword));
			reponse.setCodeEm(emrepository.emByIdEm(codeem));
			reponse.setDate(new Date());

			ReponsesForm.addReponse(reponse);
		}
		ReponsesForm.setMatricule(keyword);
		ReponsesForm.setCodeem(codeem);
		model.addAttribute("listreponses", ReponsesForm);
		List<Categorie> listCateg = categorieRepository.findAll();
		Em ElementModule =new Em();
		ElementModule =emrepository.FindById(codeem);
		List<Reponse> listerepem = reponseRepository.chercherReponseByEm(ElementModule);
		for(Reponse r: listerepem) {
			if(r.getMatriculEt().getMatricule().equals(keyword)) {
				eva=false;
			}
		}
		model.addAttribute("eva", eva);

		model.addAttribute("codeem", codeem);
		model.addAttribute("titreEM", ElementModule.getTitreEM());
		model.addAttribute("categ", listCateg);
		
		return "Formquestion";}
		else {
			boolean bug=false;
			model.addAttribute("bug", bug);
			return "bug";
		}
		}


	
  
	@RequestMapping(value = "/Etudiant/SaveReponse", method = RequestMethod.POST)
	public String saveREp(@ModelAttribute ReponsesCreationDto form, Model model) {
		Em codeEm=form.getReponses().get(0).getCodeEm();
		List<Reponse> listrep= new ArrayList<Reponse>();
		listrep=reponseRepository.chercherReponseByEm(codeEm);
		for (Reponse rep:listrep) {
			if( rep.getMatriculEt().getMatricule().equals(form.getMatricule())) {
				return "redirect:/Etudiant";
			}
		}
		
		
		//form.getReponses().get(0).setRep("plutot non, non, oui");
		
		isValide(form.getReponses());
		
		List<Reponse> formresponses = new ArrayList<>();
		formresponses =  form.getReponses();
		System.out.println(formresponses.get(5));
		reponseRepository.saveAll(formresponses);

		List<Reponse> reps = reponseRepository.findAll();
		long matricule = form.getReponses().get(0).getMatriculEt().getMatricule();
		model.addAttribute("reponses", reps);
		model.addAttribute("matricule", matricule);
		return "redirect:/Etudiant";
	}

	private List<Reponse> isValide(List<Reponse> reponses) {
		Iterator<Reponse> iterator = reponses.iterator();

		while (iterator.hasNext()) {

			Reponse response = (Reponse) iterator.next();

			if ((response.getIdQuestion().getqId()) <= 18) {

				String rep = response.getRep();

				String[] reps;

				if (rep.contains(VIRGULE)) {

					reps = rep.split(VIRGULE);

					int size = reps.length;

					response.setRep(reps[size - 1]);

				}
			}

		}

		return reponses;
	}


	@RequestMapping(value = "/Admin/Etudiant/form", method = RequestMethod.GET)
	public String formEtudiant(Model model) {
		model.addAttribute("etudiant", new Etudiant());
		List<Departement> depts = departementRepository.findAll();
		model.addAttribute("deps", depts);
		List<Semestre> semes = semestreRepository.findAll();
		model.addAttribute("semestre", semes);
		return "FormEtudiant";
	}

	@RequestMapping(value = "/Admin/Etudiant/SaveEtudiant", method = RequestMethod.POST)
	public String savet(Etudiant et, Model model) {
		System.out.println(et.getDep());
		etudiantRepository.save(et);
		return "redirect:/Admin/Etudiant/Index";
	}
	
	@RequestMapping(value = "/Etudiant/formModifier", method = RequestMethod.GET)
	public String Modifier( Principal principal, Model model) {
		String email = principal.getName();
		AppUser user = new AppUser();
		user=appUserRepository.findByEmail(email);
		model.addAttribute("user", user);
		model.addAttribute("email", email);
		return "modif.html";
	}
	
	@RequestMapping(value = "/Etudiant/Savemodification", method = RequestMethod.POST)
	public String saveModification(String userPassword, Model model) {
		
		return "redirect:/Etudiant/formModifier";
	}

	

	@GetMapping("/changePass")
	public String resetPassword(final Model model,Principal principal) {
		
		
		model.addAttribute("passwordUpdate",new PasswordUpdate());

		
		return "passwordreset";
		}
	
	@GetMapping("/changePassFirst")
	public String resetPasswordfirst(final Model model,Principal principal) {
		
		
		model.addAttribute("passwordUpdate",new PasswordUpdate());

		
		return "resetpasswordfirst";
		}
	
	
	
	
	
	
	
	
	
	
	//////////////////////////////////////////**********Test Front End
	@GetMapping("/Admin/navbar")
	public String navbar() throws IOException {	
		
		
		return "navbar";
		}
	
	@SuppressWarnings("unchecked")
	@GetMapping("/Admin/FrontEndTest")
	public String testFrontEnd(Model model) throws IOException {	
		
		
		return "testFrontEnd";
		}
	@GetMapping("/Admin/FrontEndTest/Etudiants")
	public String EtudiantsFront() {	
		return "EtudiantsFront";
		}
	
	
		@GetMapping("/Admin/testImport")
		public String testImoprt(Model model ) {	
			return "testImport";
			}
		
		@GetMapping("/Admin/statistic")
		public String statistic(Model model) {
			List<Em> emsLance=emrepository.ListEmLance();
			
			List<Em> emsNonLance=emrepository.ListEmNonLance();
			
			List<Em> ems = emrepository.findAll();
			List<EmDto> emDto = new ArrayList<EmDto>();
			List<EmDto> emDto2 = new ArrayList<EmDto>();

			emDto=emService.emsDto(ems);
			emDto2=emService.emsDto(emsLance);
			
			model.addAttribute("emDto", emDto);
			model.addAttribute("emLance", emDto2);
			
			return "statistic";
			}
		
		@GetMapping("/Admin/bilan")
		public String bilan(Model model) {	
			List<Semestre> semestres=new ArrayList<Semestre>();
			List<String> sem=new ArrayList<String>();
			semestres=semestreRepository.findAll();
			for(int i=0;i<semestres.size();i++) {
				sem.add(semestres.get(i).getCodeSemestre());
			}
			//System.out.println(sem);
			model.addAttribute("semestres", sem);
			
			return "bilan";
			}

		@GetMapping("/Admin/reponseParEmTest")
		public String reponseParEmFront() {	
			return "reponseParEmTest";
			}
		
	
	

		@GetMapping("/Admin/statistique")
		public String statistique(Model model) throws IOException {	
			
			/////////////Qualite Globale
			
			Map<String,Map<String,Integer>> qualiteSemestre=new LinkedHashMap<String, Map<String,Integer>>();
			List<Semestre> semestres=new ArrayList<Semestre>();
			semestres=semestreRepository.findAll();
			List<Em> listEm = new ArrayList<Em>();
			for(int i=0;i<semestres.size();i++) {
				Map<String, Float> Score_em = new LinkedHashMap<String, Float>();
				listEm=emrepository.ListEmParSemestre(semestres.get(i));
				String codeSemestre=semestres.get(i).getCodeSemestre();
				
				for(int index=0;index<listEm.size();index++) {
			 		
			 		Score_em.put(listEm.get(index).getCodeEm(),grapheservice.calculScoreEm(listEm.get(index)));
			 		
			 	     }
				 //Sort the map
			     List<Entry<String, Float>> list = new LinkedList<>(Score_em.entrySet());
				    Collections.sort(list, new Comparator<Object>() {
				       @SuppressWarnings("unchecked")
					public int compare(Object o1, Object o2) {
				            return ((Comparable<Float>) ((Map.Entry<String, Float>) (o2)).getValue()).compareTo(((Map.Entry<String, Float>) (o1)).getValue());
				        }
				    });
				    Map<String, Integer> result = new LinkedHashMap<>();
				    for (Iterator<Entry<String, Float>> it = list.iterator(); it.hasNext();) {
				        Map.Entry<String, Float> entry = (Map.Entry<String, Float>) it.next();
				        result.put(entry.getKey(), Math.round(entry.getValue()));
				    }
				    qualiteSemestre.put(codeSemestre, result);
				
			}
			
			int cont=1;
			for(String sem:qualiteSemestre.keySet()) {	
				model.addAttribute("sem"+cont, sem);
				model.addAttribute("sem"+cont+"Keys",qualiteSemestre.get(sem).keySet());
				model.addAttribute("sem"+cont+"Values",qualiteSemestre.get(sem).values());
				cont++;
			}
			
			
			//////////////////////Qualite Departement
			
			
			Map<String,Map<String,Float>> qualiteDepsSemestre=new LinkedHashMap<String, Map<String,Float>>();
			for(int j=0;j<semestres.size();j++) {
				Map<String, Float> qualiteDep = new LinkedHashMap<String, Float>();
				List<Departement> deps=new ArrayList<Departement>();
				deps=departementRepository.findAll();
				for(int i=0;i<deps.size();i++) {
					qualiteDep.put(deps.get(i).getCodedpt(),grapheservice.qualiteGlobaledep(deps.get(i),semestres.get(j)));
							}
				qualiteDep.put("HE", grapheservice.qualiteGlobaleHE(semestres.get(j)));
				if(semestres.get(j).getCodeSemestre().equals("S1") || semestres.get(j).getCodeSemestre().equals("S2"))
					{
						qualiteDep.put("ST", grapheservice.qualiteGlobaleST(semestres.get(j)));}
				
				
				 //Sort the map
			     List<Entry<String, Float>> list2 = new LinkedList<>(qualiteDep.entrySet());
				    Collections.sort(list2, new Comparator<Object>() {
				       @SuppressWarnings("unchecked")
					public int compare(Object o1, Object o2) {
				            return ((Comparable<Float>) ((Map.Entry<String, Float>) (o2)).getValue()).compareTo(((Map.Entry<String, Float>) (o1)).getValue());
				        }
				    });
				    Map<String, Float> result2 = new LinkedHashMap<>();
				    for (Iterator<Entry<String, Float>> it = list2.iterator(); it.hasNext();) {
				        Map.Entry<String, Float> entry = (Map.Entry<String, Float>) it.next();
				        result2.put(entry.getKey(), entry.getValue());
				    }
				    
				    qualiteDepsSemestre.put(semestres.get(j).getCodeSemestre(), result2);
			}
			
			int con=1;
			for(String sem:qualiteDepsSemestre.keySet()) {	
				model.addAttribute("semDep"+con, sem);
				model.addAttribute("semDep"+con+"Keys",qualiteDepsSemestre.get(sem).keySet());
				model.addAttribute("semDep"+con+"Values",qualiteDepsSemestre.get(sem).values());
				con++;
			}
			
				////QualiteGlobale Semestre
				Map<String, Float> qualiteGlobSem = new LinkedHashMap<String, Float>();							
				for(int i=0;i<semestres.size();i++) {
					qualiteGlobSem.put(semestres.get(i).getCodeSemestre(),grapheservice.qualiteGlobaleSemestre(semestres.get(i)));				
				}
				model.addAttribute("keysSem", qualiteGlobSem.keySet());
				model.addAttribute("valuesSem", qualiteGlobSem.values());
				
			return "statistique";
			}
		
		
		@GetMapping("/Iniialiser")
		public String iniialiser() {
		
			return "ChangePasswordURL" ;
			}
		
		@PostMapping("/InitialiserURL")
		private String initialiserURL(@RequestParam(value = "email", required = true) String email,Model model){

		    String DN="https://eva-ens.myddns.me";

			String passId=AppUser.getRandomString();
			appUserRepository.generatePasswordUserId(email, passId);
			passId=appUserRepository.findByEmail(email).getUserPasswordId();
	        System.out.println(passId);
			String lien = DN+"/InitialiserMP/"+email+"/"+passId;
			String [] to = {email} ;
			senderService.sendSimpleMessage(to, "REINITIALISATION DU MOT DE PASSE ", "Cher élève-ingénieur \n vous pouvez Initialiser votre mot de passe vers 1234 \n"
					+ "en clickant sur le lien :\n" +
					lien 
					+ "\n Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP. \n" +
					"Attention : le lien n'est valable qu'une seule fois ."
					);
			
			return "redirect:/";
				
		}
		
		@GetMapping("/InitialiserMP/{email}/{passId}")
		private String initialiserMP(@PathVariable(value = "email", required = true) String email,@PathVariable(value = "passId", required = true) String passId ,Model model) {
			if(appUserRepository.findByEmail(email).getUserPasswordId().equals(passId)) {
			String pass="$2a$10$c5sYIZ/DlgKB0td81rjYMu3MEMloriEvpMZuvK2RSbyGMucMC.hKu";
			appUserRepository.changePasswordEtudiant(email,pass);
			appUserRepository.generatePasswordUserId(email, AppUser.getRandomString());
			return "redirect:/login";
			}
			else 
			return "URLunvailable";
		}
		
			
		
	@PostMapping("/change")
	public String changePassword(@ModelAttribute PasswordUpdate pass, final Model model,Principal principal) {
		String email= principal.getName();
		AppUser user =appUserRepository.findByEmail(email);
		
		String pass1=pass.getPass1();
		String pass2 = pass.getPass2();
		if (pass1.equals(pass2)) {
			user.setUserPassword(passwordEncoder.encode(pass.getPass1()));
			user.setStatus(true);
			appUserRepository.save(user);
		return "redirect:/Etudiant";
		}
		else {
			model.addAttribute("passwordUpdate",pass);

			return "passwordreset1";
		}
	}
	
	@GetMapping("/changePassAdmin")
	public String resetPasswordAdmin(final Model model,Principal principal) {
		
		
		model.addAttribute("passwordUpdate",new PasswordUpdate());

		
		return "passwordresetAdmin" ;
		}

	
	
	@PostMapping("/Admin/changeAdmin")
	public String changePasswordAdmin(@ModelAttribute PasswordUpdate pass, final Model model,Principal principal) {
		String email= principal.getName();
		AppUser user =appUserRepository.findByEmail(email);
		
		String pass1=pass.getPass1();
		String pass2 = pass.getPass2();
		if (pass1.equals(pass2)) {
			user.setUserPassword(passwordEncoder.encode(pass.getPass1()));
			user.setStatus(true);
			appUserRepository.save(user);
		return "redirect:/Admin";
		}
		else {
			model.addAttribute("passwordUpdate",pass);

			return "passwordreset1Admin";
		}
	}
	
	
	
	@GetMapping(value = "/Admin/ChangePasswordEtudiant")
	private String ChangePasswordEtudiant(Model model) {
		return "ChangePasswordEtudiant";
	}
	
	@PostMapping("/Admin/changePassEtu")
	private String ChangePasswordEtudiantForm(@RequestParam(value = "email", required = true) String email,Model model) {
		String pass="$2a$10$c5sYIZ/DlgKB0td81rjYMu3MEMloriEvpMZuvK2RSbyGMucMC.hKu";
		appUserRepository.changePasswordEtudiant(email,pass);
		String [] to= {email};
		senderService.sendSimpleMessage(to, "Initialisation Mot de passe", "Cher élève-ingénieur\nVotre mot de passe est initialise par 1234 .\ncordialement");
		return "testFrontEnd";
			
	}
	
	
	// ####################################################[-_-] Minu [-_-] ####################################################//
		//   SHCEDULING  TASKS CONFIGURATION //
		private TaskScheduler scheduler;
		private static Map<String,Map<String,ScheduledFuture<?>>> emsThreadMap =new HashMap<String,Map<String,ScheduledFuture<?>>>();
        // exemple [-_-]  { IRT21 : { "lance" :le thread du lancement lundi 8 Am ,"annuleLance" : le thread d'annule lancement jeudi 8 Am } , IRT31 : { "lance" :le thread du lancement mardi 9 pm ,"annuleLance" : le thread d'annule lancement vendredi 9 pm }}
		@Async
		public void executeReglalgeLancement(Date date,String codeem,Model model) {
		    ScheduledExecutorService localExecutor = Executors.newSingleThreadScheduledExecutor();
		    scheduler = new ConcurrentTaskScheduler(localExecutor);
	        System.out.println( "reglage  lancement de L'EM :"+codeem + " | Date = "+date);
	    	Runnable reglerLancement = new Runnable(){
				@Override
			    public void run() {
			        lancement(model, codeem);
		    
			    }
			};
			ScheduledFuture<?> task= scheduler.schedule(reglerLancement, date); 
		    //for killing use task.cancel(true);
			if(emsThreadMap.containsKey(codeem)) {
                if(emsThreadMap.get(codeem).containsKey("lance")) emsThreadMap.get(codeem).get("lance").cancel(true);
				emsThreadMap.get(codeem).put("lance", task);
				
			}
			else {
		    emsThreadMap.put(codeem, new HashMap<String,ScheduledFuture<?>>());
			emsThreadMap.get(codeem).put("lance", task);
			}
	
		}
		
		@Async
		public void executeReglalgeAnnulerLancement(Date date,String codeem,Model model) {
		    ScheduledExecutorService localExecutor = Executors.newSingleThreadScheduledExecutor();
		    scheduler = new ConcurrentTaskScheduler(localExecutor);
		    Runnable reglerArréterLancement = new Runnable(){
				@Override
			    public void run() {
			        System.out.println( "annuler lancement de L'EM :"+codeem);

			        annulelancement(model, codeem);
		    
			    }
			};
		    ScheduledFuture<?> task= scheduler.schedule(reglerArréterLancement, date); 
			//for killing use task.cancel(true);
		  //for killing use task.cancel(true);
			if(emsThreadMap.containsKey(codeem)) {
                if(emsThreadMap.get(codeem).containsKey("annuleLance")) emsThreadMap.get(codeem).get("annuleLance").cancel(true);
				emsThreadMap.get(codeem).put("annuleLance", task);
				
			}
			else {
		    emsThreadMap.put(codeem, new HashMap<String,ScheduledFuture<?>>());
			emsThreadMap.get(codeem).put("annuleLance", task);
			}
		}
		
		@Async
		public void executePayAttention(Date date,String codeem) {
		    ScheduledExecutorService localExecutor = Executors.newSingleThreadScheduledExecutor();
		    scheduler = new ConcurrentTaskScheduler(localExecutor);
		    Runnable payAttention = new Runnable(){
				@Override
			    public void run() {
			        System.out.println( "send message - 24h :"+codeem);
			        ///etudiant Non evalues -24h
			        Em em=new Em();
					em=emrepository.emByIdEm(codeem);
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
					
					////etu non rep etsNoRep

					String[] listEmailsEtu;
					
				    
						listEmailsEtu = new String[etsNoRep.size()];
						for(int i=0;i<etsNoRep.size();i++) {
							listEmailsEtu[i]=etsNoRep.get(i).getEmail();
						}
						senderService.sendSimpleMessage(listEmailsEtu, "dernières 24h pour évaluer "+codeem, "Chers élèves-ingénieurs\n Vous avez 24h pour évaluer "
								+codeem
								+ "\nMerci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
					
					
					
				    
					
		    
			    }
			};
		    scheduler.schedule(payAttention, date); 
		    
		}
		
		//##############################################################################//
		

		// end configuration //

	//lancement(Model model,@PathVariable(name = "codeem") String codeem )

	@PostMapping("/Admin/timeDate/{codeem}") // @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date date
	private String timeDateForm(@RequestParam(value = "date", required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date date,@RequestParam(value = "time", required = true) String time,Model model,@PathVariable(name = "codeem") String codeem ) throws ParseException {
       

		//codeemScheduler = codeem;
		//modell = model;
		Em em=emrepository.FindById(codeem);
	
	
		String  hh=time.split(":",2)[0];
		String  mm=time.split(":",2)[1];
		
		date.setHours(Integer.parseInt(hh));
		date.setMinutes(Integer.parseInt(mm));	 
        
		em.setDate(date);
		emrepository.save(em);
		//executeTaskT(date);

		executeReglalgeLancement(date,codeem,model);

	
		if(em.getDep()==null) {
			return "redirect:/Admin/Em/tableFront/trans/"+em.getSemestre().getCodeSemestre();

			
		}
		return "redirect:/Admin/Em/tableFront/"+em.getDep().getCodedpt();
		//return  "redirect:/Admin/Em/IndexEM/Bilan/"+dpt;
			
	}
	@RequestMapping(value = "/Admin/annulelancement/{codeem}")
	private String annulelancement(Model model,@PathVariable(name = "codeem") String codeem ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Em em=new Em();
		 em=emrepository.emByIdEm(codeem);
		em.setLance(false);
	em=emrepository.save(em);
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);
    System.out.println( "Le lancement de L'EM :"+codeem + " a été annuler");

if(em.getDep()==null) {
	return "redirect:/Admin/Em/tableFront/trans/"+em.getSemestre().getCodeSemestre();

	
}
	
		return "redirect:/Admin/Em/tableFront/"+em.getDep().getCodedpt();
	}
	

	
	@GetMapping("/Admin/EtudiantsNonEvaluer/{codeem}")
	public String EtudiantsNonEvaluer(Model model,
			@PathVariable(name = "codeem") String codeem) {
		Em em=new Em();
		em= emrepository.emByIdEm(codeem);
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
			
		//traitement front
				model.addAttribute("ets", etsNoRep);
				model.addAttribute("titreEM", em.getTitreEM());
				model.addAttribute("codeem", codeem);
				
				
				return "EtudiantsNonEvaluer";
			
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	@GetMapping("/Admin/EtudNonEvaluer")
	public String EtudiantsNonEvaluer(Model model) {
		List<Em> ems;
		List<Em> emsDpt;
		List<Em> emsTr;
        //ems=emrepository.findAll();
		List<Reponse> reps;
        List<Etudiant> ets=new ArrayList<Etudiant>();
		List<Em> emNoRepByEtu;
		List<Em> emRepByEtu;
        ets=etudiantRepository.findAll();
       // System.out.println(ets);
        Map<Etudiant,List<Em>> emNonEvaByEtu= new LinkedHashMap<Etudiant,List<Em>>();
        Map<Etudiant,String> emNonEvaByEtu2= new HashMap<Etudiant,String>();
String noneva;
		for(Etudiant e:ets) {
			ems=new ArrayList<Em>();
			emsDpt=new ArrayList<Em>();
			emsTr=new ArrayList<Em>();
			emsDpt=emrepository.ListEm(e.getMatricule());
			emsTr=emrepository.ListEmtransversal(e.getMatricule());
			ems.addAll(emsDpt);
			ems.addAll(emsTr);
			
			emNoRepByEtu=new ArrayList<Em>();
			emRepByEtu=new ArrayList<Em>();
			for(Em em:ems) {
				reps=new ArrayList<Reponse>();
				reps=reponseRepository.chercherReponseByEm(em);
				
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
		model.addAttribute("emNonEvaByEtu",emNonEvaByEtu);
		
				
				
				return "etuNonEvalTot";
			
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	//@DateTimeFormat(pattern = "dd/MM/yyyy h:mm a")
	@RequestMapping(value = "/Admin/lance/{codeem}")
	private String lancement(Model model,@PathVariable(name = "codeem") String codeem ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
	
       
	    
		Em em=new Em();
		em=emrepository.emByIdEm(codeem);
		em.setLance(true);
		em=emrepository.save(em);
		List<Etudiant> listEtudParEm;
		//String [] to= {"elycheikh.mohamed15@gmail.com"};
		//String [] to= {"20047@esp.mr"};
		String[] listEmailsEtu;
		if(em.getDep()==null) {
			listEtudParEm = etudiantRepository.listEtudiantparEmTra(codeem);
			listEmailsEtu = new String[listEtudParEm.size()];
			for(int i=0;i<listEtudParEm.size();i++) {
				listEmailsEtu[i]=listEtudParEm.get(i).getEmail();
			}
	        System.out.println( "lancement de L'EM :"+codeem);

			senderService.sendSimpleMessage(listEmailsEtu, "Alerte 72h pour "+codeem, "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
					+ " l'élément de module "+codeem+" via le site de l'évaluation "
					+ " https://eva-ens.myddns.me \n"
					+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
			return "redirect:/Admin/Em/IndexEM/Bilan/trans/"+em.getSemestre().getCodeSemestre();

		}
		listEtudParEm = etudiantRepository.listEtudiantparEmSpecia(codeem);
		listEmailsEtu = new String[listEtudParEm.size()];
		for(int i=0;i<listEtudParEm.size();i++) {
			listEmailsEtu[i]=listEtudParEm.get(i).getEmail();
		}
		senderService.sendSimpleMessage(listEmailsEtu, "Alerte 72h pour "+codeem, "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
				+ " l'élément de module "+codeem+" via le site de l'évaluation "
						+ " https://eva-ens.myddns.me \n"
						+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
		
		//  ################################## REGLER ANNULER  LANCEMENT  ###################################
		   DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		   LocalDateTime now = LocalDateTime.now(); 
		    
		    Date date=Date.from(now.atZone(ZoneId.systemDefault())
	    		      .toInstant());
		    Calendar calendar = Calendar.getInstance();
		    calendar.setTime(date);
		    calendar.add(Calendar.HOUR_OF_DAY,48 ); 
		    
		    //send msg -24h  **********************
		    
		    executePayAttention(calendar.getTime(),codeem);
		    
	
		    calendar.add(Calendar.HOUR_OF_DAY,24 ); 
		    date=calendar.getTime();
		    // anule lancement 72 h
		    executeReglalgeAnnulerLancement(date,codeem,model)	;
		    System.out.println("reglage annuler lancement du :"+codeem +"| "+date);
		////////////////////////////////////////////////////////////////////////////////////////////////////////
		
		
				return "redirect:/Admin/Em/IndexEM/Bilan/"+em.getDep().getCodedpt();
			}

	
	
	
	///////////////////// annuler le lancement automatique ////////////////////////////////////
	
	

	@RequestMapping(value = "/annulelancementAuto/{codeem}")
	private String annulelancementAuto(Model model,@PathVariable(name = "codeem") String codeem) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
	
		// kill the tasks //
		if(emsThreadMap.containsKey(codeem)) {
			if(emsThreadMap.get(codeem).containsKey("lance")) 
				emsThreadMap.get(codeem).get("lance").cancel(true);
			if(emsThreadMap.get(codeem).containsKey("annuleLance")) 
				emsThreadMap.get(codeem).get("annuleLance").cancel(true);
			emsThreadMap.remove(codeem);
		    System.out.println("La reglage du lacement et annuleLancement de l'EM " + codeem + "a été annuler ");
		}
		

		 Em em=new Em();
		 em=emrepository.emByIdEm(codeem);
		
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);
    if(em.getDep()==null) {
	return "redirect:/Admin/Em/tableFront/trans/"+em.getSemestre().getCodeSemestre();
    }
    return "redirect:/Admin/Em/tableFront/"+em.getDep().getCodedpt();
	}
	
	//anule lancementAuto de  tout les ems d'un tel dep 
	@RequestMapping(value = "/Admin/annulelancementtoutAuto/{codedep}")
	private String annulelancementdetouAuto(Model model,@PathVariable(name = "codedep") String codedep ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Departement dep=new Departement();
		dep=departementRepository.dptByIdDep(codedep);
		List<Em> ems = emrepository.ListEmDpt(dep);
		for(Em em:ems) {
	        String codeem = em.getCodeEm();
	     // kill the tasks //
			if(emsThreadMap.containsKey(codeem)) {
				if(emsThreadMap.get(codeem).containsKey("lance")) 
					emsThreadMap.get(codeem).get("lance").cancel(true);
				if(emsThreadMap.get(codeem).containsKey("annuleLance")) 
					emsThreadMap.get(codeem).get("annuleLance").cancel(true);
				emsThreadMap.remove(codeem);
				
			    System.out.println("La reglage du lacement et annuleLancement de l'EM " + codeem + "a été annuler ");

			}
		}
		
		return "redirect:/Admin/Em/tableFront/"+codedep;

		}
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);


		
	
	////////////////////////////////////////////////////////////


	
/////////////lancement et anule lancement de tous :
	
	//anule lancement tout dep
			@RequestMapping(value = "/Admin/annulelancementtout/{codedep}")
			private String annulelancementdetou(Model model,@PathVariable(name = "codedep") String codedep ) {
				// List<Em> emsparsemestre = semestreRepository.findAll();
				Departement dep=new Departement();
				dep=departementRepository.dptByIdDep(codedep);
				List<Em> ems = emrepository.ListEmDpt(dep);
				for(Em em:ems) {
			
				em.setLance(false);
			em=emrepository.save(em);
				}
				//model.addAttribute("EM", em);
				//model.addAttribute("codeEm", codeEm);


				return "redirect:/Admin/Em/tableFront/"+codedep;
				
			}
			
			
	
	//lance tout dep 
	
			@RequestMapping(value = "/Admin/lancetout/{codedep}")
			private String lancementdetou(Model model,@PathVariable(name = "codedep") String codedep ) {
				// List<Em> emsparsemestre = semestreRepository.findAll();
				Departement dep=new Departement();
				dep=departementRepository.dptByIdDep(codedep);
				List<Em> ems = emrepository.ListEmDpt(dep);
				List<Etudiant> listEtudByDep=etudiantRepository.listEtudiantparDep(dep);
				String [] listEmailsEtudByDep =new String[listEtudByDep.size()];
				for(int i=0;i<listEtudByDep.size();i++) {
					listEmailsEtudByDep[i]=listEtudByDep.get(i).getEmail();
				}
				String message=" ";
				for(Em em:ems) {
				em.setLance(true);
			em=emrepository.save(em);
			message+=em.getCodeEm()+ " , ";
				}
				//String [] to= {"elycheikh.mohamed15@gmail.com"};
				//String [] to= {"20047@esp.mr"};
				senderService.sendSimpleMessage(listEmailsEtudByDep, "Alerte 72h pour le departement "+codedep, "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
						+ " les éléments de module " + message+ " via le site de l'évaluation "
						+ " https://eva-ens.myddns.me \n"
						+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
				return "redirect:/Admin/Em/tableFront/"+codedep;
			}
			
			
			
			
			
			
			
			
			
			//annule lancement tout transversal
			@RequestMapping(value = "/Admin/annulelancementtout/trans/{semes}")
			private String annulelancementdetoutrans(Model model,@PathVariable(name = "semes") String semes ) {
				// List<Em> emsparsemestre = semestreRepository.findAll();
				Semestre sem= new Semestre();
				sem= semestreRepository.semById(semes);
				List<Em> ems = emrepository.ListEmTrans(sem);
				for(Em em:ems) {
			
				em.setLance(false);
			em=emrepository.save(em);
				}
				//model.addAttribute("EM", em);
				//model.addAttribute("codeEm", codeEm);


				return "redirect:/Admin/Em/tableFront/trans/"+semes;
			}
			///lancer tous Transversal
			@RequestMapping(value = "/Admin/lancetout/trans/{semes}")
			private String lancementdetoutrans(Model model,@PathVariable(name = "semes") String semes ) {
				// List<Em> emsparsemestre = semestreRepository.findAll();
				Semestre sem= new Semestre();
				sem= semestreRepository.semById(semes);
				List<Em> ems = emrepository.ListEmTrans(sem);
				List<Etudiant> listEtudTran=etudiantRepository.listEtudiantparSem(sem);
				String [] listEmailsEtud =new String[listEtudTran.size()];
				for(int i=0;i<listEtudTran.size();i++) {
					listEmailsEtud[i]=listEtudTran.get(i).getEmail();
				}
				String message=" ";
				for(Em em:ems) {
			
				em.setLance(true);
			em=emrepository.save(em);
			message+=em.getCodeEm()+ " , ";
				}
				//String [] to= {"20047@esp.mr"};
				//String [] to= {"elycheikh.mohamed15@gmail.com"};
				senderService.sendSimpleMessage(listEmailsEtud, "Alerte 72h", "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
						+ " les éléments de module " + message+ " via le site de l'évaluation "
						+ " https://eva-ens.myddns.me \n"
						+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
				


				return "redirect:/Admin/Em/tableFront/trans/"+semes;
			}
			
	
	
	
	
	
	/*
	//anule lancement tout dep
	@RequestMapping(value = "/Admin/annulelancementtout/{codedep}")
	private String annulelancementdetou(Model model,@PathVariable(name = "codedep") String codedep ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Departement dep=new Departement();
		dep=departementRepository.dptByIdDep(codedep);
		List<Em> ems = emrepository.ListEmDpt(dep);
		for(Em em:ems) {
	
		em.setLance(false);
	em=emrepository.save(em);
		}
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);


		return "redirect:/Admin/Em/IndexEM/Bilan/"+codedep;
	}
	//lance tout dep 
	
	@RequestMapping(value = "/Admin/lancetout/{codedep}")
	private String lancementdetou(Model model,@PathVariable(name = "codedep") String codedep ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Departement dep=new Departement();
		dep=departementRepository.dptByIdDep(codedep);
		List<Em> ems = emrepository.ListEmDpt(dep);
		List<Etudiant> listEtudByDep=etudiantRepository.listEtudiantparDep(dep);
		String [] listEmailsEtudByDep =new String[listEtudByDep.size()];
		for(int i=0;i<listEtudByDep.size();i++) {
			listEmailsEtudByDep[i]=listEtudByDep.get(i).getEmail();
		}
		String message=" ";
		for(Em em:ems) {
		em.setLance(true);
	em=emrepository.save(em);
	message+=em.getCodeEm()+ " , ";
		}
		//String [] to= {"elycheikh.mohamed15@gmail.com"};
		String [] to= {"20047@esp.mr"};
		senderService.sendSimpleMessage(to, "Alerte 72h pour le departement "+codedep, "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
				+ " les éléments de module " + message+ " via le site de l'évaluation "
				+ " https://eva-ens.myddns.me \n"
				+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
		return "redirect:/Admin/Em/IndexEM/Bilan/"+codedep;
	}
	
	
	
	
	
	
	
	
	
	//annule lancement tout transversal
	@RequestMapping(value = "/Admin/annulelancementtout/trans/{semes}")
	private String annulelancementdetoutrans(Model model,@PathVariable(name = "semes") String semes ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Semestre sem= new Semestre();
		sem= semestreRepository.semById(semes);
		List<Em> ems = emrepository.ListEmTrans(sem);
		for(Em em:ems) {
	
		em.setLance(false);
	em=emrepository.save(em);
		}
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);


		return "redirect:/Admin/Em/IndexEM/Bilan/trans/"+semes;
	}
	///lancer tous Transversal
	@RequestMapping(value = "/Admin/lancetout/trans/{semes}")
	private String lancementdetoutrans(Model model,@PathVariable(name = "semes") String semes ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Semestre sem= new Semestre();
		sem= semestreRepository.semById(semes);
		List<Em> ems = emrepository.ListEmTrans(sem);
		List<Etudiant> listEtudTran=etudiantRepository.listEtudiantparSem(sem);
		String [] listEmailsEtud =new String[listEtudTran.size()];
		for(int i=0;i<listEtudTran.size();i++) {
			listEmailsEtud[i]=listEtudTran.get(i).getEmail();
		}
		String message=" ";
		for(Em em:ems) {
	
		em.setLance(true);
	em=emrepository.save(em);
	message+=em.getCodeEm()+ " , ";
		}
		String [] to= {"20047@esp.mr"};
		//String [] to= {"elycheikh.mohamed15@gmail.com"};
		senderService.sendSimpleMessage(to, "Alerte 72h", "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
				+ " les éléments de module " + message+ " via le site de l'évaluation "
				+ " https://eva-ens.myddns.me \n"
				+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
		


		return "redirect:/Admin/Em/IndexEM/Bilan/trans/"+semes;
	}
	
	
	*/
	
	
	
	
	
	}
	

