import React, { useState } from 'react';
import api from '../api';
import { useNavigate } from 'react-router-dom';

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const response = await api.post('/api/auth/login', { email, contraseña: password });
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('usuario', JSON.stringify(response.data.usuario));
      if (response.data.usuario.rol === 'ADMIN') {
        navigate('/admin');
      } else {
        navigate('/reclamos');
      }
    } catch (err) {
      const errorMessage = err.response?.data?.error || 'Credenciales inválidas';
      setError(errorMessage);
    }
  };

  return (
    <div className="container mt-5 fade-in">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <div className="modern-card p-4">
            <h2 className="text-center mb-4" style={{background: 'var(--gradient-primary)', '-webkit-background-clip': 'text', '-webkit-text-fill-color': 'transparent', 'background-clip': 'text'}}>Iniciar Sesión</h2>
            {error && <div className="modern-alert modern-alert-danger">{error}</div>}
            <form onSubmit={handleSubmit}>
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
              <button type="submit" className="modern-btn-primary w-100">Iniciar Sesión</button>
            </form>
            <p className="mt-3 text-center">
              ¿No tienes cuenta? <a href="/register" style={{color: 'var(--accent-color)'}}>Regístrate aquí</a>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;