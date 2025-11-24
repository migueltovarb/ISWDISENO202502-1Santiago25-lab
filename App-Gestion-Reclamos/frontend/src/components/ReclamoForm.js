import React, { useState, useEffect } from 'react';
import api from '../api';
import { useNavigate, useParams } from 'react-router-dom';

const ReclamoForm = () => {
  const [titulo, setTitulo] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [categoria, setCategoria] = useState('General');
  const [archivos, setArchivos] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const navigate = useNavigate();
  const { id } = useParams();

  useEffect(() => {
    if (id) {
      const fetchReclamo = async () => {
        try {
          const response = await api.get(`/api/reclamos/${id}`);
          setTitulo(response.data.titulo);
          setDescripcion(response.data.descripcion);
          setCategoria(response.data.categoria);
        } catch (err) {
          setError('Error al cargar reclamo');
        }
      };
      fetchReclamo();
    }
  }, [id]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const formData = new FormData();
      formData.append('titulo', titulo);
      formData.append('descripcion', descripcion);
      formData.append('categoria', categoria);

      // Agregar archivos
      for (let i = 0; i < archivos.length; i++) {
        formData.append('archivos', archivos[i]);
      }

      const config = {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      };

      if (id) {
        await api.put(`/api/reclamos/${id}`, formData, config);
        setSuccess('Reclamo actualizado');
      } else {
        await api.post('/api/reclamos', formData, config);
        setSuccess('Reclamo creado');
      }
      setTimeout(() => navigate('/reclamos'), 2000);
    } catch (err) {
      setError('Error al guardar reclamo');
    }
  };

  return (
    <div className="container mt-5 fade-in">
      <div className="row justify-content-center">
        <div className="col-md-8">
          <div className="modern-card p-4">
            <h2 className="text-center mb-4" style={{background: 'var(--gradient-primary)', '-webkit-background-clip': 'text', '-webkit-text-fill-color': 'transparent', 'background-clip': 'text'}}>
              {id ? 'Editar Reclamo' : 'Nuevo Reclamo'}
            </h2>
            {error && <div className="modern-alert modern-alert-danger">{error}</div>}
            {success && <div className="modern-alert modern-alert-success">{success}</div>}
            <form onSubmit={handleSubmit}>
              <div className="modern-form-group">
                <label htmlFor="titulo" className="modern-label">Título</label>
                <input
                  type="text"
                  className="modern-input w-100"
                  id="titulo"
                  value={titulo}
                  onChange={(e) => setTitulo(e.target.value)}
                  required
                />
              </div>
              <div className="modern-form-group">
                <label htmlFor="categoria" className="modern-label">Categoría</label>
                <select
                  className="modern-input w-100"
                  id="categoria"
                  value={categoria}
                  onChange={(e) => setCategoria(e.target.value)}
                  required
                  style={{background: 'rgba(30, 41, 59, 0.8)', color: 'var(--text-light)'}}
                >
                  <option value="General">General</option>
                  <option value="Producto">Producto</option>
                  <option value="Servicio">Servicio</option>
                  <option value="Facturación">Facturación</option>
                  <option value="Técnico">Técnico</option>
                </select>
              </div>
              <div className="modern-form-group">
                <label htmlFor="descripcion" className="modern-label">Descripción</label>
                <textarea
                  className="modern-input w-100"
                  id="descripcion"
                  rows="4"
                  value={descripcion}
                  onChange={(e) => setDescripcion(e.target.value)}
                  required
                  style={{resize: 'vertical', minHeight: '100px'}}
                ></textarea>
              </div>
              <div className="modern-form-group">
                <label htmlFor="archivos" className="modern-label">Adjuntar Archivos (PDF, imágenes)</label>
                <input
                  type="file"
                  className="modern-input w-100"
                  id="archivos"
                  multiple
                  accept=".pdf,.jpg,.jpeg,.png"
                  onChange={(e) => setArchivos(Array.from(e.target.files))}
                  style={{padding: '8px'}}
                />
                <small style={{color: 'var(--text-light)', opacity: 0.7}}>Puedes seleccionar múltiples archivos (máx. 10MB cada uno)</small>
              </div>
              <div className="text-center">
                <button type="submit" className="modern-btn-primary">{id ? 'Actualizar Reclamo' : 'Crear Reclamo'}</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ReclamoForm;