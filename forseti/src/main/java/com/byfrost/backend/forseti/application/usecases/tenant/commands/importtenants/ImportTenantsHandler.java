package com.byfrost.importmodule.application.commands;

import com.byfrost.importmodule.domain.models.*;
import com.byfrost.importmodule.infrastructure.clients.ForsetiClient;
import com.byfrost.importmodule.infrastructure.parsers.CSVTenantParser;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImportTenantsHandler {
    
    private final CSVTenantParser csvParser;
    private final ForsetiClient forsetiClient;
    
    public ImportTenantsHandler(CSVTenantParser csvParser, ForsetiClient forsetiClient) {
        this.csvParser = csvParser;
        this.forsetiClient = forsetiClient;
    }
    
    public BatchResult handle(ImportTenantsCommand command) {
        try {
            // 1. Parsear CSV
            List<TenantCsvRow> rows = csvParser.parse(command.file());
            
            if (rows.isEmpty()) {
                throw new IllegalArgumentException("El archivo CSV está vacío o no tiene datos válidos");
            }
            
            // 2. Procesar cada fila
            List<ImportDetail> details = new ArrayList<>();
            
            for (TenantCsvRow row : rows) {
                ImportDetail detail = processRow(row);
                details.add(detail);
            }
            
            // 3. Retornar resultado
            return BatchResult.fromDetails(details);
            
        } catch (Exception e) {
            // Error general del archivo
            return new BatchResult(0, 0, 1, List.of(
                new ImportDetail("", "", false, null, 
                    "Error procesando archivo: " + e.getMessage())
            ));
        }
    }
    
    private ImportDetail processRow(TenantCsvRow row) {
        // Validación básica
        String validationError = row.getValidationError();
        if (validationError != null) {
            return new ImportDetail(
                row.name(), row.code(), false, null, validationError
            );
        }
        
        try {
            // Llamar al Forseti real
            String tenantId = forsetiClient.createTenant(row.name(), row.code());
            
            return new ImportDetail(
                row.name(), row.code(), true, tenantId, null
            );
            
        } catch (Exception e) {
            return new ImportDetail(
                row.name(), row.code(), false, null, 
                "Error creando tenant: " + e.getMessage()
            );
        }
    }
}