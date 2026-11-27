import { useEffect, useState } from 'react';
import Container from 'react-bootstrap/Container';
import Nav from 'react-bootstrap/Nav';
import Table from 'react-bootstrap/Table';
import Button from 'react-bootstrap/Button';
import Modal from 'react-bootstrap/Modal';
import Form from 'react-bootstrap/Form';
import Badge from 'react-bootstrap/Badge';
import Alert from 'react-bootstrap/Alert';
import Row from 'react-bootstrap/Row';
import Col from 'react-bootstrap/Col';
import Card from 'react-bootstrap/Card';
import App_navbar from '../../components/navbar/navbar';
import Footer from '../../components/footer/footer';
import { getUsuarioActual } from '../../auth/auth';
import {
  getProductos,
  crearProducto,
  actualizarProducto,
  eliminarProducto,
  getCategorias,
  crearCategoria,
  getBoletas,
  getBoletaDetalle,
  getUsuarios,
} from '../../api/pasteleriaApi';
import estilos from './dashboard.module.css';

function Dashboard() {
  const usuario = getUsuarioActual();
  const esAdmin = usuario?.rol?.toUpperCase() === 'ADMIN';

  const [tabActiva, setTabActiva] = useState('productos');
  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [boletas, setBoletas] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [error, setError] = useState('');

  const [showModalProd, setShowModalProd] = useState(false);
  const [prodEditando, setProdEditando] = useState(null);
  const [formProd, setFormProd] = useState({
    nombre: '',
    descripcion: '',
    precio: '',
    stock: '',
    imagen: '',
    categoriaId: '',
  });

  const [nuevaCat, setNuevaCat] = useState('');
  const [boletaSeleccionada, setBoletaSeleccionada] = useState(null);

  useEffect(() => {
    cargarDatos();
  }, []);

  async function cargarDatos() {
    setError('');
    try {
      const [prodsData, catsData, boletasData] = await Promise.all([
        getProductos(),
        getCategorias(),
        getBoletas(),
      ]);
      setProductos(prodsData || []);
      setCategorias(catsData || []);
      setBoletas(boletasData || []);

      if (esAdmin) {
        const usersData = await getUsuarios();
        setUsuarios(usersData || []);
      }
    } catch (err) {
      setError(err.message);
    }
  }

  function abrirModalNuevoProducto() {
    setProdEditando(null);
    setFormProd({
      nombre: '',
      descripcion: '',
      precio: '',
      stock: '',
      imagen: '',
      categoriaId: categorias[0]?.id || '',
    });
    setShowModalProd(true);
  }

  function abrirModalEditarProducto(prod) {
    setProdEditando(prod);
    setFormProd({
      nombre: prod.nombre,
      descripcion: prod.descripcion || '',
      precio: prod.precio,
      stock: prod.stock,
      imagen: prod.imagen || '',
      categoriaId: prod.categoria?.id || prod.categoriaId || '',
    });
    setShowModalProd(true);
  }

  async function handleGuardarProducto(e) {
    e.preventDefault();
    try {
      const payload = {
        ...formProd,
        precio: Number(formProd.precio),
        stock: Number(formProd.stock),
        categoria: { id: Number(formProd.categoriaId) },
      };

      if (prodEditando) {
        await actualizarProducto(prodEditando.id, payload);
      } else {
        await crearProducto(payload);
      }
      setShowModalProd(false);
      cargarDatos();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleEliminarProducto(id) {
    if (!window.confirm('¿Seguro que deseas eliminar este producto?')) return;
    try {
      await eliminarProducto(id);
      cargarDatos();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleCrearCategoria(e) {
    e.preventDefault();
    if (!nuevaCat.trim()) return;
    try {
      await crearCategoria({ nombre: nuevaCat });
      setNuevaCat('');
      cargarDatos();
    } catch (err) {
      setError(err.message);
    }
  }

  async function verDetalleBoleta(id) {
    try {
      const detalle = await getBoletaDetalle(id);
      setBoletaSeleccionada(detalle);
    } catch (err) {
      setError(err.message);
    }
  }

  const totalVentas = boletas.reduce((acc, b) => acc + (b.total || 0), 0);

  return (
    <>
      <App_navbar />

      <main className="flex-grow-1">
        <Container className="py-4">
          <div className={`d-flex justify-content-between align-items-center mb-4 ${estilos.panelHeader}`}>
            <div>
              <h2 className="fw-bold mb-1">Panel de Gestión — Pastelería Mil Sabores</h2>
              <p className="text-muted mb-0">
                Conectado como: <strong>{usuario?.nombre || usuario?.email}</strong> ({usuario?.rol})
              </p>
            </div>
          </div>

          {error && <Alert variant="danger">{error}</Alert>}

          {esAdmin && (
            <Row className="mb-4 g-3">
              <Col md={3}>
                <Card className={`h-100 shadow-sm ${estilos.kpiCard}`}>
                  <Card.Body>
                    <Card.Title className="text-muted fs-6">Productos</Card.Title>
                    <h3 className="fw-bold mb-0">{productos.length}</h3>
                  </Card.Body>
                </Card>
              </Col>
              <Col md={3}>
                <Card className={`h-100 shadow-sm ${estilos.kpiCard}`}>
                  <Card.Body>
                    <Card.Title className="text-muted fs-6">Boletas Emitidas</Card.Title>
                    <h3 className="fw-bold mb-0">{boletas.length}</h3>
                  </Card.Body>
                </Card>
              </Col>
              <Col md={3}>
                <Card className={`h-100 shadow-sm ${estilos.kpiCard}`}>
                  <Card.Body>
                    <Card.Title className="text-muted fs-6">Ingresos Totales</Card.Title>
                    <h3 className="fw-bold mb-0">${totalVentas.toLocaleString('es-CL')}</h3>
                  </Card.Body>
                </Card>
              </Col>
              <Col md={3}>
                <Card className={`h-100 shadow-sm ${estilos.kpiCard}`}>
                  <Card.Body>
                    <Card.Title className="text-muted fs-6">Usuarios</Card.Title>
                    <h3 className="fw-bold mb-0">{usuarios.length}</h3>
                  </Card.Body>
                </Card>
              </Col>
            </Row>
          )}

          <Nav variant="tabs" activeKey={tabActiva} onSelect={(k) => setTabActiva(k)} className="mb-3">
            <Nav.Item>
              <Nav.Link eventKey="productos">Productos</Nav.Link>
            </Nav.Item>
            <Nav.Item>
              <Nav.Link eventKey="boletas">Órdenes / Boletas</Nav.Link>
            </Nav.Item>
            {esAdmin && (
              <>
                <Nav.Item>
                  <Nav.Link eventKey="categorias">Categorías</Nav.Link>
                </Nav.Item>
                <Nav.Item>
                  <Nav.Link eventKey="usuarios">Usuarios</Nav.Link>
                </Nav.Item>
              </>
            )}
          </Nav>

          {tabActiva === 'productos' && (
            <div>
              {esAdmin && (
                <div className="mb-3 d-flex justify-content-end">
                  <Button variant="primary" onClick={abrirModalNuevoProducto}>
                    + Nuevo Producto
                  </Button>
                </div>
              )}
              <Table striped bordered hover responsive className={estilos.tablaCompacta}>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Nombre</th>
                    <th>Categoría</th>
                    <th>Precio</th>
                    <th>Stock</th>
                    {esAdmin && <th>Acciones</th>}
                  </tr>
                </thead>
                <tbody>
                  {productos.map((p) => (
                    <tr key={p.id}>
                      <td>{p.id}</td>
                      <td>{p.nombre}</td>
                      <td>{p.categoria?.nombre || 'Sin categoría'}</td>
                      <td>${Number(p.precio).toLocaleString('es-CL')}</td>
                      <td>
                        <Badge bg={p.stock > 5 ? 'success' : 'warning'}>{p.stock}</Badge>
                      </td>
                      {esAdmin && (
                        <td>
                          <Button
                            size="sm"
                            variant="outline-secondary"
                            className="me-2"
                            onClick={() => abrirModalEditarProducto(p)}
                          >
                            Editar
                          </Button>
                          <Button
                            size="sm"
                            variant="outline-danger"
                            onClick={() => handleEliminarProducto(p.id)}
                          >
                            Eliminar
                          </Button>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </Table>
            </div>
          )}

          {tabActiva === 'boletas' && (
            <div>
              <Table striped bordered hover responsive className={estilos.tablaCompacta}>
                <thead>
                  <tr>
                    <th>N° Boleta</th>
                    <th>Fecha</th>
                    <th>Cliente</th>
                    <th>Total</th>
                    <th>Detalle</th>
                  </tr>
                </thead>
                <tbody>
                  {boletas.map((b) => (
                    <tr key={b.id}>
                      <td>#{b.id}</td>
                      <td>{b.fecha ? new Date(b.fecha).toLocaleDateString('es-CL') : '-'}</td>
                      <td>{b.usuario?.nombre || b.usuario?.email || 'Cliente'}</td>
                      <td>${Number(b.total).toLocaleString('es-CL')}</td>
                      <td>
                        <Button size="sm" variant="info" onClick={() => verDetalleBoleta(b.id)}>
                          Ver Detalle
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            </div>
          )}

          {esAdmin && tabActiva === 'categorias' && (
            <div>
              <Form onSubmit={handleCrearCategoria} className="d-flex gap-2 mb-3" style={{ maxWidth: '400px' }}>
                <Form.Control
                  type="text"
                  placeholder="Nueva categoría..."
                  value={nuevaCat}
                  onChange={(e) => setNuevaCat(e.target.value)}
                />
                <Button type="submit" variant="success">Agregar</Button>
              </Form>
              <Table striped bordered hover className={estilos.tablaCompacta} style={{ maxWidth: '500px' }}>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Nombre Categoría</th>
                  </tr>
                </thead>
                <tbody>
                  {categorias.map((c) => (
                    <tr key={c.id}>
                      <td>{c.id}</td>
                      <td>{c.nombre}</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            </div>
          )}

          {esAdmin && tabActiva === 'usuarios' && (
            <Table striped bordered hover responsive className={estilos.tablaCompacta}>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nombre</th>
                  <th>Email</th>
                  <th>Rol</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map((u) => (
                  <tr key={u.id}>
                    <td>{u.id}</td>
                    <td>{u.nombre}</td>
                    <td>{u.email}</td>
                    <td><Badge bg="dark">{u.rol}</Badge></td>
                  </tr>
                ))}
              </tbody>
            </Table>
          )}

          <Modal show={showModalProd} onHide={() => setShowModalProd(false)}>
            <Form onSubmit={handleGuardarProducto}>
              <Modal.Header closeButton>
                <Modal.Title>{prodEditando ? 'Editar Producto' : 'Nuevo Producto'}</Modal.Title>
              </Modal.Header>
              <Modal.Body>
                <Form.Group className="mb-2">
                  <Form.Label>Nombre</Form.Label>
                  <Form.Control
                    required
                    value={formProd.nombre}
                    onChange={(e) => setFormProd({ ...formProd, nombre: e.target.value })}
                  />
                </Form.Group>
                <Form.Group className="mb-2">
                  <Form.Label>Categoría</Form.Label>
                  <Form.Select
                    required
                    value={formProd.categoriaId}
                    onChange={(e) => setFormProd({ ...formProd, categoriaId: e.target.value })}
                  >
                    <option value="">Seleccione...</option>
                    {categorias.map((c) => (
                      <option key={c.id} value={c.id}>{c.nombre}</option>
                    ))}
                  </Form.Select>
                </Form.Group>
                <Row>
                  <Col>
                    <Form.Group className="mb-2">
                      <Form.Label>Precio</Form.Label>
                      <Form.Control
                        type="number"
                        required
                        value={formProd.precio}
                        onChange={(e) => setFormProd({ ...formProd, precio: e.target.value })}
                      />
                    </Form.Group>
                  </Col>
                  <Col>
                    <Form.Group className="mb-2">
                      <Form.Label>Stock</Form.Label>
                      <Form.Control
                        type="number"
                        required
                        value={formProd.stock}
                        onChange={(e) => setFormProd({ ...formProd, stock: e.target.value })}
                      />
                    </Form.Group>
                  </Col>
                </Row>
                <Form.Group className="mb-2">
                  <Form.Label>Descripción</Form.Label>
                  <Form.Control
                    as="textarea"
                    rows={2}
                    value={formProd.descripcion}
                    onChange={(e) => setFormProd({ ...formProd, descripcion: e.target.value })}
                  />
                </Form.Group>
              </Modal.Body>
              <Modal.Footer>
                <Button variant="secondary" onClick={() => setShowModalProd(false)}>Cancelar</Button>
                <Button variant="primary" type="submit">Guardar</Button>
              </Modal.Footer>
            </Form>
          </Modal>

          <Modal show={Boolean(boletaSeleccionada)} onHide={() => setBoletaSeleccionada(null)}>
            <Modal.Header closeButton>
              <Modal.Title>Detalle Boleta #{boletaSeleccionada?.id}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
              <Table size="sm" bordered>
                <thead>
                  <tr>
                    <th>Producto</th>
                    <th>Cant.</th>
                    <th>Subtotal</th>
                  </tr>
                </thead>
                <tbody>
                  {(boletaSeleccionada?.detalles || []).map((d, idx) => (
                    <tr key={idx}>
                      <td>{d.producto?.nombre || 'Producto'}</td>
                      <td>{d.cantidad}</td>
                      <td>${Number(d.subtotal || d.precioUnitario * d.cantidad).toLocaleString('es-CL')}</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
              <h5 className="fw-bold mb-0">
                Total: ${Number(boletaSeleccionada?.total || 0).toLocaleString('es-CL')}
              </h5>
            </Modal.Body>
          </Modal>
        </Container>
      </main>

      <Footer />
    </>
  );
}

export default Dashboard;