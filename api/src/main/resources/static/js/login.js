document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('btnLogin');
    const errMsg = document.getElementById('errorMsg');
    btn.textContent = 'VERIFICANDO...';
    btn.disabled = true;
    errMsg.style.display = 'none';

    try {
        const response = await fetch('http://localhost:8080/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: document.getElementById('user').value,
                password: document.getElementById('pass').value
            })
        });

        if (response.ok) {
            btn.textContent = '✓ ACCESO CONCEDIDO';
            btn.style.background = '#00e05c';
            localStorage.setItem('adminSession', 'active');
            setTimeout(() => window.location.href = 'dashboard.html', 600);
        } else {
            errMsg.style.display = 'block';
            btn.textContent = 'ENTRAR AL CAMPO';
            btn.disabled = false;
        }
    } catch {
        errMsg.style.display = 'block';
        btn.textContent = 'ENTRAR AL CAMPO';
        btn.disabled = false;
    }
});