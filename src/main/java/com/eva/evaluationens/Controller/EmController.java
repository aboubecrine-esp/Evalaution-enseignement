package com.eva.evaluationens.Controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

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
