package com.eva.evaluationens.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.eva.evaluationens.dao.AppUserRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.entities.AppUser;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.helper.ExcelUploader;
import com.eva.evaluationens.helper.ExcelUploaderEm;
@Service
public class ExcelService {
	@Autowired
	  EtudiantRepository etudiantrepository;
	@Autowired
	Emrepository emrepository;
	@Autowired
	AppUserRepository appUserRepository;
	  public void saveExcelEtudiant(MultipartFile file) throws IOException {
	 
	      List<Etudiant> Etudiants = ExcelUploader.Etudiants(file.getInputStream());
	      etudiantrepository.saveAll(Etudiants);
	      List<AppUser> Users = ExcelUploader.users(file.getInputStream());
	    appUserRepository.saveAll(Users);
 	  }

	  public List<Etudiant> getAllTutorials() {
	    return etudiantrepository.findAll();
	  }
	  public void saveExcelEm(MultipartFile file) throws IOException {
		  List<Em> Ems =new ArrayList<Em>();
	      Ems =ExcelUploaderEm.elementmodules(file.getInputStream());
	   // System.out.println(Ems);
	    emrepository.saveAll(Ems);

	  }
	  

}
