import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="site-header">
      <nav className="site-nav" aria-label="Main navigation">
        <Link to="/classes" className="brand">
          <span className="brand-mark" aria-hidden="true">G</span>
          <span>Gym<span className="brand-light">flow</span></span>
        </Link>

        <div className="nav-links">
          <NavLink to="/classes" className="nav-link">Classes</NavLink>

          {user?.role === 'MEMBER' && (
            <NavLink to="/my-registrations" className="nav-link">My Registrations</NavLink>
          )}

          {(user?.role === 'TRAINER' || user?.role === 'ADMIN') && (
            <NavLink to="/roster" className="nav-link">Class Roster</NavLink>
          )}

          {user?.role === 'ADMIN' && (
            <>
              <NavLink to="/admin/classes" className="nav-link">Manage Schedule</NavLink>
              <NavLink to="/admin/revenue" className="nav-link">Revenue Report</NavLink>
            </>
          )}
        </div>

        <div className="nav-account">
          {user ? (
            <>
              <span className="user-label">{user.fullName}</span>
              <button className="button button-quiet" onClick={handleLogout}>Log out</button>
            </>
          ) : (
            <>
              <NavLink to="/login" className="nav-link nav-login">Log in</NavLink>
              <NavLink to="/register" className="button button-small">Get started</NavLink>
            </>
          )}
        </div>
      </nav>
    </header>
  );
}