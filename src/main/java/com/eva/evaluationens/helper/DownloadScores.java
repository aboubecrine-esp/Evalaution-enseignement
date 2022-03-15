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

import com.eva.evaluationens.dto.QuestionDto;
import com.eva.evaluationens.entities.Categorie;
import com.eva.evaluationens.entities.Em;
import com.eva.evaluationens.entities.Reponse;

public class DownloadScores {

	public static ByteArrayInputStream ReponseListToExcelFile(List<Em> listEm,Map<Categorie,Map<Em,Float>> axeEmScore) {
		try(Workbook workbook = new XSSFWorkbook()){
			//Map<Em,Float> emScore
			Sheet sheet = workbook.createSheet("Scores");
			
			Row row = sheet.createRow(0);
	        CellStyle headerCellStyle = workbook.createCellStyle();
	        headerCellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
	        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        // Creating header
	        Cell cell = row.createCell(0);
			
			  cell.setCellValue("Ems/Axes"); 
			  cell.setCellStyle(headerCellStyle);
			 
			  for(int i=0;i<listEm.size();i++) {
			        cell = row.createCell(i+1);
			       cell.setCellValue(listEm.get(i).getCodeEm());
			       cell.setCellStyle(headerCellStyle);

			       }



			 
			int nLigne=1; 
			int k ;
			for(Categorie categ :axeEmScore.keySet()) {
			        if(categ.getId() != 7) {
			        k=categ.getId().intValue();
			    row = sheet.createRow(k);
			    //nLigne++;
			    cell = row.createCell(0);
			    cell.setCellValue(categ.getTitrecatg());
			     cell.setCellStyle(headerCellStyle);
			 
			   for(int i=0;i<listEm.size();i++) {
			    cell = row.createCell(i+1);
			    cell.setCellValue(axeEmScore.get(categ).get(listEm.get(i)));
			                        cell.setCellStyle(headerCellStyle);

			         }
			        }
			       
			       
			       }
			/*
			 row = sheet.createRow(nLigne);
			 cell = row.createCell(0);
			 cell.setCellValue("Score Total");
			 cell.setCellStyle(headerCellStyle);
			 for(int i=0;i<listEm.size();i++) {
				    cell = row.createCell(i+1);
				    cell.setCellValue(emScore.get(listEm.get(i)));
				    cell.setCellStyle(headerCellStyle);

				         }*/
	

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
	        