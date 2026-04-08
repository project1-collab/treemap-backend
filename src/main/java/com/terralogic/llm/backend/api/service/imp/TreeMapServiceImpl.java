package com.terralogic.llm.backend.api.service.imp;

import com.terralogic.llm.backend.api.dto.TreeMapDTO;
import com.terralogic.llm.backend.api.dto.TreeMapResponse; 
import com.terralogic.llm.backend.api.model.TreeMap;
import com.terralogic.llm.backend.api.repository.TreeMapRepository;
import com.terralogic.llm.backend.api.service.TreeMapService;
import com.terralogic.llm.backend.api.util.ExcelParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TreeMapServiceImpl implements TreeMapService {

    private static final Logger log = LoggerFactory.getLogger(TreeMapServiceImpl.class);

    @Autowired
    private TreeMapRepository treeMapRepository;

    @Autowired
    private ExcelParser excelParser;

    @Override
    public TreeMapResponse generateTreeMapData(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();
        log.info("Starting TreeMap generation process for file: {}", fileName);

        // 1️⃣ Store file in GridFS
        String fileId = excelParser.storeFile(file);
        log.debug("File stored in GridFS with ID: {}", fileId);

        // 2️⃣ Parse Excel file
        List<TreeMapDTO> treeMapList = excelParser.readAndParseFile(fileId);
        log.info("Parsed {} records from file: {}", treeMapList.size(), fileName);

        // 3️⃣ Convert DTO → Entity and store in MongoDB
        List<TreeMap> entityList = treeMapList.stream()
                .map(dto -> new TreeMap( // Fixed class name from HeatMap
                        fileId,
                        dto.getName(),
                        dto.getValue(),
                        dto.getColorRGB()))
                .collect(Collectors.toList());

        treeMapRepository.saveAll(entityList);
        log.debug("Successfully saved {} TreeMap entities to MongoDB for fileId: {}", entityList.size(), fileId);

        // 4️⃣ Sort by value descending
        treeMapList.sort(Comparator.comparingDouble(TreeMapDTO::getValue).reversed());

        log.info("TreeMap generation completed for fileId: {}", fileId);
        return new TreeMapResponse(fileId, treeMapList);
    }

    @Override
    public List<TreeMapDTO> getTreeMapByFileId(String fileId) {
        log.info("Retrieving TreeMap data from repository for fileId: {}", fileId);

        // Fixed variable names and method call
        List<TreeMap> treeMaps = treeMapRepository.findByFileId(fileId);
        
        if (treeMaps.isEmpty()) {
            log.warn("No records found in MongoDB for fileId: {}", fileId);
        }

        List<TreeMapDTO> result = treeMaps.stream()
                .map(t -> new TreeMapDTO(
                        t.getName(),
                        t.getValue(),
                        t.getColorRGB()))
                .sorted(Comparator.comparingDouble(TreeMapDTO::getValue).reversed())
                .collect(Collectors.toList());

        log.debug("Returning {} sorted DTOs for fileId: {}", result.size(), fileId);
        return result;
    }
}