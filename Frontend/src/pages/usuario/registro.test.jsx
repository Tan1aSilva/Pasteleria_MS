import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import Registro from './registro';
import { registroRequest } from '../../api/pasteleriaApi';

const mockNavigate = vi.fn();

vi.mock('react-router-dom', async () => {
  const original = await vi.importActual('react-router-dom');
  return { ...original, useNavigate: () => mockNavigate };
});

vi.mock('../../api/pasteleriaApi', () => ({
  registroRequest: vi.fn(),
}));

const renderRegistro = () => {
  render(
    <MemoryRouter>
      <Registro />
    </MemoryRouter>
  );
};

const llenarFormulario = (correo, claveConfirmada) => {
  fireEvent.change(screen.getByLabelText('Nombre Completo'), { target: { value: 'Ana Perez' } });
  fireEvent.change(screen.getByLabelText('Correo Electrónico'), { target: { value: correo } });
  fireEvent.change(screen.getByLabelText('Fecha de Nacimiento'), { target: { value: '1995-04-15' } });
  fireEvent.change(screen.getByLabelText('Contraseña'), { target: { value: 'secreta' } });
  fireEvent.change(screen.getByLabelText('Confirmar Contraseña'), { target: { value: claveConfirmada } });
};

describe('Pruebas unitarias para la pagina de Registro en Pasteleria_MS', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('Registra al usuario con el codigo FELICES50 y lo lleva al perfil', async () => {
    registroRequest.mockResolvedValue({
      token: 'token-jwt-prueba',
      usuario: { id: 10, nombre: 'Ana Perez', email: 'ana@gmail.com', codigo: 'FELICES50', rol: 'CLIENTE' },
    });

    renderRegistro();
    llenarFormulario('ana@gmail.com', 'secreta');
    fireEvent.change(screen.getByLabelText('Código Promocional (opcional)'), { target: { value: 'felices50' } });
    fireEvent.click(screen.getAllByText('Crear Cuenta')[1]);

    await waitFor(() => {
      expect(registroRequest).toHaveBeenCalledWith(
        expect.objectContaining({
          email: 'ana@gmail.com',
          codigo: 'FELICES50',
        })
      );
      const usuarioGuardado = JSON.parse(localStorage.getItem('usuario'));
      expect(usuarioGuardado.email).toBe('ana@gmail.com');
      expect(usuarioGuardado.codigo).toBe('FELICES50');
      expect(mockNavigate).toHaveBeenCalledWith('/perfil');
    });
  });
});