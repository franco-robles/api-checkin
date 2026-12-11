const API_BASE = "/api/checkin";

export class ValidationError extends Error {
    constructor(errores) {
        super("Error de validación");
        this.name = "ValidationError";
        this.errores = errores;
    }
}

export const obtenerCheckIns = async () => {
    const respuesta = await fetch(API_BASE);
    if (!respuesta.ok) {
        throw new Error(`Error del servidor: ${respuesta.status}`);
    }
    return respuesta.json();
};

export const obtenerPendientes = async () => {
    const respuesta = await fetch(`${API_BASE}/pendientes`);
    if (!respuesta.ok) {
        throw new Error(`Error del servidor: ${respuesta.status}`);
    }
    return respuesta.json();
};

export const obtenerCargados = async () => {
    const respuesta = await fetch(`${API_BASE}/cargados`);
    if (!respuesta.ok) {
        throw new Error(`Error del servidor: ${respuesta.status}`);
    }
    return respuesta.json();
};

export const alternarEstadoCargado = async (id) => {
    const respuesta = await fetch(`${API_BASE}/${id}/cargado`, {
        method: "PATCH"
    });
    if (!respuesta.ok) {
        throw new Error(`Error al actualizar estado: ${respuesta.status}`);
    }
    return respuesta.json();
};

export const actualizarCheckIn = async (id, datos) => {
    const respuesta = await fetch(`${API_BASE}/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos)
    });

    if (respuesta.status === 400) {
        const errores = await respuesta.json();
        throw new ValidationError(errores);
    }

    if (!respuesta.ok) {
        throw new Error(`Error al editar: ${respuesta.status}`);
    }

    return respuesta.json();
};

export const eliminarCheckIn = async (id) => {
    const respuesta = await fetch(`${API_BASE}/${id}`, {
        method: "DELETE"
    });
    if (!respuesta.ok) {
        throw new Error(`Error al eliminar: ${respuesta.status}`);
    }
};