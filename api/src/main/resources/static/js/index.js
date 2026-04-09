
let filtroActual = "todos";
let paginaActual = 1;
const itemsPorPagina = 12;
const API = "http://localhost:8080/api/public/camisetas";
let camSel = null, tallSel = null;
let allData = [];
const modal = new bootstrap.Modal(document.getElementById('modalCompra'));

async function cargar() {
    try {
        const res = await fetch(API);
        allData = await res.json();
        aplicarFiltrosYBusqueda();
    } catch (e) {
        document.getElementById("catalogo").innerHTML =
            `<div class="col-12 text-center py-5" style="color:var(--muted)">
                No se pudo cargar el catálogo. Intenta de nuevo.
            </div>`;
    }
}

function renderCatalogo(data) {
    const cat = document.getElementById("catalogo");

    if (!data.length) {
        cat.innerHTML = `
        <div class="col-12 text-center py-5" 
             style="color:var(--muted);font-family:'Bebas Neue',sans-serif;font-size:1.5rem;letter-spacing:3px">
            SIN RESULTADOS
        </div>`;
        return;
    }

    data = [...data].sort((a, b) => a.nombre.localeCompare(b.nombre));

    const inicio = (paginaActual - 1) * itemsPorPagina;
    const fin = inicio + itemsPorPagina;
    const paginaData = data.slice(inicio, fin);

    cat.innerHTML = paginaData.map((c, i) => {

        const tieneStock = c.inventario.some(i => i.cantidad > 0);
        const totalStock = c.inventario.reduce((acc, i) => acc + i.cantidad, 0);

        const sizesHTML = c.inventario.map(i =>
            `<span class="size-chip ${i.cantidad <= 0 ? 'sold-out' : ''}">
                ${i.tallaje}
            </span>`
        ).join("");

        const badgeClass = !tieneStock ? 'badge-agotado' : c.esRetro ? 'badge-retro' : 'badge-nueva';
        const badgeText = !tieneStock ? 'Agotado' : c.esRetro ? 'Retro' : '2026';

        let stockMsg = '';
        if (tieneStock && totalStock <= 5) {
            stockMsg = `<div style="color:#ff5252;font-size:0.75rem;letter-spacing:1px">Últimas unidades</div>`;
        } else if (tieneStock) {
            stockMsg = `<div style="color:var(--muted);font-size:0.75rem;letter-spacing:1px">Disponible ahora</div>`;
        }

        return `
        <div class="col-6 col-md-4 col-lg-3 product-col" 
             style="animation-delay:${i * 0.07}s">
            <div class="product-card">
                <div class="card-image-wrap">
                    <img src="http://localhost:8080${c.imagen}" 
                         alt="${c.nombre}" loading="lazy">
                    <span class="card-badge ${badgeClass}">${badgeText}</span>
                </div>

                <div class="card-body-custom">
                    <div class="card-name">${c.nombre}</div>

                    <div style="font-size:0.75rem;color:var(--muted);letter-spacing:1px">
                        ${c.esRetro ? 'Edición retro limitada' : 'Nueva colección 2026'}
                    </div>

                    <div class="card-price">$${c.precio.toFixed(2)}</div>

                    ${stockMsg}

                    <div class="sizes-row">
                        ${sizesHTML || '<span style="color:var(--muted);font-size:0.75rem">Sin tallas</span>'}
                    </div>

                    <div class="divider-line"></div>

                    <button class="btn-buy ${!tieneStock ? 'disabled' : ''}" 
                        ${!tieneStock ? 'disabled' : `onclick='abrir(${JSON.stringify(c)})'`}>
                        ${tieneStock ? 'QUIERO ESTA' : 'AGOTADO'}
                    </button>
                </div>
            </div>
        </div>`;
    }).join("");

    renderPaginacion(data.length);
}

function renderPaginacion(totalItems) {
    let paginacion = document.getElementById("paginacion");

    if (!paginacion) {
        paginacion = document.createElement("div");
        paginacion.id = "paginacion";
        paginacion.style.textAlign = "center";
        paginacion.style.marginTop = "30px";
        document.querySelector(".catalog-section .container").appendChild(paginacion);
    }

    const totalPaginas = Math.ceil(totalItems / itemsPorPagina);

    paginacion.innerHTML = "";

    for (let i = 1; i <= totalPaginas; i++) {
        const btn = document.createElement("button");
        btn.innerText = i;

        btn.style.margin = "5px";
        btn.style.padding = "8px 14px";
        btn.style.borderRadius = "6px";
        btn.style.border = "1px solid var(--border)";
        btn.style.background = i === paginaActual ? "var(--green)" : "var(--card-bg)";
        btn.style.color = i === paginaActual ? "#000" : "var(--text)";
        btn.style.cursor = "pointer";

        btn.onclick = () => {
            paginaActual = i;
            renderCatalogo(allData);
            window.scrollTo({ top: 0, behavior: 'smooth' });
        };

        paginacion.appendChild(btn);
    }
}


function aplicarFiltrosYBusqueda() {
    let resultado = [...allData];


    if (filtroActual === 'retro') {
        resultado = resultado.filter(c => c.esRetro);
    } else if (filtroActual === 'actual') {
        resultado = resultado.filter(c => !c.esRetro);
    } else if (filtroActual === 'stock') {
        resultado = resultado.filter(c => c.inventario.some(i => i.cantidad > 0));
    }

    const texto = document.getElementById("buscador").value.toLowerCase();

    if (texto) {
        resultado = resultado.filter(c =>
            c.nombre.toLowerCase().includes(texto)
        );
    }

    renderCatalogo(resultado);
}

function filtrar(tipo, btn) {
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');

    filtroActual = tipo;
    paginaActual = 1;

    aplicarFiltrosYBusqueda();
}

function buscar() {
    paginaActual = 1;
    aplicarFiltrosYBusqueda();
}

function abrir(c) {
    camSel = c;
    tallSel = null;

    document.getElementById("mNombre").innerText = c.nombre;

    const cont = document.getElementById("mTallas");
    const btn = document.getElementById("btnWp");

    cont.innerHTML = "";
    btn.disabled = true;

    c.inventario
        .filter(i => i.cantidad > 0)
        .forEach(i => {

            const b = document.createElement("button");
            b.className = "modal-size-btn";


            b.innerText = `${i.tallaje} (${i.cantidad})`;

            b.onclick = () => {
                document.querySelectorAll('.modal-size-btn')
                    .forEach(x => x.classList.remove('selected'));

                b.classList.add('selected');
                tallSel = i.tallaje;
                btn.disabled = false;
            };

            cont.appendChild(b);
        });

    modal.show();
}
document.getElementById("btnWp").onclick = () => {
    const tel = "50686670745";
    const txt = `¡Hola CamiKana! Me interesa la camisa *${camSel.nombre}* en talla *${tallSel}*. ¿Está disponible?`;
    window.open(`https://wa.me/${tel}?text=${encodeURIComponent(txt)}`, '_blank');
};

cargar();
