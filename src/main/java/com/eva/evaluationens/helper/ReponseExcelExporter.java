package com.eva.evaluationens.helper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
 

 
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import com.eva.evaluationens.entities.Question;
import com.eva.evaluationens.entities.Reponse;

public class ReponseExcelExporter {
	
	

	public static ByteArrayInputStream ReponseListToExcelFile(List<Reponse> reponses, List<Question> questions) {
		try(Workbook workbook = new XSSFWorkbook()){
			Sheet sheet = workbook.createSheet("Reponses");
			
			Row row = sheet.createRow(0);
	        CellStyle headerCellStyle = workbook.createCellStyle();
	        headerCellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
	        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        // Creating header
	        
	        Cell cell = row.createCell(0);
	        cell.setCellValue(questions.get(0).getQuestion());
	        cell.setCellStyle(headerCellStyle);
	        
	        
	        cell = row.createCell(1);
	        cell.setCellValue(questions.get(1).getQuestion());
	        cell.setCellStyle(headerCellStyle);
	        
	        cell = row.createCell(2);
	        cell.setCellValue(questions.get(2).getQuestion());
	        cell.setCellStyle(headerCellStyle);
	       
	        //for (Reponse r:reponses) {
	        int a=0;
	        int b=0;
	        int c=0;
	        
	        for(int i = 0; i < reponses.size(); i++) {
	        	Row dataRow = sheet.createRow(i+1); 
	        	if (reponses.get(i).getIdQuestion().getqId()== (long) 19) {
	        		Row dataRowa = sheet.getRow(a+1);	
	        	dataRowa.createCell(0).setCellValue(reponses.get(i).getRep());
	        	a+=1;
	        	}
	        		
	        	else if (reponses.get(i).getIdQuestion().getqId()== (long) 20) {
	        		Row dataRowb = sheet.getRow(b+1);
		        	dataRowb.createCell(1).setCellValue(reponses.get(i).getRep());
		        	b+=1;
	        	}
	        	else {
	        		Row dataRowc = sheet.getRow(c+1);
		        	dataRowc.createCell(2).setCellValue(reponses.get(i).getRep());
		        	c+=1;
	        	}
	        }
	        
	        // Making size of column auto resize to fit with data
	        sheet.autoSizeColumn(0);
	        sheet.autoSizeColumn(1);
	        sheet.autoSizeColumn(2);
	        //sheet.autoSizeColumn(3);
	        
	        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	        workbook.write(outputStream);
	        return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException ex) {
			ex.printStackTrace();
			return null;
		}
	}

}
