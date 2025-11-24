import React, { useState } from 'react';
import api from '../api';
import { useNavigate } from 'react-router-dom';

const Register = () => {
  const [nombre, setNombre] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [rol, setRol] = useState('CLIENTE');
  const [adminKey, setAdminKey] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = { nombre, email, contraseña: password, rol };
      if (rol === 'ADMIN') {
        data.adminKey = adminKey;
      }
      await api.post('/api/auth/register', data);
      setSuccess('Registro exitoso. Ahora puedes iniciar sesión.');
      setTimeout(() => navigate('/login'), 2000);
    } catch (err) {
      const errorMessage = err.response?.data?.error || 'Error en el registro. Intenta nuevamente.';
      setError(errorMessage);
    }
  };

  return (
    <div className="container mt-5 fade-in">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <div className="modern-card p-4">
            <h2 className="text-center mb-4" style={{background: 'var(--gradient-primary)', '-webkit-background-clip': 'text', '-webkit-text-fill-color': 'transparent', 'background-clip': 'text'}}>Registro</h2>
            {error && <div className="modern-alert modern-alert-danger">{error}</div>}
            {success && <div className="modern-alert modern-alert-success">{success}</div>}
            <form onSubmit={handleSubmit}>
              <div className="modern-form-group">
                <label htmlFor="nombre" className="modern-label">Nombre</label>
                <input
                  type="text"
                  className="modern-input w-100"
                  id="nombre"
                  value={nombre}
                  onChange={(e) => setNombre(e.target.value)}
                  required
                />
              </div>
              <div className="modern-form-group">
                <label htmlFor="email" className="modern-label">Email</label>
                <input
                  type="email"
                  className="modern-input w-100"
                  id="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>
              <div className="modern-form-group">
                <label htmlFor="password" className="modern-label">Contraseña</label>
                <input
                  type="password"
                  className="modern-input w-100"
                  id="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
              <div className="modern-form-group">
                <label htmlFor="rol" className="modern-label">Rol</label>
                <select
                  className="modern-input w-100"
                  id="rol"
                  value={rol}
                  onChange={(e) => setRol(e.target.value)}
                  required
                  style={{background: 'rgba(30, 41, 59, 0.8)', color: 'var(--text-light)'}}
                >
                  <option value="CLIENTE">Cliente</option>
                  <option value="ADMIN">Administrador</option>
                </select>
              </div>
              {rol === 'ADMIN' && (
                <div className="modern-form-group">
                  <label htmlFor="adminKey" className="modern-label">Clave de Administrador</label>
                  <input
                    type="password"
                    className="modern-input w-100"
                    id="adminKey"
                    value={adminKey}
                    onChange={(e) => setAdminKey(e.target.value)}
                    required
                  />
                </div>
              )}
              <button type="submit" className="modern-btn-primary w-100">Registrarse</button>
            </form>
            <p className="mt-3 text-center">
              ¿Ya tienes cuenta? <a href="/login" style={{color: 'var(--accent-color)'}}>Inicia sesión aquí</a>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Register;