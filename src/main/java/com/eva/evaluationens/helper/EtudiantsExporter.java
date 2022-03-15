package com.eva.evaluationens.helper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Etudiant;
import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;

public class EtudiantsExporter {
	
	public static ByteArrayInputStream EtudiantsListToExcelFile(List<Etudiant> etudiants) {
		try(Workbook workbook = new XSSFWorkbook()){
			Sheet sheet = workbook.createSheet("Etudiants");
			
			Row row = sheet.createRow(0);
	        CellStyle headerCellStyle = workbook.createCellStyle();
	        headerCellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
	        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        // Creating header
	        
	        Cell cell = row.createCell(0);
	        cell.setCellValue("Matricule");
	        cell.setCellStyle(headerCellStyle);
	        
	        
	        cell = row.createCell(1);
	        cell.setCellValue("Nom");
	        cell.setCellStyle(headerCellStyle);
	        
	        cell = row.createCell(2);
	        cell.setCellValue("Prénom");
	        cell.setCellStyle(headerCellStyle);
	        
	        cell = row.createCell(3);
	        cell.setCellValue("Email");
	        cell.setCellStyle(headerCellStyle);
	        
	        cell = row.createCell(4);
	        cell.setCellValue("Département");
	        cell.setCellStyle(headerCellStyle);
	        
	        cell = row.createCell(5);
	        cell.setCellValue("Semestre");
	        cell.setCellStyle(headerCellStyle);
	        
	       
	     // Creating data rows for each reponse
	        Row dataRowcateg1 = sheet.createRow(1);
	        
	        for(int i = 0; i < etudiants.size(); i++) {
	        	Row dataRow = sheet.createRow(i + 1);
	        	dataRow.createCell(0).setCellValue(etudiants.get(i).getMatricule());
	        	dataRow.createCell(1).setCellValue(etudiants.get(i).getNom());
	        	dataRow.createCell(2).setCellValue(etudiants.get(i).getPrenom());
	        	dataRow.createCell(3).setCellValue(etudiants.get(i).getEmail());
	        	dataRow.createCell(4).setCellValue(etudiants.get(i).getDep().getCodedpt());
	        	dataRow.createCell(5).setCellValue(etudiants.get(i).getSemestre().getCodeSemestre());
	        }
	       
	        
	        // Making size of column auto resize to fit with data
	        sheet.autoSizeColumn(0);
	        sheet.autoSizeColumn(1);
	        sheet.autoSizeColumn(2);
	        sheet.autoSizeColumn(3);
	        sheet.autoSizeColumn(4);
	        sheet.autoSizeColumn(5);
	        
	        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	        workbook.write(outputStream);
	        return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException ex) {
			ex.printStackTrace();
			return null;
		}
	}
	
	public static ByteArrayInputStream EtudiantsNonEvaListToExcelFile(Map<Etudiant,List<Em>> emNonEvaByEtu) {
		try(Workbook workbook = new XSSFWorkbook()){
			Sheet sheet = workbook.createSheet("Etudiants");
			
			Row row = sheet.createRow(0);
	        CellStyle headerCellStyle = workbook.createCellStyle();
	        headerCellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
	        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        // Creating header
	        
	        Cell cell = row.createCell(0);
	        cell.setCellValue("Matricule/Ems");
	        cell.setCellStyle(headerCellStyle);
	        sheet.autoSizeColumn(0);
	        
	       
	       int nbligne=1;
	       for(Etudiant e:emNonEvaByEtu.keySet()) {
	    	   Row dataRow = sheet.createRow(nbligne);
	    	   dataRow.createCell(0).setCellValue(e.getMatricule());
	    	   for(int i=0;i<emNonEvaByEtu.get(e).size();i++) {
	    		   dataRow.createCell(i+1).setCellValue(emNonEvaByEtu.get(e).get(i).getCodeEm());
	    		   sheet.autoSizeColumn(i+1);
	    	   }
	    	   nbligne++;
	       }
	    
	       
	        
	        // Making size of column auto resize to fit with data
	        
	        
	        
	        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	        workbook.write(outputStream);
	        return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException ex) {
			ex.printStackTrace();
			return null;
		}
	}

}
