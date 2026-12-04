import { Navigate } from "react-router-dom";
import { estaAutenticado, tieneRol } from "../../auth/auth";

export default function RutaProtegida({ children, rolesPermitidos }) {
  if (!estaAutenticado()) {
    return <Navigate to="/login" replace />;
  }

  if (rolesPermitidos && !tieneRol(rolesPermitidos)) {
    return <Navigate to="/" replace />;
  }

  return children;
}