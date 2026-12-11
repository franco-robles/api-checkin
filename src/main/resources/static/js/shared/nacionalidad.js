const CODIGOS_PAISES = [
    "AF","AL","DE","AD","AO","AG","SA","DZ","AR","AM","AU","AT","AZ","BS","BD","BB",
    "BH","BE","BZ","BJ","BY","BO","BA","BW","BR","BN","BG","BF","BI","BT","CV","KH",
    "CM","CA","QA","TD","CL","CN","CY","CO","KM","CG","CD","KP","KR","CI","CR","HR",
    "CU","DK","DM","EC","EG","SV","AE","ER","SK","SI","ES","US","EE","ET","PH","FI",
    "FJ","FR","GA","GM","GE","GH","GD","GR","GT","GN","GQ","GW","GY","HT","HN","HU",
    "IN","ID","IQ","IR","IE","IS","IL","IT","JM","JP","JO","KZ","KE","KG","KI","KW",
    "LA","LS","LV","LB","LR","LY","LI","LT","LU","MK","MG","MY","MW","MV","ML","MT",
    "MA","MU","MR","MX","FM","MD","MC","MN","ME","MZ","MM","NA","NR","NP","NI","NE",
    "NG","NO","NZ","OM","NL","PK","PW","PS","PA","PG","PY","PE","PL","PT","PR","GB",
    "CF","CZ","DO","RW","RO","RU","WS","KN","SM","VC","LC","ST","SN","RS","SC","SL",
    "SG","SY","SO","LK","ZA","SD","SS","SE","CH","SR","TH","TW","TZ","TJ","TL","TG",
    "TO","TT","TN","TM","TR","TV","UA","UG","UY","UZ","VU","VA","VE","VN","YE","DJ",
    "ZM","ZW"
];

const traductorPaises = new Intl.DisplayNames(["es"], { type: "region" });

const PAISES = CODIGOS_PAISES
    .map((codigo) => traductorPaises.of(codigo))
    .sort((a, b) => a.localeCompare(b, "es"));

const normalizarTexto = (texto) =>
    texto
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim();

export const inicializarAutocompleteNacionalidad = (inputEl, listaEl) => {
    if (!inputEl || !listaEl) {
        return { cerrar: () => {} };
    }

    const contenedor = inputEl.closest(".campo-autocomplete");

    const cerrar = () => {
        listaEl.hidden = true;
    };

    const renderizar = (filtro) => {
        const prefijo = normalizarTexto(filtro);
        const coincidencias = prefijo
            ? PAISES.filter((pais) => normalizarTexto(pais).startsWith(prefijo))
            : PAISES;

        listaEl.replaceChildren();

        if (coincidencias.length === 0) {
            const item = document.createElement("li");
            item.className = "sin-resultados";
            item.textContent = "Sin coincidencias";
            listaEl.append(item);
            listaEl.hidden = false;
            return;
        }

        coincidencias.forEach((pais) => {
            const item = document.createElement("li");
            item.textContent = pais;
            item.addEventListener("click", () => {
                inputEl.value = pais;
                cerrar();
            });
            listaEl.append(item);
        });

        listaEl.hidden = false;
    };

    inputEl.addEventListener("focus", () => renderizar(inputEl.value));
    inputEl.addEventListener("input", () => renderizar(inputEl.value));

    inputEl.addEventListener("keydown", (evento) => {
        if (evento.key === "Escape" && !listaEl.hidden) {
            evento.preventDefault(); // Evita cerrar el <dialog> si solo querés cerrar la lista
            cerrar();
        } else if (evento.key === "Tab") {
            cerrar();
        }
    });

    document.addEventListener("click", (evento) => {
        if (contenedor && !contenedor.contains(evento.target)) {
            cerrar();
        }
    });

    return { cerrar };
};