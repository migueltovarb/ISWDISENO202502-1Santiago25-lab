import React, { useState, useEffect } from 'react';
import api from '../api';
import { useNavigate } from 'react-router-dom';

const AdminPanel = () => {
  const [reclamos, setReclamos] = useState([]);
  const [estadisticas, setEstadisticas] = useState({});
  const [usuarios, setUsuarios] = useState([]);
  const [activeTab, setActiveTab] = useState('reclamos');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    navigate('/login');
  };

  useEffect(() => {
    if (activeTab === 'reclamos') {
      fetchReclamos();
    } else if (activeTab === 'estadisticas') {
      fetchEstadisticas();
    } else if (activeTab === 'usuarios') {
      fetchUsuarios();
    }
  }, [activeTab]);

  const fetchReclamos = async () => {
    try {
      const response = await api.get('/api/admin/reclamos');
      setReclamos(response.data);
    } catch (err) {
      setError('Error al cargar reclamos');
    }
  };

  const fetchEstadisticas = async () => {
    try {
      const response = await api.get('/api/admin/estadisticas');
      setEstadisticas(response.data);
    } catch (err) {
      setError('Error al cargar estadísticas');
    }
  };

  const fetchUsuarios = async () => {
    try {
      const response = await api.get('/api/admin/usuarios');
      setUsuarios(response.data);
    } catch (err) {
      setError('Error al cargar usuarios');
    }
  };

  const handleEstadoChange = async (id, nuevoEstado) => {
    try {
      await api.put(`/api/admin/reclamos/${id}/estado`, { estado: nuevoEstado });
      setReclamos(reclamos.map(r => r.id === id ? { ...r, estado: nuevoEstado } : r));
    } catch (err) {
      setError('Error al cambiar estado');
    }
  };

  return (
    <div className="container mt-5 fade-in">
      <div className="modern-card p-4 mb-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2 style={{background: 'var(--gradient-primary)', '-webkit-background-clip': 'text', '-webkit-text-fill-color': 'transparent', 'background-clip': 'text'}}>Panel de Administración</h2>
          <button onClick={handleLogout} className="modern-btn-secondary">Cerrar Sesión</button>
        </div>
        {error && <div className="modern-alert modern-alert-danger">{error}</div>}

        <div className="modern-nav-tabs">
          <button className={`modern-nav-tab ${activeTab === 'reclamos' ? 'active' : ''}`} onClick={() => setActiveTab('reclamos')}>Reclamos</button>
          <button className={`modern-nav-tab ${activeTab === 'estadisticas' ? 'active' : ''}`} onClick={() => setActiveTab('estadisticas')}>Estadísticas</button>
          <button className={`modern-nav-tab ${activeTab === 'usuarios' ? 'active' : ''}`} onClick={() => setActiveTab('usuarios')}>Usuarios</button>
        </div>

        {activeTab === 'reclamos' && (
          <div className="mt-4">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Título</th>
                  <th>Descripción</th>
                  <th>Usuario</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {reclamos.map(reclamo => (
                  <tr key={reclamo.id}>
                    <td>{reclamo.id}</td>
                    <td>{reclamo.titulo}</td>
                    <td>{reclamo.descripcion}</td>
                    <td>{reclamo.usuario?.email}</td>
                    <td>{reclamo.estado}</td>
                    <td>
                      <select
                        className="modern-input"
                        value={reclamo.estado}
                        onChange={(e) => handleEstadoChange(reclamo.id, e.target.value)}
                        style={{background: 'rgba(30, 41, 59, 0.8)', color: 'var(--text-light)', border: '2px solid rgba(99, 102, 241, 0.2)'}}
                      >
                        <option value="PENDIENTE">Pendiente</option>
                        <option value="EN_PROCESO">En Proceso</option>
                        <option value="RESUELTO">Resuelto</option>
                        <option value="CANCELADO">Cancelado</option>
                      </select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {activeTab === 'estadisticas' && (
          <div className="stats-grid">
            <div className="stat-card">
              <h3>{estadisticas.totalReclamos || 0}</h3>
              <p>Total Reclamos</p>
            </div>
            <div className="stat-card">
              <h3>{estadisticas.reclamosUltimoMes || 0}</h3>
              <p>Reclamos Último Mes</p>
            </div>
            <div className="stat-card">
              <h3>{estadisticas.tiempoPromedioResolucionHoras ? estadisticas.tiempoPromedioResolucionHoras.toFixed(1) : 0}</h3>
              <p>Horas Promedio Resolución</p>
            </div>
          </div>
        )}

        {activeTab === 'usuarios' && (
          <div className="mt-4">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nombre</th>
                  <th>Email</th>
                  <th>Rol</th>
                  <th>Fecha Creación</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map(usuario => (
                  <tr key={usuario.id}>
                    <td>{usuario.id}</td>
                    <td>{usuario.nombre}</td>
                    <td>{usuario.email}</td>
                    <td>{usuario.rol}</td>
                    <td>{usuario.fechaCreacion}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminPanel;