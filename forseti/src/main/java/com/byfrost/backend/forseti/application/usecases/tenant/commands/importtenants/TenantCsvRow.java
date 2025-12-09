package com.byfrost.importmodule.domain.models;

public record TenantCsvRow(String name, String code) {
    // Validación básica
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               code != null && !code.trim().isEmpty();
    }
    
    public String getValidationError() {
        if (name == null || name.trim().isEmpty()) {
            return "El nombre no puede estar vacío";
        }
        if (code == null || code.trim().isEmpty()) {
            return "El código no puede estar vacío";
        }
        return null;
    }
}