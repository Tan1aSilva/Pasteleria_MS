import { apiFetch } from "./cliente";

export const loginRequest = (credenciales) =>
  apiFetch("/auth/login", { method: "POST", body: JSON.stringify(credenciales) });

export const registroRequest = (datos) =>
  apiFetch("/auth/registro", { method: "POST", body: JSON.stringify(datos) });

export const getProductos = () => apiFetch("/productos");
export const crearProducto = (producto) =>
  apiFetch("/productos", { method: "POST", body: JSON.stringify(producto) });
export const actualizarProducto = (id, producto) =>
  apiFetch(`/productos/${id}`, { method: "PUT", body: JSON.stringify(producto) });
export const eliminarProducto = (id) =>
  apiFetch(`/productos/${id}`, { method: "DELETE" });

export const getCategorias = () => apiFetch("/categorias");
export const crearCategoria = (categoria) =>
  apiFetch("/categorias", { method: "POST", body: JSON.stringify(categoria) });

export const getBoletas = () => apiFetch("/boletas");
export const getBoletasUsuario = (usuarioId) => apiFetch(`/boletas/usuario/${usuarioId}`);
export const getBoletaDetalle = (id) => apiFetch(`/boletas/${id}`);
export const crearBoleta = (boleta) =>
  apiFetch("/boletas", { method: "POST", body: JSON.stringify(boleta) });

export const getUsuarios = () => apiFetch("/usuarios");
export const actualizarUsuario = (id, datos) =>
  apiFetch(`/usuarios/${id}`, { method: "PUT", body: JSON.stringify(datos) });

export const getEnvios = () => apiFetch("/envios");
export const crearEnvio = (envio) =>
  apiFetch("/envios", { method: "POST", body: JSON.stringify(envio) });