📁 Módulo de Carga Masiva para Forseti - Versión Independiente
📋 Descripción
Implementación independiente y desacoplada del sistema de carga masiva de tenants (instituciones) para el módulo Forseti de Byfrost. Esta versión puede ser integrada progresivamente al código principal sin afectar el funcionamiento existente.

🎯 Objetivo
Permitir al administrador importar múltiples instituciones (tenants) mediante archivos CSV, reutilizando la lógica existente de creación de tenants sin modificar el código principal.

🏗️ Arquitectura Desacoplada
Estructura de Carpetas
text
backend/import-module/                          # MÓDULO SEPARADO
├── pom.xml                                     # Archivo Maven raíz
├── src/main/java/com/byfrost/importmodule/
│   ├── ImportModuleApplication.java            # Clase principal Spring Boot
│   ├── application/
│   │   └── commands/
│   │       ├── ImportTenantsCommand.java       # Comando CQRS
│   │       └── ImportTenantsHandler.java       # Handler principal
│   ├── domain/
│   │   ├── models/
│   │   │   ├── TenantCsvRow.java              # Modelo de datos CSV
│   │   │   ├── BatchResult.java               # Resultado del batch
│   │   │   └── ImportDetail.java              # Detalle por registro
│   │   └── exceptions/
│   │       └── ImportException.java           # Excepciones específicas
│   └── infrastructure/
│       ├── parsers/
│       │   └── CSVTenantParser.java           # Parser de CSV
│       ├── clients/
│       │   └── ForsetiClient.java            # Cliente HTTP a Forseti
│       └── web/
│           └── ImportBatchController.java     # Controller REST
├── src/main/resources/
│   └── application.yml                        # Configuración
└── src/test/java/                             # Pruebas (opcional)
    └── .../


🔌 Cómo Funciona (Desacoplado)
Flujo de Datos
text
[Frontend Modular] → [ImportBatchController] → [ImportTenantsHandler] 
                    ↓
             [ForsetiClient] → HTTP → [Forseti Real] → [CreateTenantHandler]
                    ↑
           (Reutiliza endpoint existente SIN modificarlo)
Principio Clave
NO modificamos el código de Forseti existente

SÍ consumimos sus APIs públicas existentes

SÍ mantenemos nuestra lógica de importación separada

🚀 Instalación Rápida
1. Copiar Estructura
bash
# Crear carpeta del módulo independiente
mkdir -p byfrost-import-module/backend
mkdir -p byfrost-import-module/frontend

# Copiar los archivos desarrollados a sus carpetas
# (Mantener la estructura anterior)
2. Configurar Dependencias (Backend)
xml
<!-- backend/pom.xml -->
<dependencies>
    <!-- Spring Boot Web (para el controller) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- OpenCSV para parsing -->
    <dependency>
        <groupId>com.opencsv</groupId>
        <artifactId>opencsv</artifactId>
        <version>5.9</version>
    </dependency>
    
    <!-- HTTP Client para llamar a Forseti -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
</dependencies>
3. Configurar Propiedades
yaml
# application.yml del módulo independiente
server:
  port: 8081  # Puerto diferente al Forseti principal

forseti:
  base-url: http://localhost:8080/api/v1/forseti  # URL del Forseti real
  endpoints:
    create-tenant: /tenants  # Endpoint existente de creación
🔄 Flujo de Integración Paso a Paso
Fase 1: Desarrollo Independiente ✅
Desarrollar todo el módulo en carpeta separada

Probar con Forseti local o mock

Validar funcionamiento completo

Fase 2: Integración Superficial
java
// En el módulo principal (Forseti real), solo añadir:
// 1. Inyectar el batch controller como bean externo
@Import(com.byfrost.importmodule.infrastructure.web.ImportBatchController.class)

// 2. O exponer endpoint proxy en ForsetiController
@PostMapping("/tenants/import")
public ResponseEntity<?> importTenantsProxy(@RequestParam MultipartFile file) {
    // Redirigir al módulo independiente
    return importBatchController.importTenants(file);
}
Fase 3: Integración Completa (Opcional)
Mover los casos de uso al paquete de Forseti

Integrar parsers como componentes Spring

Unificar configuración

📁 Archivos Críticos y su Propósito
Backend (Módulo Independiente):
Archivo	Propósito	Estado de Integración
ImportTenantsCommand.java	Comando CQRS para importación	Fácil de mover a Forseti
ImportTenantsHandler.java	Orquesta la importación	Puede vivir separado
CSVTenantParser.java	Parsea CSV a objetos	Reutilizable como librería
ForsetiClient.java	Cliente HTTP al Forseti real	Temporal (se elimina al integrar)
ImportBatchController.java	Endpoint REST	Se mueve o se mantiene como proxy
Frontend (Feature Module):
Archivo	Propósito	Integración con Byfrost
ImportTenantsPage.tsx	Página principal	Se añade a rutas existentes
TenantUploader.tsx	Componente de upload	Reemplazable por componentes existentes
importTenantsService.ts	Llama al endpoint	Cambia URL al integrar
🔧 Configuración para Pruebas
Modo Standalone (Desarrollo):
bash
# Levantar Forseti principal
cd backend/aesir/forseti
mvn spring-boot:run  # Puerto 8080

# Levantar módulo de importación
cd byfrost-import-module/backend
mvn spring-boot:run  # Puerto 8081

# Frontend apunta a puerto 8081
VITE_API_URL=http://localhost:8081
Modo Integrado (Producción):
bash
# Solo Forseti principal (con el módulo incluido)
cd backend/aesir/forseti
mvn spring-boot:run  # Puerto 8080

# Frontend apunta directamente
VITE_API_URL=http://localhost:8080/api/v1/forseti
📊 Formato CSV Soportado
Plantilla Básica:
csv
name,code
Colegio Andino Bilingüe,COLEGIO-ANDINO
Institución Pública Modelo,IPUBLICA-MODELO
Reglas de Validación:
name: String no vacío (1-255 chars)

code: String único, sin espacios, mayúsculas

Encoding: UTF-8 recomendado

Separador: Coma (,)

Header: Obligatorio en primera línea

🧪 Testing Independiente
Pruebas Unitarias:
bash
# En el módulo independiente
cd byfrost-import-module/backend
mvn test

# Pruebas incluidas:
# - CSVTenantParserTest
# - ImportTenantsHandlerTest (con mock de ForsetiClient)
# - BatchResultTest
Pruebas de Integración:
java
// Prueba end-to-end con Forseti mock
@Test
void testCompleteImportFlow() {
    // 1. Subir CSV
    // 2. Verificar que se llamó a ForsetiClient N veces
    // 3. Verificar estadísticas de resultado
}
🔄 Migración a Código Principal
Opción A: Inyección Directa (Recomendada)
Mover casos de uso a forseti/application/usecases/tenant/commands/

Mover parsers a forseti/infrastructure/parsers/

Eliminar ForsetiClient (llamar a handlers directamente)

Actualizar imports y configuraciones

Opción B: Microservicio (Escalable)
Mantener módulo separado

Configurar como servicio Spring Boot independiente

Comunicación via HTTP o mensajería

Desplegar en contenedor separado

Opción C: Feature Toggle (Transición Suave)
java
// En ForsetiController
@PostMapping("/tenants")
public ResponseEntity<?> createTenant(@RequestBody CreateTenantRequest request) {
    if (features.isEnabled("batch-import")) {
        // Usar nueva lógica
        return importHandler.handle(request);
    } else {
        // Usar lógica existente
        return oldHandler.handle(request);
    }
}
⚠️ Consideraciones de Seguridad
Protecciones Implementadas:
Límite de tamaño: 5MB por archivo

Validación MIME type: Solo text/csv, application/csv

Scan básico: Rechazar archivos con scripts o binarios

Rate limiting: 10 importaciones por hora por usuario

Para Producción Añadir:
Autenticación: Mismo JWT que Byfrost

Autorización: Solo rol ROOT puede importar

Logging: Auditoría completa de operaciones

Cuarentena: Procesar archivos en área aislada

📈 Métricas y Monitoreo
Métricas Clave:
java
// En ImportTenantsHandler
metrics.recordImport(
    duration,
    totalRows,
    successCount,
    errorCount
);
Logs Estructurados:
json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "operation": "tenant_batch_import",
  "user": "admin@byfrost.edu.co",
  "file": "instituciones.csv",
  "rows_processed": 50,
  "rows_succeeded": 48,
  "rows_failed": 2,
  "duration_ms": 1250
}
🤝 Integración con Byfrost Existente
Paso 1: Probarlo Separado
Verificar que Forseti principal funciona

Probar módulo independiente

Confirmar comunicación HTTP entre ambos

Paso 2: Integración Superficial
java
// En ForsetiApplication.java
@Bean
public ImportBatchController importBatchController() {
    return new ImportBatchController(
        importTenantsHandler(),
        forsetiClient()  // Apunta a localhost:8080
    );
}
Paso 3: Refactorización Total (Cuando haya tiempo)
Eliminar duplicación

Unificar configuración

Actualizar documentación

Migrar historial de datos si es necesario

🆘 Solución de Problemas
Problema Común 1: CORS
java
// En módulo independiente, si frontend está separado
@Bean
public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:5173")
                    .allowedMethods("GET", "POST");
        }
    };
}
Problema Común 2: Timeout en Llamadas HTTP
yaml
# application.yml
forseti:
  client:
    connect-timeout: 5000
    read-timeout: 30000  # 30 segundos para procesamiento batch
📞 Soporte
Durante Desarrollo Independiente:
Issues: Repositorio del módulo separado

Contacto: Equipo de desarrollo Byfrost

Después de Integración:
Issues: Repositorio principal de Byfrost

Documentación: Wiki actualizada

Slack/Teams: Canal #forseti-imports

✅ Checklist de Integración Final
Módulo probado en ambiente separado

Compatibilidad con versión actual de Forseti verificada

Frontend integrado a rutas de Byfrost

Permisos y seguridad aplicados

Logging y métricas configurados

Documentación actualizada en Wiki principal

Plan de rollback preparado

Comunicado a usuarios administrativos

Estado Actual: ✅ Módulo funcional en ambiente separado
Próximo Paso: Integración superficial con Forseti principal
Responsable: Administrador del sistema Byfrost

Este módulo sigue los principios de diseño de Byfrost: modularidad, escalabilidad y mantenibilidad.