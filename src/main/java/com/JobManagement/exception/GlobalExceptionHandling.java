package com.JobManagement.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandling extends ResponseEntityExceptionHandler {
	
	@ExceptionHandler(JobIdAlreadyExistException.class)
    public ResponseEntity<Map<String, Object>> handleJobAlreadyExistException(JobIdAlreadyExistException ex, WebRequest request){
    	 Map<String, Object> errors = new HashMap<>();
    	 errors.put("error", "JobId Already Exist");
    	 errors.put("message", ex.getMessage());
    	 errors.put("timestamp", System.currentTimeMillis());
    	 errors.put("path", request.getDescription(false));
		 return new ResponseEntity<>(errors, HttpStatus.CONFLICT);
    }

	@ExceptionHandler(JobNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleJobNotFoundException(JobNotFoundException ex, WebRequest request){
    	 Map<String, Object> errors = new HashMap<>();
    	 errors.put("error", "JobId Not Found");
    	 errors.put("message", ex.getMessage());
    	 errors.put("timestamp", System.currentTimeMillis());
    	 errors.put("path", request.getDescription(false));
		 return new ResponseEntity<>(errors, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex, WebRequest request) {
        Map<String, Object> errors = new HashMap<>();
        errors.put("error", "Internal Server Error");
        errors.put("message", "An unexpected error occurred");
        errors.put("timestamp", System.currentTimeMillis());
        errors.put("path", request.getDescription(false));
        return new ResponseEntity<>(errors, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
