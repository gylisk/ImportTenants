package com.byfrost.importmodule.application.commands;

import org.springframework.web.multipart.MultipartFile;

public record ImportTenantsCommand(MultipartFile file) {}