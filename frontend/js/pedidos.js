const listaPedidos =
    document.getElementById('lista-pedidos');


async function cargarPedidos() {

    const usuario = JSON.parse(
        localStorage.getItem('usuario')
    );


    if (!usuario) {

        listaPedidos.innerHTML = `
            <div class="mensaje-pedidos">

                <h3>Debes iniciar sesión</h3>

                <p>
                    Inicia sesión para consultar
                    tus pedidos.
                </p>

                <a href="login.html">
                    Iniciar sesión
                </a>

            </div>
        `;

        return;
    }


    try {

        const respuesta = await fetch(
            `http://localhost:3000/api/pedidos/usuario/${usuario.id_usuario}`
        );


        const pedidos = await respuesta.json();


        if (!respuesta.ok) {

            listaPedidos.innerHTML = `
                <p>
                    ${pedidos.mensaje}
                </p>
            `;

            return;
        }


        if (pedidos.length === 0) {

            listaPedidos.innerHTML = `
                <div class="mensaje-pedidos">

                    <h3>No tienes pedidos todavía</h3>

                    <p>
                        Cuando realices una compra,
                        aparecerá aquí.
                    </p>

                    <a href="productos.html">
                        Ver productos
                    </a>

                </div>
            `;

            return;
        }


        listaPedidos.innerHTML = '';


        pedidos.forEach(pedido => {

            const tarjeta =
                document.createElement('div');

            tarjeta.classList.add('pedido-card');

            const pendiente =
                String(pedido.estado).toUpperCase() === 'PENDIENTE';


            const fecha =
                new Date(pedido.fecha_pedido);


            tarjeta.innerHTML = `

                <h3>
                    Pedido #${pedido.id_pedido}
                </h3>

                <p>
                    Fecha:
                    ${fecha.toLocaleDateString('es-PE')}
                </p>

                <p>
                    Estado:
                    <strong>
                        ${pendiente ? 'Pendiente de pago' : pedido.estado}
                    </strong>
                </p>

                <p>
                    Total:
                    <strong>
                        S/ ${Number(pedido.total).toFixed(2)}
                    </strong>
                </p>

                ${pendiente && usuario.rol === 'CLIENTE' ? `
                    <button
                        class="btn-pagar-pedido"
                        onclick="pagarPedido(${pedido.id_pedido})"
                    >
                        Pagar pedido (demo)
                    </button>
                ` : ''}

            `;


            listaPedidos.appendChild(tarjeta);

        });


    } catch (error) {

        console.error(
            'Error al cargar pedidos:',
            error
        );


        listaPedidos.innerHTML = `
            <p>
                No se pudieron cargar tus pedidos.
            </p>
        `;
    }
}


async function pagarPedido(idPedido) {

    const usuario = JSON.parse(
        localStorage.getItem('usuario')
    );

    if (!usuario || usuario.rol !== 'CLIENTE') {
        alert('Inicia sesión con una cuenta de cliente para pagar este pedido.');
        return;
    }

    const confirmar = confirm(
        'Pago de demostración: no se realizará ningún cobro real. ¿Deseas marcar este pedido como pagado?'
    );

    if (!confirmar) {
        return;
    }

    try {
        const respuesta = await fetch(
            `http://localhost:3000/api/pedidos/${idPedido}/pagar`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    id_usuario: usuario.id_usuario
                })
            }
        );

        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            alert(resultado.mensaje || 'No se pudo registrar el pago.');
            return;
        }

        alert('Pago de demostración registrado. No se realizó ningún cobro real.');
        await cargarPedidos();

    } catch (error) {
        console.error('Error al registrar el pago:', error);
        alert('No se pudo conectar con el servidor.');
    }
}


cargarPedidos();