import { apiFetch } from "./cliente";

// Autenticación
export const loginRequest = (credenciales) =>
  apiFetch("/auth/login", { method: "POST", body: JSON.stringify(credenciales) });

export const registroRequest = (datos) =>
  apiFetch("/auth/registro", { method: "POST", body: JSON.stringify(datos) });

// Catálogo de Productos
export const getProductos = () => apiFetch("/productos");
export const crearProducto = (producto) =>
  apiFetch("/productos", { method: "POST", body: JSON.stringify(producto) });
export const actualizarProducto = (id, producto) =>
  apiFetch(`/productos/${id}`, { method: "PUT", body: JSON.stringify(producto) });
export const eliminarProducto = (id) =>
  apiFetch(`/productos/${id}`, { method: "DELETE" });

// Categorías
export const getCategorias = () => apiFetch("/categorias");
export const crearCategoria = (categoria) =>
  apiFetch("/categorias", { method: "POST", body: JSON.stringify(categoria) });

// Boletas y Seguimiento (el backend filtra automáticamente según el rol en el JWT)
export const getBoletas = () => apiFetch("/boletas");
export const getBoletasUsuario = () => apiFetch("/boletas");
export const getBoletaDetalle = (id) => apiFetch(`/boletas/${id}`);
export const getSeguimiento = (codigo) =>
  apiFetch(`/boletas/seguimiento/${encodeURIComponent(codigo)}`);
export const crearBoleta = (boleta) =>
  apiFetch("/boletas", { method: "POST", body: JSON.stringify(boleta) });

// Usuarios y Perfil Propio
export const getUsuarios = () => apiFetch("/usuarios");
export const actualizarUsuario = (id, datos) =>
  apiFetch("/usuarios/perfil", { method: "PUT", body: JSON.stringify(datos) });

// Gestión de Envíos sobre Boletas (sin tabla extra en MySQL)
export const getEnvios = () => apiFetch("/boletas");

export const crearEnvio = async (envio) => {
  const actual = await apiFetch(`/boletas/${envio.boletaId}`);

  if (envio.fechaEntrega && envio.fechaEntrega !== actual.fechaEntrega) {
    await apiFetch(`/boletas/${envio.boletaId}/fecha-entrega`, {
      method: "PATCH",
      body: JSON.stringify({ fechaEntrega: envio.fechaEntrega }),
    });
  }

  if (envio.estado && envio.estado !== actual.estado) {
    await apiFetch(`/boletas/${envio.boletaId}/estado`, {
      method: "PATCH",
      body: JSON.stringify({ estado: envio.estado }),
    });
  }

  return null;
};