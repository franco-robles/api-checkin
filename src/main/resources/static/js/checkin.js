import { inicializarAutocompleteNacionalidad } from "./shared/nacionalidad.js";

// =========================================================================
// 1. REFERENCIAS AL DOM Y PARÁMETROS DE URL
// =========================================================================
const form = document.getElementById("checkinForm");
const inputReserva = document.getElementById("reserva");
const checkboxTerminos = document.getElementById("terminos");
const errorTerminos = document.getElementById("error-terminos");
const contenedorErrores = document.getElementById("error-formulario");

const pantallaExito = document.getElementById("pantalla-exito");
const btnNuevoCheckin = document.getElementById("btn-nuevo-checkin");
const btnEnviar = form.querySelector('button[type="submit"]');
const textoOriginalBoton = btnEnviar ? btnEnviar.textContent : "Enviar";

const inputNacionalidad = document.getElementById("nacionalidad");
const listaNacionalidades = document.getElementById("lista-nacionalidades");
const inputFechaNacimiento = document.getElementById("fechaDeNacimiento");
const numeroReserva = new URLSearchParams(window.location.search).get("reserva");

// =========================================================================
// 2. HELPERS DE UI Y VALIDACIÓN
// =========================================================================
const precargarReserva = () => {
    if (numeroReserva && inputReserva) {
        inputReserva.value = numeroReserva;
    }
};

const limpiarErrores = () => {
    contenedorErrores.hidden = true;
    contenedorErrores.replaceChildren();
    errorTerminos.style.display = "none";

    document.querySelectorAll(".input-error").forEach((input) => {
        input.classList.remove("input-error");
    });
};

const mostrarErrores = (errores) => {
    const lista = document.createElement("ul");

    Object.entries(errores).forEach(([campo, mensaje]) => {
        const item = document.createElement("li");
        item.textContent = mensaje;
        lista.append(item);

        const input =
            document.querySelector(`[name="${campo}"]`) ||
            document.getElementById(campo);
        if (input) {
            input.classList.add("input-error");
        }
    });

    contenedorErrores.replaceChildren(lista);
    contenedorErrores.hidden = false;
    contenedorErrores.scrollIntoView({ behavior: "smooth", block: "nearest" });
};

const mostrarPantallaExito = () => {
    form.reset();
    limpiarErrores();
    form.hidden = true;
    pantallaExito.hidden = false;
    window.scrollTo({ top: 0, behavior: "smooth" });
};

const volverAlFormulario = () => {
    pantallaExito.hidden = true;
    form.hidden = false;
    precargarReserva();
};

// =========================================================================
// 3. ENVÍO DEL FORMULARIO
// =========================================================================
const enviarCheckIn = async (evento) => {
    evento.preventDefault();

    if (!checkboxTerminos.checked) {
        errorTerminos.style.display = "block";
        return;
    }

    limpiarErrores();

    const formData = new FormData(form);
    const datosEnObjeto = Object.fromEntries(
        Array.from(formData.entries(), ([clave, valor]) => [
            clave,
            typeof valor === "string" ? valor.trim() : valor
        ])
    );
    delete datosEnObjeto.terminos;

    if (btnEnviar) {
        btnEnviar.disabled = true;
        btnEnviar.textContent = "Enviando...";
    }

    try {
        const respuesta = await fetch("/api/checkin", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(datosEnObjeto)
        });

        if (respuesta.status === 400) {
            const errores = await respuesta.json();
            mostrarErrores(errores);
            return;
        }

        if (!respuesta.ok) {
            throw new Error(`Error del servidor: ${respuesta.status}`);
        }

        mostrarPantallaExito();
    } catch (error) {
        console.error("Error al enviar check-in:", error);
        mostrarErrores({
            general: "No se pudo conectar con el servidor. Intentá nuevamente."
        });
    } finally {
        if (btnEnviar) {
            btnEnviar.disabled = false;
            btnEnviar.textContent = textoOriginalBoton;
        }
    }
};

// =========================================================================
// 4. EVENTOS E INICIALIZACIÓN
// =========================================================================
form.addEventListener("submit", enviarCheckIn);

checkboxTerminos.addEventListener("change", () => {
    if (checkboxTerminos.checked) {
        errorTerminos.style.display = "none";
    }
});

if (btnNuevoCheckin) {
    btnNuevoCheckin.addEventListener("click", volverAlFormulario);
}

if (inputFechaNacimiento) {
    const ayer = new Date();
    ayer.setDate(ayer.getDate() - 1);
    const yyyy = ayer.getFullYear();
    const mm = String(ayer.getMonth() + 1).padStart(2, "0");
    const dd = String(ayer.getDate()).padStart(2, "0");
    inputFechaNacimiento.max = `${yyyy}-${mm}-${dd}`;
}

inicializarAutocompleteNacionalidad(inputNacionalidad, listaNacionalidades);
precargarReserva();