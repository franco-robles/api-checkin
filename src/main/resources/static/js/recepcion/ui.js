const TOTAL_COLUMNAS = 14;

const ICONO_EDITAR = `
    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M12 20h9"></path>
        <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
    </svg>`;

const ICONO_ELIMINAR = `
    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <polyline points="3 6 5 6 21 6"></polyline>
        <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"></path>
        <path d="M10 11v6"></path>
        <path d="M14 11v6"></path>
        <path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"></path>
    </svg>`;

let toastTimeout = null;

export const mostrarToast = (mensaje, esError = false) => {
    let toast = document.getElementById("toast-copiado");
    if (!toast) {
        toast = document.createElement("div");
        toast.id = "toast-copiado";
        toast.className = "toast";
        document.body.append(toast);
    }

    toast.textContent = mensaje;
    toast.classList.toggle("error", esError);
    toast.classList.add("visible");

    clearTimeout(toastTimeout);
    toastTimeout = setTimeout(() => {
        toast.classList.remove("visible");
    }, esError ? 3500 : 1800);
};

export const mostrarFilaMensaje = (tbody, mensaje, claseCss) => {
    tbody.replaceChildren();
    const fila = document.createElement("tr");
    const celda = document.createElement("td");
    celda.colSpan = TOTAL_COLUMNAS;
    celda.classList.add(claseCss);
    celda.textContent = mensaje;

    fila.append(celda);
    tbody.append(fila);
};

const formatearFecha = (fechaIso) => {
    if (!fechaIso) return "-";
    const [anio, mes, dia] = fechaIso.split("-");
    return `${dia}/${mes}/${anio}`;
};

const crearFilaCheckIn = (checkin, { onToggleCargado, onEditar, onEliminar }) => {
    const fila = document.createElement("tr");
    const columnas = [
        checkin.reserva || "-",
        checkin.nombre,
        checkin.apellido,
        checkin.dni,
        formatearFecha(checkin.fechaDeNacimiento),
        checkin.telefono,
        checkin.email || "-",
        checkin.nacionalidad || "-",
        checkin.provincia || "-",
        checkin.direccion,
        checkin.codigo_postal || "-",
        checkin.patente || "-"
    ];

    columnas.forEach((dato) => {
        const celda = document.createElement("td");
        celda.classList.add("celda-dato");
        celda.textContent = dato;

        if (dato && dato !== "-") {
            celda.title = dato;
        }

        fila.append(celda);
    });

    const celdaEstado = document.createElement("td");
    const btnEstado = document.createElement("button");
    btnEstado.type = "button";
    btnEstado.classList.add("btn-estado");

    if (checkin.cargado) {
        fila.classList.add("fila-procesada");
        btnEstado.classList.add("procesado");
        btnEstado.textContent = "Cargado ✓";
    } else {
        btnEstado.textContent = "Pendiente";
    }

    btnEstado.addEventListener("click", () => onToggleCargado(checkin.id, btnEstado));
    celdaEstado.append(btnEstado);

    const celdaAcciones = document.createElement("td");
    celdaAcciones.classList.add("acciones-celda");

    const btnEditar = document.createElement("button");
    btnEditar.type = "button";
    btnEditar.classList.add("btn-accion", "editar");
    btnEditar.title = "Editar";
    btnEditar.setAttribute("aria-label", "Editar");
    btnEditar.innerHTML = ICONO_EDITAR;
    btnEditar.addEventListener("click", () => onEditar(checkin));

    const btnEliminar = document.createElement("button");
    btnEliminar.type = "button";
    btnEliminar.classList.add("btn-accion", "eliminar");
    btnEliminar.title = "Eliminar";
    btnEliminar.setAttribute("aria-label", "Eliminar");
    btnEliminar.innerHTML = ICONO_ELIMINAR;
    btnEliminar.addEventListener("click", () => onEliminar(checkin));

    celdaAcciones.append(btnEditar, btnEliminar);
    fila.append(celdaEstado, celdaAcciones);
    return fila;
};

export const renderizarTabla = (tbody, lista, { textoBusqueda, solapaActiva }, callbacks) => {
    if (lista.length === 0) {
        let mensajeVacio = solapaActiva === "pendientes"
            ? "No hay check-ins pendientes."
            : "No hay check-ins cargados todavía.";

        if (textoBusqueda) {
            mensajeVacio = `No se encontraron resultados para "${textoBusqueda}".`;
        }

        mostrarFilaMensaje(tbody, mensajeVacio, "estado-vacio");
        return;
    }

    tbody.replaceChildren();
    lista.forEach((checkin) => {
        tbody.append(crearFilaCheckIn(checkin, callbacks));
    });
};

export const abrirModalEditar = (modal, form, errorBox, checkin) => {
    ocultarErrorEdicion(errorBox);

    form.reserva.value = checkin.reserva || "";
    form.nombre.value = checkin.nombre || "";
    form.apellido.value = checkin.apellido || "";
    form.fechaDeNacimiento.value = checkin.fechaDeNacimiento || "";
    form.dni.value = checkin.dni || "";
    form.telefono.value = checkin.telefono || "";
    form.email.value = checkin.email || "";
    form.nacionalidad.value = checkin.nacionalidad || "";
    form.provincia.value = checkin.provincia || "";
    form.direccion.value = checkin.direccion || "";
    form.codigo_postal.value = checkin.codigo_postal || "";
    form.patente.value = checkin.patente || "";

    modal.showModal();
};

export const leerDatosFormularioEdicion = (form) => ({
    reserva: form.reserva.value.trim(),
    nombre: form.nombre.value.trim(),
    apellido: form.apellido.value.trim(),
    fechaDeNacimiento: form.fechaDeNacimiento.value.trim(),
    dni: form.dni.value.trim(),
    telefono: form.telefono.value.trim(),
    email: form.email.value.trim(),
    nacionalidad: form.nacionalidad.value.trim(),
    provincia: form.provincia.value.trim(),
    direccion: form.direccion.value.trim(),
    codigo_postal: form.codigo_postal.value.trim(),
    patente: form.patente.value.trim()
});

export const mostrarErrorEdicion = (errorBox, errores) => {
    errorBox.textContent = Object.values(errores).join(" · ");
    errorBox.hidden = false;
};

export const ocultarErrorEdicion = (errorBox) => {
    errorBox.hidden = true;
    errorBox.textContent = "";
};

export const abrirModalEliminar = (modal, textoEl, checkin) => {
    textoEl.textContent =
        `¿Seguro que querés eliminar el check-in de ${checkin.nombre} ${checkin.apellido} (DNI ${checkin.dni})? Esta acción no se puede deshacer.`;
    modal.showModal();
};

export const copiarCelda = async (celda) => {
    const texto = celda.textContent.trim();
    if (!texto || texto === "-") return;

    try {
        await navigator.clipboard.writeText(texto);
        celda.classList.add("celda-copiada");
        mostrarToast(`Copiado: ${texto}`);

        setTimeout(() => {
            celda.classList.remove("celda-copiada");
        }, 800);
    } catch (error) {
        console.error("Error al copiar la celda:", error);
    }
};

export const construirUrlCheckIn = (reserva = "") => {
    const url = new URL("/", window.location.origin);
    const reservaLimpia = reserva.trim();

    if (reservaLimpia) {
        url.searchParams.set("reserva", reservaLimpia);
    }

    return url.toString();
};

export const abrirModalLink = (modal, inputReserva, inputUrl) => {
    inputReserva.value = "";
    inputUrl.value = construirUrlCheckIn();
    modal.showModal();
};

export const copiarTextoAlPortapapeles = async (texto, mensajeExito = "Link copiado al portapapeles") => {
    try {
        await navigator.clipboard.writeText(texto);
        mostrarToast(mensajeExito);
    } catch (error) {
        console.error("Error al copiar al portapapeles:", error);
        mostrarToast("No se pudo copiar el link.", true);
    }
};