
// Guard
if (localStorage.getItem('adminSession') !== 'active') window.location.href = 'login.html';
function logout() { localStorage.removeItem('adminSession'); window.location.href = 'index.html'; }

const API = "http://localhost:8080/api/admin";

// File input label
document.getElementById('file').addEventListener('change', (e) => {
    const name = e.target.files[0]?.name || 'Seleccionar imagen...';
    document.getElementById('fileName').textContent = name;
});

function showToast(msg, isError = false) {
    const t = document.getElementById('toast');
    const dot = t.querySelector('.toast-dot');
    document.getElementById('toastMsg').textContent = msg;
    dot.style.background = isError ? 'var(--red)' : 'var(--green)';
    t.style.borderColor = isError ? 'var(--red)' : 'var(--green)';
    t.classList.add('show');
    setTimeout(() => t.classList.remove('show'), 3000);
}

async function cargarTallas() {
    try {
        const res = await fetch(`${API}/tallas`);
        const data = await res.json();
        const sel = document.getElementById("tallaId");
        sel.innerHTML = data.map(t => `<option value="${t.id}">${t.tallaje}</option>`).join('');
    } catch { /* ignorar */ }
}

async function listar() {
    try {
        const res = await fetch(`${API}/camisetas`);
        const data = await res.json();
        const tabla = document.getElementById("tabla");

        // Stats
        document.getElementById('statTotal').textContent = data.length;
        document.getElementById('statStock').textContent = data.filter(c => c.inventario.some(i => i.cantidad > 0)).length;
        document.getElementById('statRetro').textContent = data.filter(c => c.esRetro).length;
        document.getElementById('tableCount').textContent = `${data.length} producto${data.length !== 1 ? 's' : ''}`;

        if (!data.length) {
            tabla.innerHTML = `<tr><td colspan="5"><div class="empty-state"><div class="empty-icon"></div><p>Sin productos aún</p></div></td></tr>`;
            return;
        }

        tabla.innerHTML = data.map(c => {
            const stocksHTML = c.inventario.map(i => {
                const cls = i.cantidad === 0 ? 'stock-out' : i.cantidad <= 3 ? 'stock-low' : 'stock-ok';
                return `<span class="stock-badge ${cls}">${i.tallaje}: ${i.cantidad}</span>`;
            }).join('');
            return `
                <tr>
                    <td><img src="http://localhost:8080${c.imagen}" class="product-thumb" alt="${c.nombre}"></td>
                    <td>
                        <div class="product-name-cell">${c.nombre}</div>
                        <div class="product-type">${c.esRetro ? 'Retro' : '2026'}</div>
                    </td>
                    <td>${stocksHTML || '<span style="color:var(--muted);font-size:0.75rem">Sin tallas</span>'}</td>
                    <td class="price-cell">$${parseFloat(c.precio).toFixed(2)}</td>
                    <td class="actions-cell">
                        <button class="btn-edit" onclick='editar(${JSON.stringify(c)})'>Editar</button>
                        <button class="btn-delete" onclick="eliminar(${c.id}, this)" title="Eliminar">✕</button>
                    </td>
                </tr>`;
        }).join('');
    } catch (e) {
        document.getElementById("tabla").innerHTML = `<tr><td colspan="5"><div class="empty-state"><p>Error al cargar datos</p></div></td></tr>`;
    }
}

document.getElementById("formCamisa").addEventListener("submit", async (e) => {
    e.preventDefault();
    const btn = document.getElementById('btnSave');
    btn.textContent = 'GUARDANDO...';
    btn.disabled = true;

    const id = document.getElementById("camisaId").value;
    const file = document.getElementById("file").files[0];
    let imgPath = "";

    if (file) {
        const fd = new FormData();
        fd.append("file", file);
        const resImg = await fetch(`${API}/upload`, { method: "POST", body: fd });
        imgPath = await resImg.text();
    }

    const data = {
        nombre: document.getElementById("nombre").value,
        precio: document.getElementById("precio").value,
        esRetro: document.getElementById("esRetro").value === "true",
        tallaId: document.getElementById("tallaId").value,
        cantidad: document.getElementById("cantidad").value
    };
    if (imgPath) data.imagen = imgPath;

    try {
        const url = id ? `${API}/camisetas/${id}` : `${API}/camisetas`;
        const resp = await fetch(url, {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        });
        if (resp.ok) {
            showToast(id ? '✓ Producto actualizado' : '✓ Producto agregado');
            cancelarEdicion();
            listar();
        } else {
            showToast('Error al guardar', true);
        }
    } catch {
        showToast('Error de conexión', true);
    }

    btn.disabled = false;
    btn.textContent = 'GUARDAR PRODUCTO';
});

function editar(c) {
    document.getElementById("camisaId").value = c.id;
    document.getElementById("nombre").value = c.nombre;
    document.getElementById("precio").value = c.precio;
    document.getElementById("esRetro").value = c.esRetro.toString();

    document.getElementById("formLabel").textContent = 'Editando Producto';
    document.getElementById("formTitle").textContent = `EDITAR: ${c.nombre.toUpperCase()}`;
    document.getElementById("btnSave").textContent = 'ACTUALIZAR PRODUCTO';
    document.getElementById("btnCancel").style.display = 'block';
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function cancelarEdicion() {
    document.getElementById("camisaId").value = '';
    document.getElementById("formCamisa").reset();
    document.getElementById("fileName").textContent = 'Seleccionar imagen...';
    document.getElementById("formLabel").textContent = 'Nuevo Producto';
    document.getElementById("formTitle").textContent = 'AGREGAR CAMISETA';
    document.getElementById("btnSave").textContent = 'GUARDAR PRODUCTO';
    document.getElementById("btnCancel").style.display = 'none';
}

async function eliminar(id, btn) {
    if (!confirm('¿Seguro que quieres eliminar este producto?')) return;
    btn.textContent = '...';
    btn.disabled = true;
    try {
        await fetch(`${API}/camisetas/${id}`, { method: "DELETE" });
        showToast('✓ Producto eliminado');
        listar();
    } catch {
        showToast('Error al eliminar', true);
        btn.textContent = '✕';
        btn.disabled = false;
    }
}

cargarTallas();
listar();