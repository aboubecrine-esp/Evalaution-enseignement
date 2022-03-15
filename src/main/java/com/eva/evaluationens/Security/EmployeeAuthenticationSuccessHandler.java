package com.eva.evaluationens.Security;


import java.io.IOException;
import java.security.Principal;
import java.util.Collection;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.eva.evaluationens.dao.AppUserRepository;
import com.eva.evaluationens.entities.AppUser;

@Component
public class EmployeeAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
	private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
	@Autowired
	private AppUserRepository appUserRepository;
	@Override
	public void onAuthenticationSuccess(HttpServletRequest arg0, HttpServletResponse arg1,
			Authentication authentication) throws IOException, ServletException {
		boolean hasEtudiantRole = false;
		boolean hasAdminRole = false;
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		for (GrantedAuthority grantedAuthority : authorities) {
			if (grantedAuthority.getAuthority().equals("Etudiant")) {
				
				hasEtudiantRole = true;
				break;
			} else if (grantedAuthority.getAuthority().equals("Admin")) {
				hasAdminRole = true;
				break;
			}
		}
		
	
		String email = authentication.getName();
		AppUser user = new AppUser();
		user=appUserRepository.findByEmail(email);
		if (hasEtudiantRole) {
			redirectStrategy.sendRedirect(arg0, arg1, "/Etudiant");
		} 
		 else if (hasAdminRole && user.isStatus()==false) {
				redirectStrategy.sendRedirect(arg0, arg1, "/changePassAdmin");
			} 
		else if (hasAdminRole ) {
			redirectStrategy.sendRedirect(arg0, arg1, "/Admin");
		} 
	 
		else {
			throw new IllegalStateException();
		}
	}

}