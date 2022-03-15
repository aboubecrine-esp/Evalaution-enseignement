package com.eva.evaluationens.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;
@Controller
@RequestMapping(value="/Admin/Reponse")

public class ReponseController {
	
		
	
		@Autowired
	private ReponseRepository reponseRepository;
		@Autowired
		private Emrepository emrepository;
		@RequestMapping(value="/Index")
		private String Index(Model model) {
			List<Reponse> reps =reponseRepository.findAll();
			model.addAttribute("reponses", reps);
			return "reponses";
		}
		
			@RequestMapping(value="/ReponseParEM/{codeem}")
			private String IndexrepondeparEm(Model model,@PathVariable(name = "codeem") String codeem) {
				Em em= emrepository.FindById(codeem);
				List<Reponse> reps = reponseRepository.chercherReponseByEm(em);
				model.addAttribute("reponses", reps);
				return "reponses";
			}	
			@RequestMapping(value = "/Admin/Etudiant/form", method = RequestMethod.GET)
			public String formListRepParEM(Model model) {
				//model.addAttribute("etudiant", new Etudiant());
		/*
		 * List<Departement> depts = departementRepository.findAll();
		 * model.addAttribute("deps", depts);
		 */
				
				return "FormEtudiant";
			}
		
		
	}
