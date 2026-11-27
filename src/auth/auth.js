export function guardarSesion(token, usuario) {
  localStorage.setItem("token", token);
  localStorage.setItem("usuario", JSON.stringify(usuario));
}

export function cerrarSesion() {
  localStorage.removeItem("token");
  localStorage.removeItem("usuario");
}

export function getToken() {
  return localStorage.getItem("token");
}

export function getUsuarioActual() {
  const data = localStorage.getItem("usuario");
  return data ? JSON.parse(data) : null;
}

export function estaAutenticado() {
  return Boolean(getToken());
}

export function tieneRol(rolesPermitidos = []) {
  const usuario = getUsuarioActual();
  if (!usuario || !usuario.rol) return false;
  return rolesPermitidos.includes(usuario.rol.toUpperCase());
}