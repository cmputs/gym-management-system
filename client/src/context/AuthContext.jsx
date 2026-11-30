import { createContext, useContext, useState } from 'react';
import { setAuthCredentials } from '../api/gymApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null); // { id, fullName, email, role }

  const login = (userData, password) => {
    setAuthCredentials(userData.email, password);
    setUser(userData);
  };

  const logout = () => {
    setAuthCredentials(null, null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);