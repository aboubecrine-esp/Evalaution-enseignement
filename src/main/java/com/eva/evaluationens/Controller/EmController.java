package com.eva.evaluationens.Controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ConcurrentTaskScheduler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.SemestreRepository;
import com.eva.evaluationens.dto.EmDto;
import com.eva.evaluationens.dto.ReponsesCreationDto;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.*;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;
import com.eva.evaluationens.services.EmailSenderService;

@Controller
@RequestMapping(value = "/Admin/Em")
public class EmController {
	@Autowired
	private ReponseRepository reponseRepository;
	@Autowired
	private EtudiantRepository etudiantRepository;
	@Autowired
	private Emrepository emRepository;
	@Autowired
	private SemestreRepository semestreRepository;
	@Autowired
	private DepartementRepository dptRepository;
	@Autowired
	private EmailSenderService senderService;
	
	//Tables specialite
	@GetMapping("/tableFront/{codedpt}")
	public String tableFrontDep(Model model,@PathVariable(name = "codedpt") String codedpt) {	
		Departement dpt=new Departement();
		dpt=dptRepository.dptByIdDep(codedpt);
		String titre=dpt.getTitreDpt();
		List<Em> ems = emRepository.ListEmDpt(dpt);

		model.addAttribute("listeEM", ems);
		model.addAttribute("codedep",codedpt);
		model.addAttribute("titreDep",titre);
		boolean pole=false;
		model.addAttribute("pole", pole);

		return "tableFront";
		}
	//table transversale
	@RequestMapping(value = "/tableFront/trans/{semes}")
	private String tableFrontSem(Model model,@PathVariable(name = "semes") String semes) {
		Semestre sem= new Semestre();
		sem= semestreRepository.semById(semes);
		List<Em> ems = emRepository.ListEmTrans(sem);
		model.addAttribute("listeEM", ems);
		boolean pole=true;
		model.addAttribute("pole", pole);
		model.addAttribute("semes", semes);

		return "tableFront";
	}
	
	
	//@DateTimeFormat(pattern = "dd/MM/yyyy h:mm a")
	@RequestMapping(value = "lanceNew/{codeem}")
	private String lancement(Model model,@PathVariable(name = "codeem") String codeem ) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		   LocalDateTime now = LocalDateTime.now(); 
		    
		    Date date=Date.from(now.atZone(ZoneId.systemDefault())
	    		      .toInstant());
		Em em=new Em();
		em=emRepository.emByIdEm(codeem);
		em.setLance(true);
		em.setDate(date);
		emRepository.save(em);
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
			senderService.sendSimpleMessage(listEmailsEtu, "Alerte 72h pour "+codeem, "Chers élèves-ingénieurs\nvous avez 72h pour évaluer"
					+ " l'élément de module "+codeem+" via le site de l'évaluation "
					+ " https://eva-ens.myddns.me \n"
					+ "Merci de votre contribution à l'amélioration continue de l'enseignement à l'ESP.");
			return "redirect:/Admin/Em/tableFront/trans/"+em.getSemestre().getCodeSemestre();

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

				return "redirect:/Admin/Em/tableFront/"+em.getDep().getCodedpt();
				
		
			}
	
	@RequestMapping(value = "/annulelancementNew/{codeem}")
	private String annulelancement(Model model,@PathVariable(name = "codeem") String codeem) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		Em em=new Em();
		 em=emRepository.emByIdEm(codeem);
		em.setLance(false);
	em=emRepository.save(em);
		//model.addAttribute("EM", em);
		//model.addAttribute("codeEm", codeEm);
    if(em.getDep()==null) {
	return "redirect:/Admin/Em/tableFront/trans/"+em.getSemestre().getCodeSemestre();
    }
    return "redirect:/Admin/Em/tableFront/"+em.getDep().getCodedpt();
	}
	
	
	
	
	
	// ##############################################################################//
		//   SHEDULING  TASKS CONFIGURATION //
		private TaskScheduler scheduler;

		Runnable exampleRunnable = new Runnable(){
			@Override
		    public void run() {
		        System.out.println("Works");
		    
	    
		    }
		};

		private String codeemScheduler ;
		private Model modell ;
		@Async
		public void executeTaskT(Date date) {
		    ScheduledExecutorService localExecutor = Executors.newSingleThreadScheduledExecutor();
		    scheduler = new ConcurrentTaskScheduler(localExecutor);

		    scheduler.schedule(exampleRunnable, date); 
		    lancement(modell, codeemScheduler);
		}

		// end configuration //

		//lancement(Model model,@PathVariable(name = "codeem") String codeem )
		@PostMapping("/timeDate/{codeem}") // @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date date
		private String timeDateForm(@RequestParam(value = "date", required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date date,@RequestParam(value = "time", required = true) String time,Model model,@PathVariable(name = "codeem") String codeem ) {
	       
			codeemScheduler = codeem;
			modell = model;
			
			String  hh=time.split(":",2)[0];
			String  mm=time.split(":",2)[1];
			
			date.setHours(Integer.parseInt(hh));
			date.setMinutes(Integer.parseInt(mm));
			executeTaskT(date);
			
			return  "redirect:/Admin/Em/IndexEM/Bilan/IRT";
				
		}
		
		
		
		
		
		
	@RequestMapping(value = "/Index")
	private String Index(Model model) {
		List<Em> ems = emRepository.findAll();
		List<Departement> dpts= dptRepository.findAll();
		model.addAttribute("ems", ems);
	//	model.addAttribute("dpts", ems);
		return "ems";
	}
	
	
	/*@RequestMapping(value="/IndexEM")
	private String ListEm(Model model) {
		//List<Em> emsparsemestre = semestreRepository.findAll();
		List<Em> ems =emRepository.findAll();
		model.addAttribute("listeEM", ems);
		
		return "reponseParEm";
	}*/

	@RequestMapping(value = "/IndexEM/Bilan/{codedpt}")
	private String ListEmparDpt(Model model,@PathVariable(name = "codedpt") String codedpt ) {
		Departement dpt=new Departement();
		dpt=dptRepository.dptByIdDep(codedpt);
		List<Em> ems = emRepository.ListEmDpt(dpt);
		model.addAttribute("listeEM", ems);
		model.addAttribute("codedep",codedpt);
		boolean pole=false;
		model.addAttribute("pole", pole);
	//	model.addAttribute("codedpt", codedpt);

		
		return "reponseParEm";
	}
	
	
	/**
	 *  @RequestMapping(value = "/IndexEM/Bilan/trans")
	private String ListSemestreModel model,@PathVariable(name = "codedpt") String codedpt ) {
		Departement dpt=new Departement();
		dpt=dptRepository.dptByIdDep(codedpt);
		List<Em> ems = emRepository.ListEmDpt(dpt);
		model.addAttribute("listeEM", ems);
		return "semestres";
	} */
	
	@RequestMapping(value = "/IndexEM/Bilan/trans/{semes}")
	private String ListEmTransparSem(Model model,@PathVariable(name = "semes") String semes) {
		Semestre sem= new Semestre();
		sem= semestreRepository.semById(semes);
		List<Em> ems = emRepository.ListEmTrans(sem);
		model.addAttribute("listeEM", ems);
		boolean pole=true;
		model.addAttribute("pole", pole);
		model.addAttribute("semes", semes);

		return "reponseParEm";
	}

	

	
	@RequestMapping(value = "/IndexEM/{codeem}", method = RequestMethod.GET)
	public String listparrep(Model model, @PathVariable(name = "codeem") String codeem) {

		Em ElementModule = new Em();
		ElementModule = emRepository.FindById(codeem);
		model.addAttribute("codeem", codeem);
		model.addAttribute("titreEM", ElementModule.getTitreEM());
		List<Reponse> listreponses = new ArrayList<Reponse>();
		listreponses = reponseRepository.chercherReponseByEm(ElementModule);

		model.addAttribute("reponses", listreponses);

		return "listReponseParEm";

	}

	@RequestMapping(value = "/IndexEmRep")
	private String PourcentageRepEm(Model model) {
		// List<Em> emsparsemestre = semestreRepository.findAll();
		List<Em> emsLance=emRepository.ListEmLance();
		System.out.println("Ems Lanceeeeeeeeeee");
		System.out.println(emsLance);
		
		List<Em> emsNonLance=emRepository.ListEmNonLance();
		System.out.println("Ems Non Lanceeeeeeeeeee");
		System.out.println(emsNonLance);
		
		
		
		
		List<Em> ems = emRepository.findAll();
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
		
		model.addAttribute("emDto", emDto);

		return "BilanEM";
	}

}
