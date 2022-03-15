package com.eva.evaluationens.helper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.eva.evaluationens.entities.Departement;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Semestre;

public class ExcelUploaderEm {
	public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
	static String[] HEADERs = { "CodeEM", "Intitulé EM", "Semestre", "Département" };
	static String SHEET = "Feuil1";
	
	public static List<Em> elementmodules(InputStream is) {
		try {
			Workbook workbook = new XSSFWorkbook(is);

			Sheet sheet = workbook.getSheet(SHEET);
			Iterator<Row> rows = sheet.iterator();

			List<Em> ems = new ArrayList<Em>();

			int rowNumber = 0;
			while (rows.hasNext()) {
				Row currentRow = rows.next();

				// skip header
				if (rowNumber == 0) {
					rowNumber++;
					continue;
				}

				Iterator<Cell> cellsInRow = currentRow.iterator();
				Em em=new Em();
				Semestre semestre = new Semestre();
				Departement departemet = new Departement();

				int cellIdx = 0;
				while (cellsInRow.hasNext()) {
					Cell currentCell = cellsInRow.next();

					switch (cellIdx) {
					case 0:
						
						em.setCodeEm( currentCell.getStringCellValue());
						
						break;

					case 1:
						em.setTitreEM(currentCell.getStringCellValue());
						
						break;

					case 2:
						semestre.setCodeSemestre(currentCell.getStringCellValue());
						
						break;

					case 3:
						departemet.setCodedpt(currentCell.getStringCellValue());						
						break;

				

				

					default:
						break;
					}

					cellIdx++;
				}
				if(semestre.getCodeSemestre()!="") {
					em.setSemestre(semestre);					}
	           if(departemet.getCodedpt()!="") {
					em.setDep(departemet);
	           }
				
				ems.add(em);
				
			}

			workbook.close();

			return ems;
		} catch (IOException e) {
			throw new RuntimeException("fail to parse Excel file: " + e.getMessage());
		}
	}
	
}
