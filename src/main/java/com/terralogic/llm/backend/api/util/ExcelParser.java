package com.terralogic.llm.backend.api.util;

import com.terralogic.llm.backend.api.dto.TreeMapDTO; 
import com.mongodb.client.gridfs.model.GridFSFile;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
public class ExcelParser {

    private static final Logger log = LoggerFactory.getLogger(ExcelParser.class);

    @Autowired
    private GridFsTemplate gridFsTemplate;

    public String storeFile(MultipartFile file) throws Exception {
        log.info("Storing file '{}' in GridFS", file.getOriginalFilename());
        try {
            return gridFsTemplate.store(file.getInputStream(), 
                                      file.getOriginalFilename(), 
                                      file.getContentType()).toString();
        } catch (Exception e) {
            log.error("Failed to store file: {}", e.getMessage());
            throw e;
        }
    }

    // Changed return type to List<TreeMapDTO>
    public List<TreeMapDTO> readAndParseFile(String fileId) throws Exception {
        log.info("Parsing Excel file for TreeMap data. ID: {}", fileId);
        
        GridFSFile gridFSFile = gridFsTemplate.findOne(new Query(where("_id").is(fileId)));
        if (gridFSFile == null) {
            throw new Exception("File not found in GridFS: " + fileId);
        }

        List<TreeMapDTO> result = new ArrayList<>();
        
        try (InputStream is = gridFsTemplate.getResource(gridFSFile).getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (Row row : sheet) {
                if (row.getRowNum() < 2) continue; // Skip headers
                
                if (row.getCell(0) == null || row.getCell(1) == null || row.getCell(2) == null) {
                    continue;
                }

                try {
                    String name = row.getCell(0).getStringCellValue();
                    double value = row.getCell(1).getNumericCellValue();
                    String colorName = row.getCell(2).getStringCellValue();

                    String rgbColor = mapColor(colorName);
                    
                    // Corrected constructor call to TreeMapDTO
                    result.add(new TreeMapDTO(name, value, rgbColor));
                } catch (Exception rowEx) {
                    log.warn("Error at row {}: {}", row.getRowNum(), rowEx.getMessage());
                }
            }

            log.info("TreeMap parsing complete. Found {} points.", result.size());
            return result;
        } catch (Exception e) {
            log.error("Critical error parsing file {}: {}", fileId, e.getMessage());
            throw e;
        }
    }

    private String mapColor(String colorName) {
        return switch (colorName) {
            case "Dark Green" -> "rgb(112,173,71)";
            case "One level below dark green" -> "rgb(169,208,142)";
            case "Above Light Green" -> "rgb(198,224,180)";
            case "Light green" -> "rgb(226,239,218)";
            default -> "rgb(200,200,200)";
        };
    }
}