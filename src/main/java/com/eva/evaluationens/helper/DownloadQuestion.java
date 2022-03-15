package com.eva.evaluationens.helper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.entities.Reponse;

public class DownloadQuestion {

	public static ByteArrayInputStream ReponseListToExcelFile(List<QuestionDto> reponses, float score) {
		try(Workbook workbook = new XSSFWorkbook()){
			Sheet sheet = workbook.createSheet("Reponses");
			
			Row row = sheet.createRow(0);
	        CellStyle headerCellStyle = workbook.createCellStyle();
	        headerCellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
	        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        // Creating header
	        Cell cell = row.createCell(0);
			/*
			 * cell.setCellValue("Question"); cell.setCellStyle(headerCellStyle);
			 */
	        
	        cell = row.createCell(8);
	        cell.setCellValue("Non");
	       // cell.setCellStyle(headerCellStyle);
	
	        cell = row.createCell(9);
	        cell.setCellValue("Plutôt non");
	      //  cell.setCellStyle(headerCellStyle);
	
	        cell = row.createCell(10);
	        cell.setCellValue("Plutôt oui ");
	       // cell.setCellStyle(headerCellStyle);
	        cell = row.createCell(11);
	        cell.setCellValue("Oui ");
	       // cell.setCellStyle(headerCellStyle);
	        
	        // Creating data rows for each reponse
	        Row dataRowcateg1 = sheet.createRow(1);
	        //Cell cell1 = dataRowcateg1.createCell(0);

        	dataRowcateg1.createCell(0).setCellValue(reponses.get(0).getCategid().getTitrecatg());
        	dataRowcateg1.setRowStyle(headerCellStyle);
	        for(int i = 0; i < 3; i++) {
	        	
	        	Row dataRow = sheet.createRow(i + 2);
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	        }
	        Row dataRowcateg2 = sheet.createRow(5);
        	dataRowcateg2.createCell(0).setCellValue(reponses.get(3).getCategid().getTitrecatg());
        	dataRowcateg2.setRowStyle(headerCellStyle);
	        for(int i = 3; i < 6; i++) {
	        	Row dataRow = sheet.createRow(i + 3);
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	        }
	        Row dataRowcateg3 = sheet.createRow(9);
        	dataRowcateg3.createCell(0).setCellValue(reponses.get(6).getCategid().getTitrecatg());
        	dataRowcateg3.setRowStyle(headerCellStyle);
	        for(int i = 6; i < 9; i++) {
	        	Row dataRow = sheet.createRow(i + 4);
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	        }
	        Row dataRowcateg4 = sheet.createRow(13);
        	dataRowcateg4.createCell(0).setCellValue(reponses.get(9).getCategid().getTitrecatg());
        	dataRowcateg4.setRowStyle(headerCellStyle);
	        for(int i = 9; i < 12; i++) {
	        	Row dataRow = sheet.createRow(i + 5);
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	        }
	        Row dataRowcateg5 = sheet.createRow(17);
        	dataRowcateg5.createCell(0).setCellValue(reponses.get(12).getCategid().getTitrecatg());
        	dataRowcateg5.setRowStyle(headerCellStyle);
	        for(int i = 12; i < 15; i++) {
	        	Row dataRow = sheet.createRow(i + 6);
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	        }
	
	        Row dataRowcateg6 = sheet.createRow(21);
        	dataRowcateg6.createCell(0).setCellValue(reponses.get(15).getCategid().getTitrecatg());
        	dataRowcateg6.setRowStyle(headerCellStyle);
	        int lastrow=22;
        	for(int i = 15; i <18; i++) {
	        	Row dataRow = sheet.createRow(i + 7);
	        	lastrow +=1;
	        	dataRow.createCell(0).setCellValue(reponses.get(i).getQuestion());
	        	dataRow.createCell(8).setCellValue(reponses.get(i).getNbNon());
	        	dataRow.createCell(9).setCellValue(reponses.get(i).getNbPlutotNon());
	        	dataRow.createCell(10).setCellValue(reponses.get(i).getNbPlutoOui());
	        	dataRow.createCell(11).setCellValue(reponses.get(i).getNbOui());
	          
        	}
	
	        
	        
	        
	        
	        
	        Row dataRowSCore = sheet.createRow(lastrow);
	        dataRowSCore.createCell(0).setCellValue("Score " );
	        dataRowSCore.getCell(0).setCellStyle(headerCellStyle);
	        
	        dataRowSCore.createCell(1).setCellValue(score + " % ");
	        // Making size of column auto resize to fit with data
			/*
			 * sheet.autoSizeColumn(0); sheet.autoSizeColumn(1); sheet.autoSizeColumn(2);
			 * sheet.autoSizeColumn(3); sheet.autoSizeColumn(4);
			 */
	        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	        workbook.write(outputStream);
	        return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException ex) {
			ex.printStackTrace();
			return null;
		}
	}
}
	        