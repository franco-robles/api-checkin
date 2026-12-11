package com.francorobles.apicheckin.controller;

import com.francorobles.apicheckin.entity.CheckInEntity;
import com.francorobles.apicheckin.repository.ICheckinRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckinControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICheckinRepository checkinRepository;

    private static final String CHECKIN_VALIDO_JSON = """
            {
                "reserva": "RES-1001",
                "nombre": "Valentina",
                "apellido": "Sosa",
                "dni": "40112233",
                "fechaDeNacimiento": "1995-08-20",
                "telefono": "1144559988",
                "nacionalidad": "Argentina",
                "provincia": "Buenos Aires",
                "email": "valen.sosa@gmail.com",
                "direccion": "Calle 12 N 845",
                "codigo_postal": "1900",
                "patente": "AD 774 LP"
            }
            """;

    @BeforeEach
    void limpiarBase() {
        checkinRepository.deleteAll();
    }

    @Test
    void postCheckin_publicoConDatosValidos_devuelve201YGuarda() throws Exception {
        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CHECKIN_VALIDO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Valentina"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1995-08-20"))
                .andExpect(jsonPath("$.cargado").value(false));
    }

    @Test
    void postCheckin_conDatosInvalidos_devuelve400ConErroresDeValidacion() throws Exception {
        String jsonInvalido = """
                {
                    "nombre": "",
                    "apellido": "",
                    "dni": "",
                    "telefono": "",
                    "email": "no-es-un-email",
                    "direccion": ""
                }
                """;

        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nombre").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.fechaDeNacimiento").exists());
    }

    @Test
    void postCheckin_conFechaNacimientoFutura_devuelve400() throws Exception {
        String fechaFutura = LocalDate.now().plusDays(1).toString();
        String jsonFechaFutura = """
                {
                    "reserva": "RES-1002",
                    "nombre": "Valentina",
                    "apellido": "Sosa",
                    "dni": "40112233",
                    "fechaDeNacimiento": "%s",
                    "telefono": "1144559988",
                    "nacionalidad": "Argentina",
                    "provincia": "Buenos Aires",
                    "email": "valen.sosa@gmail.com",
                    "direccion": "Calle 12 N 845",
                    "codigo_postal": "1900",
                    "patente": "AD 774 LP"
                }
                """.formatted(fechaFutura);

        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonFechaFutura))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fechaDeNacimiento").exists());
    }

    @Test
    void getCheckins_sinAutenticacion_esBloqueado() throws Exception {
        mockMvc.perform(get("/api/checkin")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "recepcion")
    void getCheckins_conUsuarioLogueado_devuelveLista200() throws Exception {
        // Primero creamos un registro vía POST
        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CHECKIN_VALIDO_JSON))
                .andExpect(status().isCreated());

        // Luego consultamos el GET protegido
        mockMvc.perform(get("/api/checkin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dni").value("40112233"));
    }

    @Test
    @WithMockUser(username = "recepcion")
    void patchCargado_conIdInexistente_devuelve404ConJsonLimpio() throws Exception {
        mockMvc.perform(patch("/api/checkin/9999/cargado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje", containsString("9999")));
    }

    @Test
    @WithMockUser(username = "recepcion")
    void patchYDelete_sobreRegistroExistente_funcionanCorrectamente() throws Exception {
        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CHECKIN_VALIDO_JSON))
                .andExpect(status().isCreated());

        Long idCreado = checkinRepository.findAll().get(0).getId();

        // 1. Marcar como cargado (PATCH)
        mockMvc.perform(patch("/api/checkin/{id}/cargado", idCreado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargado").value(true));

        // 2. Eliminar registro (DELETE)
        mockMvc.perform(delete("/api/checkin/{id}", idCreado))
                .andExpect(status().isNoContent());

        // 3. Confirmar que ya no existe (404)
        mockMvc.perform(delete("/api/checkin/{id}", idCreado))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "recepcion")
    void actualizarCheckIn_datosValidos_devuelve200YActualizaEnDB() throws Exception {
        CheckInEntity guardado = checkinRepository.save(crearEntidadDePrueba("RES-100", "Juan", false));

        String jsonActualizado = """
                {
                  "reserva": "RES-200",
                  "nombre": "Valentina",
                  "apellido": "Sosa",
                  "dni": "40112233",
                  "fechaDeNacimiento": "1998-05-14",
                  "email": "valen.sosa@gmail.com",
                  "telefono": "1144559988",
                  "direccion": "Av. Corrientes 1234",
                  "nacionalidad": "Argentina",
                  "provincia": "Buenos Aires",
                  "codigo_postal": "1043",
                  "patente": "AD 774 LP"
                }
                """;

        mockMvc.perform(put("/api/checkin/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonActualizado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.reserva").value("RES-200"))
                .andExpect(jsonPath("$.nombre").value("Valentina"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1998-05-14"))
                .andExpect(jsonPath("$.patente").value("AD 774 LP"));
    }

    @Test
    @WithMockUser(username = "recepcion")
    void actualizarCheckIn_datosInvalidos_devuelve400() throws Exception {
        CheckInEntity guardado = checkinRepository.save(crearEntidadDePrueba("RES-100", "Juan", false));

        String jsonInvalido = """
                {
                  "nombre": "",
                  "apellido": "Sosa",
                  "dni": "",
                  "email": "correo-invalido",
                  "telefono": "1144559988",
                  "direccion": "Av. Corrientes 1234",
                  "nacionalidad": "Argentina"
                }
                """;

        mockMvc.perform(put("/api/checkin/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nombre").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.dni").value("El DNI es obligatorio"))
                .andExpect(jsonPath("$.email").value("El formato del correo no es válido"))
                .andExpect(jsonPath("$.fechaDeNacimiento").exists());
    }

    @Test
    @WithMockUser(username = "recepcion")
    void actualizarCheckIn_idInexistente_devuelve404() throws Exception {
        String jsonValido = """
                {
                  "nombre": "Valentina",
                  "apellido": "Sosa",
                  "dni": "40112233",
                  "fechaDeNacimiento": "1995-08-20",
                  "email": "valen.sosa@gmail.com",
                  "telefono": "1144559988",
                  "direccion": "Av. Corrientes 1234",
                  "nacionalidad": "Argentina"
                }
                """;

        mockMvc.perform(put("/api/checkin/{id}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @WithMockUser(username = "recepcion")
    void getPendientes_devuelveSoloNoCargados() throws Exception {
        checkinRepository.save(crearEntidadDePrueba("RES-1", "Pendiente", false));
        checkinRepository.save(crearEntidadDePrueba("RES-2", "Cargado", true));

        mockMvc.perform(get("/api/checkin/pendientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Pendiente"))
                .andExpect(jsonPath("$[0].cargado").value(false));
    }

    @Test
    @WithMockUser(username = "recepcion")
    void getCargados_devuelveSoloCargados() throws Exception {
        checkinRepository.save(crearEntidadDePrueba("RES-1", "Pendiente", false));
        checkinRepository.save(crearEntidadDePrueba("RES-2", "Cargado", true));

        mockMvc.perform(get("/api/checkin/cargados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Cargado"))
                .andExpect(jsonPath("$[0].cargado").value(true));
    }

    private CheckInEntity crearEntidadDePrueba(String reserva, String nombre, boolean cargado) {
        CheckInEntity entity = new CheckInEntity();
        entity.setReserva(reserva);
        entity.setNombre(nombre);
        entity.setApellido("Pérez");
        entity.setDni("30111222");
        entity.setTelefono("1122334455");
        entity.setFechaDeNacimiento(LocalDate.of(1995, 8, 20));
        entity.setEmail("juan.perez@gmail.com");
        entity.setDireccion("Av. Siempre Viva 742");
        entity.setNacionalidad("Argentina");
        entity.setProvincia("Buenos Aires");
        entity.setCodigo_postal("1000");
        entity.setPatente("AA 123 BB");
        entity.setCargado(cargado);
        return entity;
    }
}