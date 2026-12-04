import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import Envios from './envios';
import { getEnvios, crearEnvio, getBoletas } from '../../api/pasteleriaApi';

vi.mock('../../api/pasteleriaApi', () => ({
  getEnvios: vi.fn(),
  crearEnvio: vi.fn(),
  getBoletas: vi.fn(),
  getBoletasUsuario: vi.fn(),
  getSeguimiento: vi.fn(),
}));

const pedido = {
  id: 1001,
  codigo: 'PED-1001',
  usuarioId: 2,
  direccion: 'Calle 1',
  comuna: 'Macul',
  fechaEntrega: '2026-10-20',
  estado: 'Preparando',
  items: [],
  total: 48000,
};

const renderEnvios = () => {
  render(
    <MemoryRouter>
      <Envios/>
    </MemoryRouter>
  );
};

describe('Pruebas unitarias para la pagina de Envios en Pasteleria_MS', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('Avanza el estado del envio y muestra la notificacion', async () => {
    localStorage.setItem('token', 'token-jwt-prueba');
    localStorage.setItem(
      'usuario',
      JSON.stringify({ id: 2, nombre: 'Rosa Martinez', email: 'rosa@gmail.com', rol: 'ADMIN' })
    );
    getEnvios.mockResolvedValue([pedido]);
    getBoletas.mockResolvedValue([]);
    crearEnvio.mockResolvedValue({ ...pedido, estado: 'En Camino' });

    renderEnvios();

    const botonAvanzar = await screen.findByText('Avanzar Estado');
    fireEvent.click(botonAvanzar);

    await waitFor(() => {
      expect(screen.getByText('El pedido PED-1001 ahora está: En Camino')).toBeInTheDocument();
      expect(crearEnvio).toHaveBeenCalledWith(expect.objectContaining({ codigo: 'PED-1001', estado: 'En Camino' }));
    });
  });
});