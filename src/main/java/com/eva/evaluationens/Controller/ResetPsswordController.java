package com.eva.evaluationens.Controller;

import java.security.Principal;
import java.util.List;

import org.codehaus.groovy.tools.shell.util.MessageSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.eva.evaluationens.dao.AppUserRepository;
import com.eva.evaluationens.entities.AppUser;
import com.eva.evaluationens.entities.Departement;
@Controller
@RequestMapping("/passwordResetController")
public class ResetPsswordController {
	private static final String REDIRECT_LOGIN = "redirect:/login";
	private static final String MSG = "resetPasswordMSG";

	

}
