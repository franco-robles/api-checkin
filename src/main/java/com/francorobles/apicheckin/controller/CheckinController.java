package com.francorobles.apicheckin.controller;

import com.francorobles.apicheckin.dto.CheckInResponseDTO;
import com.francorobles.apicheckin.dto.CheckinEntityDTO;
import com.francorobles.apicheckin.service.ICheckinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/checkin")
@Tag(name = "Check-in", description = "Operaciones de registro y administración de check-ins de huéspedes")
public class CheckinController {

    private final ICheckinService checkinService;

    public CheckinController(ICheckinService checkinService) {
        this.checkinService = checkinService;
    }

    @Operation(summary = "Listar todos los check-ins", description = "Devuelve el historial completo ordenado por fecha de creación descendente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de check-ins obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public List<CheckInResponseDTO> getDatos() {
        return checkinService.getAllCheckinOrderByDate();
    }

    @Operation(summary = "Registrar un nuevo check-in (público)", description = "Endpoint utilizado por el formulario de huéspedes. No requiere autenticación.")
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Check-in registrado correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en los datos enviados",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "El nombre es obligatorio",
                                      "email": "El formato del correo no es válido"
                                    }
                                    """)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<CheckInResponseDTO> saveDatos(@Valid @RequestBody CheckinEntityDTO dataCheckin) {
        CheckInResponseDTO creado = checkinService.save(dataCheckin);
        log.info("Nuevo check-in registrado con ID: {}", creado.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Listar check-ins pendientes", description = "Devuelve solo los registros que aún no fueron marcados como cargados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pendientes obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/pendientes")
    public ResponseEntity<List<CheckInResponseDTO>> getPendientes() {
        return ResponseEntity.ok(checkinService.getCheckinsByEstado(false));
    }

    @Operation(summary = "Listar check-ins cargados", description = "Devuelve solo los registros que ya fueron procesados por recepción.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de cargados obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/cargados")
    public ResponseEntity<List<CheckInResponseDTO>> getCargados() {
        return ResponseEntity.ok(checkinService.getCheckinsByEstado(true));
    }

    @Operation(summary = "Alternar estado cargado/pendiente", description = "Invierte el estado booleano 'cargado' del check-in indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe un check-in con ese ID",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-04T11:15:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "mensaje": "No se encontró el check-in con ID: 9999"
                                    }
                                    """)
                    )
            )
    })
    @PatchMapping("/{id}/cargado")
    public ResponseEntity<CheckInResponseDTO> updateStatus(
            @Parameter(description = "ID numérico del check-in", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(checkinService.updateStatus(id));
    }

    @Operation(summary = "Actualizar un check-in", description = "Modifica los datos de un check-in existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Check-in actualizado"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en los datos",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "El nombre es obligatorio",
                                      "dni": "El DNI es obligatorio"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe un check-in con ese ID",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-04T11:15:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "mensaje": "No se encontró el check-in con ID: 9999"
                                    }
                                    """)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<CheckInResponseDTO> actualizarCheckIn(
            @Parameter(description = "ID numérico del check-in", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CheckinEntityDTO dto) {
        return ResponseEntity.ok(checkinService.actualizar(id, dto));
    }

    @Operation(summary = "Eliminar un check-in", description = "Elimina permanentemente el registro indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Check-in eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe un check-in con ese ID",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-04T11:15:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "mensaje": "No se encontró el check-in con ID: 9999"
                                    }
                                    """)
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCheckIn(
            @Parameter(description = "ID numérico del check-in", example = "1")
            @PathVariable Long id) {
        checkinService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}