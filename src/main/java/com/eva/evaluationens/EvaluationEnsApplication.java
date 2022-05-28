package com.eva.evaluationens;

import java.security.SecureRandom;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.eva.evaluationens.dao.AppRoleRepository;
import com.eva.evaluationens.dao.AppUserRepository;
import com.eva.evaluationens.dao.CategorieRepository;
import com.eva.evaluationens.dao.DepartementRepository;
import com.eva.evaluationens.dao.Emrepository;
import com.eva.evaluationens.dao.EtudiantRepository;
import com.eva.evaluationens.dao.QuestionRepository;
import com.eva.evaluationens.dao.ReponseRepository;
import com.eva.evaluationens.dao.SemestreRepository;
import com.eva.evaluationens.entities.AppRole;
import com.eva.evaluationens.entities.AppUser;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;
import com.eva.evaluationens.entities.Semestre;

@SpringBootApplication
public class EvaluationEnsApplication  implements CommandLineRunner {
	
	@Autowired
	private AppUserRepository appUserRepository;
	@Autowired
	private AppRoleRepository appRoleRepository;
	@Autowired
	private QuestionRepository questionRepository;
	@Autowired
	private CategorieRepository categRepository;
	@Autowired
	private Emrepository emrepository;
	@Autowired
	private DepartementRepository dptRepository;

	@Autowired
	private EtudiantRepository etudiantRepository;
	@Autowired
	private ReponseRepository reponseRepository;
	@Autowired
	private SemestreRepository semestreRepository;
	@Autowired
	private RepositoryRestConfiguration restConfiguration;

	public static void main(String[] args) {
		SpringApplication.run(EvaluationEnsApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		AppRole r1= new AppRole("Etudiant");
		AppRole r2= new AppRole("Admin");

		appRoleRepository.save(r1);
		appRoleRepository.save(r2);

		Collection<AppRole> listrole =new ArrayList<AppRole>();
		Collection<AppRole> listroleAdmi =new ArrayList<AppRole>();
		listroleAdmi.add(r2);
		listrole.add(r1);
		BCryptPasswordEncoder bcryptPaswwordEncoder=new BCryptPasswordEncoder(10, new SecureRandom());
		String userPasswordEncrypted = bcryptPaswwordEncoder.encode("1234");
		//AppUser u6 =new AppUser("admin@esp.mr", userPasswordEncrypted, listroleAdmi);
		AppUser u7 =new AppUser("admin2@esp.mr", userPasswordEncrypted, listroleAdmi);
		//appUserRepository.save(u6);
		appUserRepository.save(u7);

		/* 	AppUser u1 =new AppUser("19085@esp.mr", userPasswordEncrypted, listrole);
		AppUser u2 =new AppUser("19066@esp.mr", userPasswordEncrypted, listrole);
		AppUser u3 =new AppUser("19008@esp.mr", userPasswordEncrypted, listrole);
		AppUser u4 =new AppUser("admin@esp.mr", userPasswordEncrypted, listroleAdmi);
		AppUser u5 =new AppUser("19105@esp.mr", userPasswordEncrypted, listrole);
		AppUser u6 =new AppUser("didi.ouldmoctar@esp.mr", userPasswordEncrypted, listroleAdmi);
		AppUser u7 =new AppUser("19060@esp.mr", userPasswordEncrypted, listrole);
		AppUser u8 =new AppUser("19003@esp.mr", userPasswordEncrypted, listrole);
		AppUser u9 =new AppUser("19041@esp.mr", userPasswordEncrypted, listrole);
		AppUser u10 =new AppUser("18076@esp.mr", userPasswordEncrypted, listrole);
		AppUser u11 =new AppUser("20003@esp.mr", userPasswordEncrypted, listrole);

		appUserRepository.save(u1);
		appUserRepository.save(u2);
		appUserRepository.save(u3);
		appUserRepository.save(u4);
		appUserRepository.save(u5);
		appUserRepository.save(u6);
		appUserRepository.save(u7);
		appUserRepository.save(u8);

		appUserRepository.save(u9);
		appUserRepository.save(u10);
		appUserRepository.save(u11);

*/
		
		Categorie c1 = new Categorie((long) 1, "L'organisation du cours");
		Categorie c2 = new Categorie((long) 2, "Le contenu du cours");
		Categorie c3 = new Categorie((long) 3, "Les supports de cours");
		Categorie c4 = new Categorie((long) 4, "Les interactions");
		Categorie c5 = new Categorie((long) 5, "Les méthodes d'enseignement");
		Categorie c6 = new Categorie((long) 6, "L'Évaluation des connaissance et des compétences");
		Categorie c7 = new Categorie((long) 7, "ouvert");
		categRepository.save(c1);
		categRepository.save(c2);
		categRepository.save(c3);
		categRepository.save(c4);
		categRepository.save(c5);
		categRepository.save(c6);
		categRepository.save(c7);
	//	Question q1=new Question((long) 1, "Les objectifs du cours ont été expliqués?", c1);
		questionRepository.save(new Question((long) 1, "La fiche élément du module a été présentée?", c1));
		questionRepository.save(new Question((long) 2, "Le déroulement du cours a été clairement présenté ?", c1));
		questionRepository.save(new Question((long) 3, "Le cours était équilibré entre le nombre d'heures CM TD et TP?", c1));

		questionRepository.save(new Question((long) 4, "Le cours était bien structuré?", c2));
		questionRepository.save(new Question((long) 5, "Les contenus du cours étaient clairs? ", c2));
		questionRepository.save(new Question((long) 6, "Les notions importantes ont été suffisamment développées? ", c2));
		questionRepository.save(new Question((long) 7, "Les supports de cours étaient utiles?", c3));
		questionRepository.save(new Question((long) 8, "La documentation (polycopié énoncés TD sujet TP ) vous ont aidé à comprendre les notions ?", c3));
		questionRepository.save(new Question((long) 9, "Les TP planifiés dans le PED ont été réalisés?", c3));
		questionRepository.save(new Question((long) 10, "Vous étiez encouragé à vous exprimer et à poser des question?", c4));
		questionRepository.save(new Question((long) 11, "Vous avez obtenu des réponses satisfaisantes à vos questions?", c4));
		questionRepository.save(new Question((long) 12, "L'enseignant était disponible pour répondre à vos questions en dehors des cours?", c4));
		questionRepository.save(new Question((long) 13, "Les activités proposées pendant le cours ont nécessité votre participation active?", c5));
		questionRepository.save(new Question((long) 14, "Le groupe était dynamique et participait volontiers aux activités, répondait aux questions ?", c5));
		questionRepository.save(new Question((long) 15, "Les méthodes d'enseignement vous ont permis d'acquérir les compétences visées?", c5));
		questionRepository.save(new Question((long) 16, "Les modalités d'évaluation ont été clairement présentées?", c6));
		questionRepository.save(new Question((long) 17, "Les consignes pour la réalisation des travaux de l'évaluation des compétences étaient claires?", c6));
		questionRepository.save(new Question((long) 18, "Des retours utiles ont été faits à propos des travaux et examens?", c6));
		questionRepository.save(new Question((long) 19, "Citez quelles sont les capacités que vous pensez avoir acquises?", c7));
		questionRepository.save(new Question((long) 20, "Quels étaient selon vous les points forts de ce cours?", c7));
		questionRepository.save(new Question((long) 21, "Quels étaient selon vous les points faibles de ce cours?", c7));

		questionRepository.findAll().forEach(q -> {
			System.out.println(q.toString());
		});
		
		Categorie c= categRepository.FindcaById((long)1);
		Collection<Question> li = c.getQuestion();
		System.out.println(li);
		
		/*
		/*
		 * for (Question question : li) { System.out.println(question); }
		 */
		System.out.println("###################");
		
	
		
		
		categRepository.findAll().forEach(ca -> {
			System.out.println(ca.toString());
		});

		System.out.println("**************************************");
		System.out.println(c1.getQuestion());
		/*
		Semestre s1 =new Semestre("S1");
		Semestre s2 =new Semestre("S2");
		Semestre s3 =new Semestre("S3");
		Semestre s4 =new Semestre("S4");
		Semestre s5 =new Semestre("S5");
		Semestre s6 =new Semestre("S6");
		semestreRepository.save(s1);
		semestreRepository.save(s2);
		semestreRepository.save(s3);
		semestreRepository.save(s4);
		semestreRepository.save(s5);
		semestreRepository.save(s6);*/


		System.out.println("---------semestres");
		semestreRepository.findAll().forEach(s -> {
			System.out.println(s.toString());
		});


		
		Departement d1 = new Departement("IRT", "Informatique, Réseaux et Télécommunications");
		Departement d2 = new Departement("MPG", "Mines, Pétrole et Gaz");
		Departement d3 = new Departement("GM", "Génie Mécanique");
		Departement d4 = new Departement("GE", "Génie Electrique");
		Departement d5 = new Departement("GC-HE", "Génie civil, Hydraulique et Environnement");
		//Departement d7= new Departement("GC", "Genie Civile");
		Departement d6 = new Departement("SID", "Statistique et Ingénierie des Données");
		dptRepository.save(d1);
		dptRepository.save(d2);
		dptRepository.save(d3);
		dptRepository.save(d4);
		dptRepository.save(d5);
		dptRepository.save(d6);
		//dptRepository.save(d7);
		dptRepository.findAll().forEach(d -> {
			System.out.println(d.toString());
		});
		
		/*Em em1=new Em("IRT331", "JAVA/JEE", null, d1, s3);
		
		
		emrepository.save(new Em("IRT31", "Développement  JEE", d1, s3));
		emrepository.save(new Em("IRT32", "Intelligence artificielle", d1, s3));
		emrepository.save(new Em("IRT33", "Théorie des langages et compilation	", null, d1, s3));
		emrepository.save(new Em("IRT34", "Réseaux informatiques", null, d1, s3));
		emrepository.save(new Em("IRT35", "Communications numériques", null, d1, s3));
		emrepository.save(new Em("IRT36", "Systèmes d'exploitation I (Windows server, Unix)", null, d1, s3));
		emrepository.save(new Em("IRT37", "Système logique", null, d1, s3));
		emrepository.save(new Em("IRT38", "Microprocesseur & microcontrôleur", null, d1, s3));

		
		emrepository.save(new Em("HE31", "Anglais", null, null, s3));
		emrepository.save(new Em("HE32", "Projet professionnel et personnel (PPP)", null, null, s3));
		emrepository.save(new Em("HE33", "Socoilogie et entreprise", null, null, s3));
		emrepository.save(new Em("HE34", "Gestion d'entreprise", null, null, s3));
		emrepository.save(new Em("HE35", "Projet industriel en Entreprise (PIE)", null, null, s3));


		
		emrepository.save(new Em("TC222", "Informatique", null, null, s1));

System.out.println(em1.getRep());
		emrepository.findAll().forEach(em -> {
			System.out.println(em.toString());

		}); 

		Etudiant et1 = new Etudiant((long) 19066, "mbarek", "aicha", "19066@esp.mr", d2, new Semestre("S3"));
		Etudiant et2 = new Etudiant((long) 2001, "aly", "hana", "2001@esp.mr", null, new Semestre("S1"));
		etudiantRepository.save(et2);

		etudiantRepository
				.save(new Etudiant((long) 19085, "Elyaghouby", "aminetou", "19085@esp.mr", d1, new Semestre("S3")));
		etudiantRepository
		.save(new Etudiant((long) 19105, "MEDE", "Oumoulmouminine", "19105@esp.mr", d2, new Semestre("S3")));
		etudiantRepository.save(new Etudiant((long) 19066, "mbarek", "aicha", "19066@esp.mr", d1, new Semestre("S3")));
		etudiantRepository
				.save(new Etudiant((long) 19008, "cheykhneda", "fatimetou", "19008@esp.mr", d1, new Semestre("S3")));
		etudiantRepository.findAll().forEach(e -> {
			System.out.println(e.toString());
		}); 
	//	System.out.println(d1.getEm());
		System.out.println(emrepository.ListEm((long) 19085));

		//System.out.println(emrepository.ListEmtransversal((long) 19066));
		
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

		
		
	reponseRepository.findAll().forEach(r -> {
				 System.out.println(r.toString()); });
	
		
		emrepository.findAll().forEach(em -> {
			System.out.println(em.getDep());

		}); */
	}
	

}
