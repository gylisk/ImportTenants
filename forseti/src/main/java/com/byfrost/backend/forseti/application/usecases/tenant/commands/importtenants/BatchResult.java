package com.byfrost.importmodule.domain.models;

import java.util.List;

public record BatchResult(
    int total,
    int success,
    int errors,
    List<ImportDetail> details
) {
    
    public static BatchResult fromDetails(List<ImportDetail> details) {
        int total = details.size();
        long success = details.stream().filter(ImportDetail::success).count();
        return new BatchResult(total, (int) success, total - (int) success, details);
    }
}

record ImportDetail(
    String name,
    String code,
    boolean success,
    String tenantId,  // Si success
    String error      // Si !success
) {}