const API_URL = import.meta.env.VITE_API_URL;

export async function apiFetch(endpoint, options = {}) {
  const token = localStorage.getItem("token");

  const headers = {
    "Content-Type": "application/json",
    ...(token && { Authorization: `Bearer ${token}` }),
    ...options.headers,
  };

  const response = await fetch(`${API_URL}${endpoint}`, {
    ...options,
    headers,
  });

  const esAutenticacion = endpoint.startsWith("/auth/");

  if ((response.status === 401 || response.status === 403) && !esAutenticacion) {
    throw new Error("No autorizado o sesión expirada");
  }

  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}));
    throw new Error(errorData.message || "Error en la petición al servidor");
  }

  if (response.status === 204) return null;
  return response.json();
}