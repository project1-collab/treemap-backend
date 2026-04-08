package com.terralogic.llm.backend.api.exception;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.FileNotFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 1. Handle File Upload Limits
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxSizeException(MaxUploadSizeExceededException exc, WebRequest request) {
        log.warn("Payload too large: {} | URL: {}", exc.getMessage(), request.getDescription(false));
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body("Error: The file you uploaded is too large. Max limit is usually 10MB.");
    }

    /**
     * 2. Handle Resource Not Found (GridFS or Database)
     */
    @ExceptionHandler({FileNotFoundException.class, NullPointerException.class})
    public ResponseEntity<String> handleNotFound(Exception ex, WebRequest request) {
        log.error("Resource not found: {} | URL: {}", ex.getMessage(), request.getDescription(false));
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error: The requested file or data point could not be found.");
    }

    /**
     * 3. Handle Excel Parsing Failures (Apache POI)
     */
    @ExceptionHandler({InvalidFormatException.class, IllegalStateException.class})
    public ResponseEntity<String> handleExcelProcessing(Exception ex, WebRequest request) {
        log.error("Excel processing failed: {} | URL: {}", ex.getMessage(), request.getDescription(false));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: Failed to parse Excel file. Please check column types and formatting.");
    }

    /**
     * 4. Catch-All for Unhandled Exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllExceptions(Exception ex, WebRequest request) {
        // We log the full stack trace 'ex' here because this is an unknown error
        log.error("CRITICAL ERROR: URL={}, Message={}", 
                  request.getDescription(false), ex.getMessage(), ex);

        return new ResponseEntity<>("An unexpected internal error occurred. Please contact support.", 
                                    HttpStatus.INTERNAL_SERVER_ERROR);
    }
}