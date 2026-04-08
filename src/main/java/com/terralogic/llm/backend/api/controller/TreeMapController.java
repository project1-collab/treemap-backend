package com.terralogic.llm.backend.api.controller;

import com.terralogic.llm.backend.api.dto.TreeMapDTO;
import com.terralogic.llm.backend.api.dto.TreeMapResponse;
import com.terralogic.llm.backend.api.service.TreeMapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/treemaps") 
@Tag(name = "TreeMap Resources", description = "Endpoints for managing and generating TreeMap data")
@CrossOrigin(origins = "http://localhost:4200")
public class TreeMapController {

    private static final Logger log = LoggerFactory.getLogger(TreeMapController.class);
    private final TreeMapService treeMapService;

    public TreeMapController(TreeMapService treeMapService) {
        this.treeMapService = treeMapService;
    }

    /**
     * POST /api/v1/treemaps
     * Resource creation should return 201 Created.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create TreeMap from Excel", description = "Uploads an Excel file and returns the processed TreeMap structure.")
    public ResponseEntity<TreeMapResponse> createTreeMap(
            @RequestParam("file") MultipartFile file) throws Exception {
        
        log.info("Processing TreeMap creation for file: {}", file.getOriginalFilename());
        
        TreeMapResponse response = treeMapService.generateTreeMapData(file);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/treemaps/{fileId}
     * Retrieves the resource by its unique identifier.
     */
    @GetMapping("/{fileId}")
    @Operation(summary = "Get TreeMap data", description = "Retrieves the processed JSON data for a specific fileId.")
    public ResponseEntity<List<TreeMapDTO>> getTreeMap(@PathVariable String fileId) {
        log.info("Retrieving TreeMap data for ID: {}", fileId);
        
        List<TreeMapDTO> data = treeMapService.getTreeMapByFileId(fileId);
        
        if (data.isEmpty()) {
            return ResponseEntity.noContent().build(); 
        }
        
        return ResponseEntity.ok(data);
    }
}