import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import Container from 'react-bootstrap/Container';
import Card from 'react-bootstrap/Card';
import Table from 'react-bootstrap/Table';
import Badge from 'react-bootstrap/Badge';
import App_navbar from '../../components/navbar/navbar';
import Footer from '../../components/footer/footer';
import { getBoletasUsuario, getBoletas } from '../../api/pasteleriaApi';
import { getUsuarioActual } from '../../auth/auth';

function Pedidos() {
  const usuario = getUsuarioActual();
  const [pedidos, setPedidos] = useState([]);
  const [cargando, setCargando] = useState(Boolean(usuario));
  const [error, setError] = useState('');

  useEffect(() => {
    if (!usuario) return;

    let activo = true;

    async function cargarPedidos() {
      setCargando(true);
      setError('');
      try {
        let data;
        if (usuario.id) {
          try {
            data = await getBoletasUsuario(usuario.id);
          } catch {
            const todas = await getBoletas();
            const lista = Array.isArray(todas) ? todas : [];
            data = lista.filter(
              (b) => b.usuarioId === usuario.id || b.usuario?.id === usuario.id
            );
          }
        } else {
          data = await getBoletas();
        }

        if (!activo) return;

        const listaNormalizada = (Array.isArray(data) ? data : []).map((b, idx) => {
          const lineasCrudas = Array.isArray(b.detalles)
            ? b.detalles
            : Array.isArray(b.items)
              ? b.items
              : [];

          const items = lineasCrudas.map((item, itemIdx) => ({
            idLinea: item.idLinea || item.id || `${b.id || idx}-${itemIdx}`,
            nombre: item.nombreProducto || item.nombre || item.producto?.nombre || 'Producto',
            mensaje: item.mensaje || '',
            cantidad: Number(item.cantidad) || 1,
            precio: Number(item.precioUnitario ?? item.precio ?? 0),
          }));

          return {
            ...b,
            codigo: b.codigo || (b.id ? `BOL-${b.id}` : `PED-${idx + 1}`),
            estado: b.estado || 'Confirmado',
            fecha: b.fecha || b.fechaCreacion || b.createdAt || '',
            fechaEntrega: b.fechaEntrega || '',
            direccion: b.direccion || '',
            comuna: b.comuna || '',
            total: Number(b.total || 0),
            items,
          };
        });

        setPedidos(listaNormalizada);
      } catch (err) {
        if (activo) {
          setError(err.message || 'No se pudieron cargar tus pedidos');
        }
      } finally {
        if (activo) {
          setCargando(false);
        }
      }
    }

    cargarPedidos();

    return () => {
      activo = false;
    };
  }, [usuario?.id]);

  return (
    <>
      <App_navbar />
      <Container className="my-5 flex-grow-1">
        <h2 className="mb-4 fw-bold">Mis Pedidos</h2>

        {!usuario && (
          <p>
            Debes <Link to="/login">iniciar sesión</Link> para ver tus pedidos.
          </p>
        )}

        {usuario && cargando && <p>Cargando pedidos...</p>}

        {usuario && !cargando && error && (
          <div className="alert alert-danger py-2 rounded-3 mb-3" role="alert">
            {error}
          </div>
        )}

        {usuario && !cargando && !error && pedidos.length === 0 && (
          <div>
            <p>Aún no tienes pedidos.</p>
            <Link to="/catalogo" className="btn btn-rosa">Ir al catálogo</Link>
          </div>
        )}

        {pedidos.map((pedido) => (
          <Card key={pedido.codigo} className="p-4 mb-4">
            <div className="d-flex justify-content-between flex-wrap mb-2">
              <h4>Pedido {pedido.codigo}</h4>
              <Badge className="badge-rosa fs-6">{pedido.estado}</Badge>
            </div>
            <p className="text-secondary mb-3">
              {pedido.fecha && `Comprado el ${pedido.fecha} - `}
              {pedido.fechaEntrega && `Entrega el ${pedido.fechaEntrega}`}
              {(pedido.direccion || pedido.comuna) && ` en ${pedido.direccion}${pedido.comuna ? `, ${pedido.comuna}` : ''}`}
            </p>
            {pedido.items.length > 0 && (
              <Table responsive>
                <thead>
                  <tr>
                    <th>Producto</th>
                    <th>Cantidad</th>
                    <th>Subtotal</th>
                  </tr>
                </thead>
                <tbody>
                  {pedido.items.map((item) => (
                    <tr key={item.idLinea}>
                      <td>
                        {item.nombre}
                        {item.mensaje && <div className="small text-muted">Mensaje: {item.mensaje}</div>}
                      </td>
                      <td>{item.cantidad}</td>
                      <td>${(item.precio * item.cantidad).toLocaleString('es-CL')}</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            )}
            <div className="d-flex justify-content-between align-items-center">
              <span className="fw-bold fs-5 text-purpura">
                Total: ${pedido.total.toLocaleString('es-CL')}
              </span>
              <Link to="/envios" className="btn btn-borde-rosa btn-sm">Ver seguimiento</Link>
            </div>
          </Card>
        ))}
      </Container>
      <Footer />
    </>
  );
}

export default Pedidos;