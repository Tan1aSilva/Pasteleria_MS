import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import Checkout from './checkout';
import { crearBoleta } from '../../api/pasteleriaApi';

vi.mock('../../api/pasteleriaApi', () => ({
  crearBoleta: vi.fn(),
  actualizarUsuario: vi.fn(),
}));

const usuario = { id: 3, nombre: 'Camila Rojas', email: 'camila@gmail.com', fechaNacimiento: '1995-08-20', direccion: '', codigo: 'FELICES50' };
const torta = { idLinea: 'TC001-', id: 'TC001', nombre: 'Torta Cuadrada de Chocolate', precio: 45000, cantidad: 1, mensaje: '' };

const renderCheckout = () => {
  render(
    <MemoryRouter>
      <Checkout />
    </MemoryRouter>
  );
};

function fechaManana() {
  const fecha = new Date();
  fecha.setDate(fecha.getDate() + 2);
  return fecha.getFullYear() + '-' + String(fecha.getMonth() + 1).padStart(2, '0') + '-' + String(fecha.getDate()).padStart(2, '0');
}

describe('Pruebas unitarias para la pagina de Checkout en Pasteleria_MS', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('Crea el pedido con el descuento FELICES50 y vacia el carrito', async () => {
    localStorage.setItem('token', 'token-jwt-prueba');
    localStorage.setItem('usuario', JSON.stringify(usuario));
    localStorage.setItem('milsabores_carrito', JSON.stringify([torta]));
    crearBoleta.mockResolvedValue({
      id: 1001,
      codigo: 'PED-1001',
      total: 43500,
      comuna: 'Ñuñoa',
      fechaEntrega: fechaManana(),
    });

    renderCheckout();

    fireEvent.change(screen.getByLabelText('Dirección'), { target: { value: 'Av. Siempre Viva 123' } });
    fireEvent.change(screen.getByLabelText('Comuna'), { target: { value: 'Ñuñoa' } });
    fireEvent.change(screen.getByLabelText('Fecha de Entrega Preferida'), { target: { value: fechaManana() } });
    fireEvent.click(screen.getByText('Pagar $43.500'));

    await waitFor(() => {
      expect(screen.getByText('¡Gracias por tu compra!')).toBeInTheDocument();
      expect(screen.getByText('PED-1001')).toBeInTheDocument();
      expect(crearBoleta).toHaveBeenCalledWith(
        expect.objectContaining({
          total: 43500,
          comuna: 'Ñuñoa',
        })
      );
      expect(localStorage.getItem('milsabores_carrito')).toBeNull();
    });
  });
});