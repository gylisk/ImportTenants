package com.byfrost.importmodule.infrastructure.parsers;

import com.byfrost.importmodule.domain.models.TenantCsvRow;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class CSVTenantParser {
    
    public List<TenantCsvRow> parse(MultipartFile file) throws Exception {
        List<TenantCsvRow> rows = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream()))) {
            
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Saltar header
                }
                
                String[] columns = line.split(",", -1); // -1 para mantener vacíos
                
                if (columns.length >= 2) {
                    String name = columns[0].trim();
                    String code = columns[1].trim();
                    rows.add(new TenantCsvRow(name, code));
                }
                // Si hay menos de 2 columnas, ignoramos la fila
            }
        }
        
        return rows;
    }
}