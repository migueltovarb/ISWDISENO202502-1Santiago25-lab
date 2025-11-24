import React, { useState, useEffect } from 'react';
import api from '../api';
import { Link, useNavigate } from 'react-router-dom';

const ReclamoList = () => {
  const [reclamos, setReclamos] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    navigate('/login');
  };

  const handleCancelar = async (id) => {
    if (window.confirm('¿Estás seguro de que quieres cancelar este reclamo?')) {
      try {
        await api.delete(`/api/reclamos/${id}`);
        setReclamos(reclamos.filter(r => r.id !== id));
      } catch (err) {
        setError('Error al cancelar reclamo');
      }
    }
  };

  useEffect(() => {
    const fetchReclamos = async () => {
      try {
        const response = await api.get('/api/reclamos');
        setReclamos(response.data);
      } catch (err) {
        setError('Error al cargar reclamos');
      }
    };
    fetchReclamos();
  }, []);

  return (
    <div className="container mt-5 fade-in">
      <div className="modern-card p-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2 style={{background: 'var(--gradient-primary)', '-webkit-background-clip': 'text', '-webkit-text-fill-color': 'transparent', 'background-clip': 'text'}}>Mis Reclamos</h2>
          <button onClick={handleLogout} className="modern-btn-secondary">Cerrar Sesión</button>
        </div>
        {error && <div className="modern-alert modern-alert-danger">{error}</div>}
        <Link to="/reclamos/nuevo" className="modern-btn-primary mb-4 d-inline-block">Nuevo Reclamo</Link>
        <div className="table-responsive">
          <table className="modern-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Título</th>
                <th>Descripción</th>
                <th>Estado</th>
                <th>Fecha</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {reclamos.map(reclamo => (
                <tr key={reclamo.id}>
                  <td>{reclamo.id}</td>
                  <td>{reclamo.titulo}</td>
                  <td>{reclamo.descripcion}</td>
                  <td>
                    <span style={{
                      padding: '4px 12px',
                      borderRadius: '20px',
                      fontSize: '12px',
                      fontWeight: 'bold',
                      background: reclamo.estado === 'PENDIENTE' ? 'rgba(245, 158, 11, 0.2)' :
                                 reclamo.estado === 'EN_PROCESO' ? 'rgba(59, 130, 246, 0.2)' :
                                 reclamo.estado === 'RESUELTO' ? 'rgba(16, 185, 129, 0.2)' : 'rgba(239, 68, 68, 0.2)',
                      color: reclamo.estado === 'PENDIENTE' ? '#f59e0b' :
                             reclamo.estado === 'EN_PROCESO' ? '#3b82f6' :
                             reclamo.estado === 'RESUELTO' ? '#10b981' : '#ef4444'
                    }}>
                      {reclamo.estado}
                    </span>
                  </td>
                  <td>{new Date(reclamo.fechaCreacion).toLocaleDateString()}</td>
                  <td>
                    {reclamo.estado === 'PENDIENTE' && (
                      <div className="d-flex gap-2">
                        <Link to={`/reclamos/${reclamo.id}/editar`} className="modern-btn-secondary" style={{padding: '6px 12px', fontSize: '14px'}}>Editar</Link>
                        <button onClick={() => handleCancelar(reclamo.id)} className="modern-btn-primary" style={{padding: '6px 12px', fontSize: '14px', background: 'linear-gradient(135deg, #dc2626, #ef4444)'}}>Cancelar</button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default ReclamoList;