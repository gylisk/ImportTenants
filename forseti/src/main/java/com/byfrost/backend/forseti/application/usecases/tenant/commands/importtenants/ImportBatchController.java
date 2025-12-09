package com.byfrost.importmodule.infrastructure.web;

import com.byfrost.importmodule.application.commands.*;
import com.byfrost.importmodule.domain.models.BatchResult;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/import")
public class ImportBatchController {
    
    private final ImportTenantsHandler importTenantsHandler;
    
    public ImportBatchController(ImportTenantsHandler importTenantsHandler) {
        this.importTenantsHandler = importTenantsHandler;
    }
    
    @PostMapping(value = "/tenants", 
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BatchResult> importTenants(
            @RequestParam("file") MultipartFile file) {
        
        // Validación básica del archivo
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                new BatchResult(0, 0, 1, List.of(
                    new com.byfrost.importmodule.domain.models.ImportDetail(
                        "", "", false, null, "El archivo está vacío"
                    )
                ))
            );
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            return ResponseEntity.badRequest().body(
                new BatchResult(0, 0, 1, List.of(
                    new com.byfrost.importmodule.domain.models.ImportDetail(
                        "", "", false, null, "Solo se permiten archivos CSV"
                    )
                ))
            );
        }
        
        // Procesar
        ImportTenantsCommand command = new ImportTenantsCommand(file);
        BatchResult result = importTenantsHandler.handle(command);
        
        return ResponseEntity.ok(result);
    }
}