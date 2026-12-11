import { inicializarAutocompleteNacionalidad } from "../shared/nacionalidad.js";
import {
    ValidationError,
    obtenerPendientes,
    obtenerCargados,
    alternarEstadoCargado,
    actualizarCheckIn,
    eliminarCheckIn
} from "./api.js";

import {
    mostrarToast,
    mostrarFilaMensaje,
    renderizarTabla,
    abrirModalEditar,
    leerDatosFormularioEdicion,
    mostrarErrorEdicion,
    ocultarErrorEdicion,
    abrirModalEliminar,
    copiarCelda,
    construirUrlCheckIn,
    abrirModalLink,
    copiarTextoAlPortapapeles
} from "./ui.js";

// =========================================================================
// 1. REFERENCIAS AL DOM Y ESTADO
// =========================================================================
const inputBuscador = document.getElementById("buscador");
const tabPendientes = document.getElementById("tab-pendientes");
const tabCargados = document.getElementById("tab-cargados");
const tableCheckins = document.getElementById("tabla-checkins");
const buttonRefresh = document.getElementById("btn-actualizar");
const inputNacionalidadEditar = document.getElementById("editar-nacionalidad");
const listaNacionalidadesEditar = document.getElementById("lista-nacionalidades-editar");

const modalEditar = document.getElementById("modal-editar");
const formEditar = document.getElementById("form-editar");
const errorEdicion = document.getElementById("error-edicion");
const btnCancelarEditar = document.getElementById("btn-cancelar-editar");
const btnGuardarEditar = document.getElementById("btn-guardar-editar");

const modalEliminar = document.getElementById("modal-eliminar");
const textoConfirmarEliminar = document.getElementById("texto-confirmar-eliminar");
const btnCancelarEliminar = document.getElementById("btn-cancelar-eliminar");
const btnConfirmarEliminar = document.getElementById("btn-confirmar-eliminar");

const btnCompartirLink = document.getElementById("btn-compartir-link");
const modalLink = document.getElementById("modal-link");
const inputLinkReserva = document.getElementById("link-reserva");
const inputUrlCheckin = document.getElementById("url-checkin");
const btnCopiarLink = document.getElementById("btn-copiar-link");
const btnCerrarLink = document.getElementById("btn-cerrar-link");

let checkinsCargados = [];
let idEnEdicion = null;
let idAEliminar = null;
let solapaActiva = "pendientes"; // "pendientes" | "cargados"

// =========================================================================
// 2. FILTRADO Y ACTUALIZACIÓN DE VISTA
// =========================================================================
const obtenerCheckinsFiltrados = (termino) => {
    if (!termino) return checkinsCargados;

    return checkinsCargados.filter((checkin) => {
        const nombreCompleto = `${checkin.nombre || ""} ${checkin.apellido || ""}`.toLowerCase();
        const dni = (checkin.dni || "").toString().toLowerCase();
        const reserva = (checkin.reserva || "").toString().toLowerCase();
        const patente = (checkin.patente || "").toString().toLowerCase();

        return (
            nombreCompleto.includes(termino) ||
            dni.includes(termino) ||
            reserva.includes(termino) ||
            patente.includes(termino)
        );
    });
};

const actualizarVista = () => {
    const textoBusqueda = inputBuscador.value.trim();
    const listaAMostrar = obtenerCheckinsFiltrados(textoBusqueda.toLowerCase());

    renderizarTabla(
        tableCheckins,
        listaAMostrar,
        { textoBusqueda, solapaActiva },
        {
            onToggleCargado: manejarCambioEstado,
            onEditar: (checkin) => {
                idEnEdicion = checkin.id;
                abrirModalEditar(modalEditar, formEditar, errorEdicion, checkin);
            },
            onEliminar: (checkin) => {
                idAEliminar = checkin.id;
                abrirModalEliminar(modalEliminar, textoConfirmarEliminar, checkin);
            }
        }
    );
};

// =========================================================================
// 3. ACCIONES (CONEXIÓN ENTRE API Y UI)
// =========================================================================
const cargarCheckIns = async () => {
    try {
        checkinsCargados = solapaActiva === "pendientes"
            ? await obtenerPendientes()
            : await obtenerCargados();
        actualizarVista();
    } catch (error) {
        console.error("Error de conexión:", error);
        mostrarFilaMensaje(
            tableCheckins,
            "No se pudo conectar con el servidor. Verificá que Spring Boot esté encendido y tocá Actualizar.",
            "estado-error"
        );
    }
};
const cambiarSolapa = (nuevaSolapa) => {
    if (solapaActiva === nuevaSolapa) return;

    solapaActiva = nuevaSolapa;
    const esPendientes = nuevaSolapa === "pendientes";

    tabPendientes.classList.toggle("activa", esPendientes);
    tabPendientes.setAttribute("aria-selected", String(esPendientes));
    tabCargados.classList.toggle("activa", !esPendientes);
    tabCargados.setAttribute("aria-selected", String(!esPendientes));

    cargarCheckIns();
};

const manejarCambioEstado = async (id, btnEstado) => {
    try {
        btnEstado.disabled = true;
        await alternarEstadoCargado(id);
        mostrarToast(
            solapaActiva === "pendientes"
                ? "Check-in movido a Cargados"
                : "Check-in movido a Pendientes"
        );
        await cargarCheckIns();
    } catch (error) {
        console.error("No se pudo cambiar el estado:", error);
        mostrarToast("No se pudo actualizar el estado. Reintentá.", true);
        btnEstado.disabled = false;
    }
};

const manejarGuardarEdicion = async (evento) => {
    evento.preventDefault();
    if (!idEnEdicion) return;

    ocultarErrorEdicion(errorEdicion);
    btnGuardarEditar.disabled = true;

    try {
        const datosActualizados = leerDatosFormularioEdicion(formEditar);
        await actualizarCheckIn(idEnEdicion, datosActualizados);
        modalEditar.close();
        mostrarToast("Check-in actualizado");
        await cargarCheckIns();
    } catch (error) {
        if (error instanceof ValidationError) {
            mostrarErrorEdicion(errorEdicion, error.errores);
            return;
        }
        console.error("No se pudo actualizar:", error);
        mostrarToast("No se pudo guardar los cambios.", true);
    } finally {
        btnGuardarEditar.disabled = false;
    }
};

const manejarConfirmarEliminacion = async () => {
    if (!idAEliminar) return;

    btnConfirmarEliminar.disabled = true;

    try {
        await eliminarCheckIn(idAEliminar);
        modalEliminar.close();
        mostrarToast("Check-in eliminado");
        await cargarCheckIns();
    } catch (error) {
        console.error("No se pudo eliminar:", error);
        mostrarToast("No se pudo eliminar el registro.", true);
    } finally {
        btnConfirmarEliminar.disabled = false;
    }
};

// =========================================================================
// 4. EVENTOS E INICIALIZACIÓN
// =========================================================================
tableCheckins.addEventListener("click", (evento) => {
    if (evento.target.closest("button")) return;

    const celda = evento.target.closest("td.celda-dato");
    if (!celda) return;

    copiarCelda(celda);
});

btnCancelarEditar.addEventListener("click", () => modalEditar.close());
btnCancelarEliminar.addEventListener("click", () => modalEliminar.close());
formEditar.addEventListener("submit", manejarGuardarEdicion);
btnConfirmarEliminar.addEventListener("click", manejarConfirmarEliminacion);

buttonRefresh.addEventListener("click", cargarCheckIns);
tabPendientes.addEventListener("click", () => cambiarSolapa("pendientes"));
tabCargados.addEventListener("click", () => cambiarSolapa("cargados"));
inputBuscador.addEventListener("input", actualizarVista);

btnCompartirLink.addEventListener("click", () => {
    abrirModalLink(modalLink, inputLinkReserva, inputUrlCheckin);
});

inputLinkReserva.addEventListener("input", () => {
    inputUrlCheckin.value = construirUrlCheckIn(inputLinkReserva.value);
});

inputUrlCheckin.addEventListener("click", () => {
    inputUrlCheckin.select();
});

btnCopiarLink.addEventListener("click", () => {
    copiarTextoAlPortapapeles(inputUrlCheckin.value);
});
const autocompleteNacionalidad = inicializarAutocompleteNacionalidad(
    inputNacionalidadEditar,
    listaNacionalidadesEditar
);

modalEditar.addEventListener("close", () => autocompleteNacionalidad.cerrar());

btnCerrarLink.addEventListener("click", () => modalLink.close());

const inputFechaEditar = formEditar.elements.fechaDeNacimiento;
if (inputFechaEditar) {
    const ayer = new Date();
    ayer.setDate(ayer.getDate() - 1);
    inputFechaEditar.max = `${ayer.getFullYear()}-${String(ayer.getMonth() + 1).padStart(2, "0")}-${String(ayer.getDate()).padStart(2, "0")}`;
}
cargarCheckIns();