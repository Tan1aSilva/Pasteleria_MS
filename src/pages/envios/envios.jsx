import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import Container from 'react-bootstrap/Container';
import Row from 'react-bootstrap/Row';
import Col from 'react-bootstrap/Col';
import Card from 'react-bootstrap/Card';
import Form from 'react-bootstrap/Form';
import Button from 'react-bootstrap/Button';
import Table from 'react-bootstrap/Table';
import Badge from 'react-bootstrap/Badge';
import Alert from 'react-bootstrap/Alert';
import App_navbar from '../../components/navbar/navbar';
import Footer from '../../components/footer/footer';
import { getEnvios, crearEnvio, getBoletas, getBoletasUsuario } from '../../api/pasteleriaApi';
import { getUsuarioActual } from '../../auth/auth';
import estilos from './envios.module.css';

const ESTADOS = ['Preparando', 'En Camino', 'Entregado'];

function normalizarEnvio(item, idx) {
  const boleta = item.boleta || {};
  const idBase = item.boletaId || boleta.id || item.id || idx + 1;
  return {
    ...item,
    id: item.id || idBase,
    boletaId: idBase,
    usuarioId: item.usuarioId ?? boleta.usuarioId ?? item.usuario?.id ?? boleta.usuario?.id,
    codigo: item.codigo || boleta.codigo || `BOL-${idBase}`,
    direccion: item.direccion || boleta.direccion || 'Sin dirección',
    comuna: item.comuna || boleta.comuna || '',
    fechaEntrega: item.fechaEntrega || boleta.fechaEntrega || '',
    estado: item.estado || boleta.estado || 'Preparando',
  };
}

function Envios() {
  const usuario = getUsuarioActual();
  const rolNormalizado = String(usuario?.rol || '').toUpperCase();
  const esPersonalOperativo =
    rolNormalizado.includes('ADMIN') || rolNormalizado.includes('VENDEDOR');

  const [envios, setEnvios] = useState([]);
  const [todosLosEnvios, setTodosLosEnvios] = useState([]);
  const [cargando, setCargando] = useState(false);

  const [idPedido, setIdPedido] = useState('');
  const [fechaEntrega, setFechaEntrega] = useState('');

  const [buscarCodigo, setBuscarCodigo] = useState('');
  const [resultado, setResultado] = useState(null);
  const [mensajeError, setMensajeError] = useState('');
  const [notificacion, setNotificacion] = useState('');

  useEffect(() => {
    let activo = true;

    async function cargarDatos() {
      setCargando(true);
      try {
        let listaEnvios = [];
        try {
          const respEnvios = await getEnvios();
          if (Array.isArray(respEnvios)) listaEnvios = respEnvios;
        } catch {
          listaEnvios = [];
        }

        let listaBoletas = [];
        try {
          const respBoletas = await getBoletas();
          if (Array.isArray(respBoletas)) listaBoletas = respBoletas;
        } catch {
          if (usuario?.id) {
            try {
              const respUser = await getBoletasUsuario(usuario.id);
              if (Array.isArray(respUser)) listaBoletas = respUser;
            } catch {
              listaBoletas = [];
            }
          }
        }

        if (!activo) return;

        const combinados = [
          ...listaEnvios.map((e, i) => normalizarEnvio(e, i)),
          ...listaBoletas
            .filter(
              (b) =>
                !listaEnvios.some(
                  (e) =>
                    (e.boletaId && e.boletaId === b.id) ||
                    (e.codigo && b.codigo && e.codigo === b.codigo)
                )
            )
            .map((b, i) => normalizarEnvio(b, i)),
        ];

        setTodosLosEnvios(combinados);

        if (usuario) {
          const delUsuario =
            usuario.id && !esPersonalOperativo
              ? combinados.filter((item) => !item.usuarioId || item.usuarioId === usuario.id)
              : combinados;
          setEnvios(delUsuario);
        }
      } finally {
        if (activo) setCargando(false);
      }
    }

    cargarDatos();

    return () => {
      activo = false;
    };
  }, [usuario?.id, esPersonalOperativo]);

  async function cambiarFecha(e) {
    e.preventDefault();

    const pedido = envios.find((item) => item.codigo === idPedido);
    if (!pedido || !fechaEntrega) {
      setMensajeError('Selecciona un pedido y una fecha');
      return;
    }

    const actualizado = { ...pedido, fechaEntrega };
    try {
      await crearEnvio({
        boletaId: pedido.boletaId,
        codigo: pedido.codigo,
        direccion: pedido.direccion,
        comuna: pedido.comuna,
        fechaEntrega,
        estado: pedido.estado,
      });
    } catch {}

    setEnvios(envios.map((item) => (item.codigo === idPedido ? actualizado : item)));
    setTodosLosEnvios(todosLosEnvios.map((item) => (item.codigo === idPedido ? actualizado : item)));
    setNotificacion('La entrega del pedido ' + idPedido + ' se cambió para el ' + fechaEntrega);
    setMensajeError('');
    setIdPedido('');
    setFechaEntrega('');
  }

  async function actualizarEstado(codigo) {
    if (!esPersonalOperativo) return;

    const objetivo = envios.find((item) => item.codigo === codigo);
    if (!objetivo) return;

    const actual = ESTADOS.indexOf(objetivo.estado);
    const siguienteEstado =
      actual >= 0 && actual < ESTADOS.length - 1 ? ESTADOS[actual + 1] : ESTADOS[1];

    const actualizado = { ...objetivo, estado: siguienteEstado };

    try {
      await crearEnvio({
        boletaId: objetivo.boletaId,
        codigo: objetivo.codigo,
        direccion: objetivo.direccion,
        comuna: objetivo.comuna,
        fechaEntrega: objetivo.fechaEntrega,
        estado: siguienteEstado,
      });
    } catch {}

    setEnvios(envios.map((item) => (item.codigo === codigo ? actualizado : item)));
    setTodosLosEnvios(todosLosEnvios.map((item) => (item.codigo === codigo ? actualizado : item)));
    setNotificacion('El pedido ' + codigo + ' ahora está: ' + siguienteEstado);
  }

  async function consultarEstado() {
    const termino = buscarCodigo.trim().toUpperCase();
    if (!termino) {
      setResultado(null);
      setMensajeError('Código de envío no encontrado');
      return;
    }

    let fuente = todosLosEnvios;
    if (fuente.length === 0) {
      try {
        const resp = await getEnvios();
        if (Array.isArray(resp)) {
          fuente = resp.map((e, i) => normalizarEnvio(e, i));
          setTodosLosEnvios(fuente);
        }
      } catch {}
    }

    const encontrado = fuente.find(
      (e) =>
        String(e.codigo).toUpperCase() === termino ||
        String(e.id) === termino ||
        `BOL-${e.id}` === termino
    );

    if (encontrado) {
      setResultado(encontrado);
      setMensajeError('');
    } else {
      setResultado(null);
      setMensajeError('Código de envío no encontrado');
    }
  }

  return (
    <div className={`d-flex flex-column min-vh-100 ${estilos.pagina}`}>
      <App_navbar />

      <Container as="main" className="my-5 flex-grow-1">
        <h2 className={`mb-4 fw-bold ${estilos.titulo}`}>
          Gestión y Seguimiento de Envíos
        </h2>

        {notificacion && (
          <Alert variant="success" dismissible onClose={() => setNotificacion('')}>
            {notificacion}
          </Alert>
        )}

        <Row className="g-4">
          <Col md={6}>
            <Card className={`p-4 border-0 rounded-3 h-100 ${estilos.tarjeta}`}>
              <h4 className={`mb-3 ${estilos.titulo}`}>Cambiar Fecha de Entrega</h4>
              {usuario ? (
                <Form onSubmit={cambiarFecha}>
                  <Form.Group className="mb-3" controlId="idPedido">
                    <Form.Label>Pedido</Form.Label>
                    <Form.Select value={idPedido} onChange={(e) => setIdPedido(e.target.value)}>
                      <option value="">Selecciona un pedido</option>
                      {envios.filter((item) => item.estado !== 'Entregado').map((item) => (
                        <option key={item.codigo} value={item.codigo}>{item.codigo}</option>
                      ))}
                    </Form.Select>
                  </Form.Group>

                  <Form.Group className="mb-3" controlId="fechaEntrega">
                    <Form.Label>Nueva Fecha Preferida de Entrega</Form.Label>
                    <Form.Control
                      type="date"
                      value={fechaEntrega}
                      onChange={(e) => setFechaEntrega(e.target.value)}
                    />
                  </Form.Group>

                  <Button type="submit" className={`w-100 fw-bold ${estilos.btnPrimario}`}>
                    Guardar Fecha
                  </Button>
                </Form>
              ) : (
                <p>
                  <Link to="/login">Inicia sesión</Link> para ver y modificar tus envíos.
                </p>
              )}
            </Card>
          </Col>

          <Col md={6}>
            <Card className={`p-4 border-0 rounded-3 h-100 ${estilos.tarjeta}`}>
              <h4 className={`mb-3 ${estilos.titulo}`}>Consulta de Seguimiento</h4>

              <div className="input-group my-3">
                <input
                  type="text"
                  className="form-control"
                  placeholder="Ingrese Código de Envío (ej: PED-1003)"
                  value={buscarCodigo}
                  onChange={(e) => setBuscarCodigo(e.target.value)}
                />
                <Button variant="outline-secondary" onClick={consultarEstado}>
                  Buscar
                </Button>
              </div>

              {mensajeError && (
                <Alert variant="danger" dismissible onClose={() => setMensajeError('')}>
                  {mensajeError}
                </Alert>
              )}

              {resultado && (
                <Alert variant="info" className="mb-0">
                  <p className="mb-1">
                    <strong>Pedido:</strong> <span>{resultado.codigo}</span>
                  </p>
                  <p className="mb-1">
                    <strong>Estado:</strong>{' '}
                    <span className={`text-uppercase ${estilos.estadoSeguimiento}`}>
                      {resultado.estado}
                    </span>
                  </p>
                  <p className="mb-0">
                    <strong>Fecha Programada:</strong> <span>{resultado.fechaEntrega}</span>
                  </p>
                </Alert>
              )}
            </Card>
          </Col>
        </Row>

        {usuario && (
          <Row className="mt-4">
            <Col xs={12}>
              <Card className={`p-4 border-0 rounded-3 ${estilos.tarjeta}`}>
                <h4 className={`mb-3 ${estilos.titulo}`}>
                  {esPersonalOperativo ? 'Todos los Envíos' : 'Mis Envíos'}
                </h4>
                {cargando ? (
                  <p className="mb-0">Cargando envíos...</p>
                ) : (
                  <>
                    <Table striped responsive className="align-middle mt-2">
                      <thead>
                        <tr>
                          <th>Código</th>
                          <th>Dirección</th>
                          <th>Fecha Entrega</th>
                          <th>Estado</th>
                          {esPersonalOperativo && <th>Acción</th>}
                        </tr>
                      </thead>
                      <tbody>
                        {envios.map((item) => (
                          <tr key={item.codigo}>
                            <td>{item.codigo}</td>
                            <td>
                              {item.direccion}
                              {item.comuna ? `, ${item.comuna}` : ''}
                            </td>
                            <td>{item.fechaEntrega}</td>
                            <td>
                              <Badge bg="warning" text="dark">{item.estado}</Badge>
                            </td>
                            {esPersonalOperativo && (
                              <td>
                                <Button
                                  size="sm"
                                  variant="success"
                                  disabled={item.estado === 'Entregado'}
                                  onClick={() => actualizarEstado(item.codigo)}
                                >
                                  Avanzar Estado
                                </Button>
                              </td>
                            )}
                          </tr>
                        ))}
                      </tbody>
                    </Table>
                    {envios.length === 0 && <p className="mb-0">Todavía no tienes envíos.</p>}
                  </>
                )}
              </Card>
            </Col>
          </Row>
        )}
      </Container>

      <Footer />
    </div>
  );
}

export default Envios;