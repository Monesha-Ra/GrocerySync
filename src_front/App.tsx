import React from 'react';
import logo from './logo.svg';
import './App.css';
import { Navigate, Routes } from 'react-router-dom';
import { UserRole } from './types/AuthTypes';
import { LocalStorage } from './utils/localStorage';
import 'bootstrap-icons/font/bootstrap-icons.css';

import Home from './Pages/User/Home';
function App() {
  const user_role = LocalStorage.getUserRole();
  if(user_role === UserRole.ADMIN) return <Navigate to={"/inventory"} />
 return <Home/>
 
}

export default App;
