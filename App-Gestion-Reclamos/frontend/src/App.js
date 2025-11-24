import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Login from './components/Login';
import Register from './components/Register';
import ReclamoList from './components/ReclamoList';
import ReclamoForm from './components/ReclamoForm';
import AdminPanel from './components/AdminPanel';
import './App.css';

function App() {
  return (
    <Router>
      <div className="App">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/reclamos" element={<ReclamoList />} />
          <Route path="/reclamos/nuevo" element={<ReclamoForm />} />
          <Route path="/reclamos/:id/editar" element={<ReclamoForm />} />
          <Route path="/admin" element={<AdminPanel />} />
          <Route path="/" element={<Login />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
