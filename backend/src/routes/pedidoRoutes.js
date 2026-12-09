const express = require('express');
const router = express.Router();

const {
    crearPedido,
    obtenerPedidosPorUsuario,
    pagarPedido
} = require('../controllers/pedidoController');

router.post('/', crearPedido);
router.post('/:id/pagar', pagarPedido);
router.get(
    '/usuario/:id_usuario',
     obtenerPedidosPorUsuario
    );

module.exports = router;