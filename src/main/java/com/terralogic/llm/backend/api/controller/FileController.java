package com.terralogic.llm.backend.api.controller;

import com.mongodb.client.gridfs.model.GridFSFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@RestController
@RequestMapping("/api/files")
public class FileController {

    // Initialize the logger
    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Operation(summary = "Download a file from GridFS by its fileId",
               description = "Provide the fileId to download the stored Excel or any file from MongoDB GridFS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "File successfully retrieved"),
        @ApiResponse(responseCode = "404", description = "File not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error during file streaming")
    })
    @GetMapping("/{fileId}")
    public ResponseEntity<byte[]> getFile(
            @Parameter(description = "ID of the file in GridFS", required = true)
            @PathVariable String fileId) {

        log.info("Received request to download file with ID: {}", fileId);

        try {
            GridFSFile gridFSFile = gridFsTemplate.findOne(new Query(where("_id").is(fileId)));

            if (gridFSFile == null) {
                log.warn("File download failed: No file found with ID: {}", fileId);
                return ResponseEntity.notFound().build();
            }

            log.debug("File found: {}. Preparing to stream bytes.", gridFSFile.getFilename());

            GridFsResource resource = gridFsTemplate.getResource(gridFSFile);
            
            byte[] fileBytes;
            try (InputStream inputStream = resource.getInputStream()) {
                fileBytes = inputStream.readAllBytes();
            }

            String filename = gridFSFile.getFilename();
            String contentType = (gridFSFile.getMetadata() != null &&
                                 gridFSFile.getMetadata().getString("_contentType") != null)
                                 ? gridFSFile.getMetadata().getString("_contentType")
                                 : MediaType.APPLICATION_OCTET_STREAM_VALUE;

            log.info("Successfully retrieved file: {} (Size: {} bytes)", filename, fileBytes.length);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(fileBytes);

        } catch (Exception e) {
            log.error("An error occurred while processing download for fileId {}: {}", fileId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}