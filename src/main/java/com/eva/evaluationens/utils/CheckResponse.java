package com.eva.evaluationens.utils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.eva.evaluationens.entities.Reponse;

public class CheckResponse {
	
	private static String VIRGULE =",";

	
	public  List<Reponse> isValide(List<Reponse> reponse) {
	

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
