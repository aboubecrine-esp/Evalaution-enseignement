package com.eva.evaluationens.Controller;

import java.util.ArrayList;

import java.util.Iterator;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RestController;

import com.eva.evaluationens.dao.ReponseRepository;

import com.eva.evaluationens.dto.ReponsesCreationDto;

import com.eva.evaluationens.entities.Em;

import com.eva.evaluationens.entities.Reponse;

@RestController

public class ReponseSaveController {

	@Autowired

	private ReponseRepository reponseRepository;

	private static String VIRGULE = ",";

	@PostMapping(value = "/apiRest/SaveReponse", consumes = { "application/json" })
	public ResponseEntity<List<Reponse>> saveREp(@RequestBody ReponsesCreationDto reponsesCreationDto) {

		try {

			Em codeEm = reponsesCreationDto.getReponses().get(0).getCodeEm();

			List<Reponse> listrep = new ArrayList<Reponse>();

			listrep = reponseRepository.chercherReponseByEm(codeEm);

			isValide(reponsesCreationDto.getReponses());

			reponseRepository.saveAll(reponsesCreationDto.getReponses());

			List<Reponse> reps = reponseRepository.findAll();

			if (reponsesCreationDto.getReponses().isEmpty()) {

				return new ResponseEntity<>(HttpStatus.NO_CONTENT);

			}

			return new ResponseEntity<>(reponsesCreationDto.getReponses(), HttpStatus.OK);

		} catch (

		Exception e) {

			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);

		}

	}

	public List<Reponse> isValide(List<Reponse> reponse) {

		Iterator<Reponse> iterator = reponse.iterator();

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

		return reponse;

	}

}