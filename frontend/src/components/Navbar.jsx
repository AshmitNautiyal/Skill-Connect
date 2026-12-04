import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="navbar-inner container">
        <Link to="/" className="brand">
          <span className="brand-logo">SC</span> SkillConnect
        </Link>
        {user && (
          <nav className="nav-links">
            <NavLink to="/courses">Courses</NavLink>
            {isAdmin ? (
              <NavLink to="/admin" end>Admin Dashboard</NavLink>
            ) : (
              <NavLink to="/my-enrollments">My Enrollments</NavLink>
            )}
          </nav>
        )}
        <div className="nav-user">
          {user ? (
            <>
              <span className="user-chip">
                {user.name} <span className={`role-badge role-${user.role.toLowerCase()}`}>{user.role}</span>
              </span>
              <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login">Login</NavLink>
              <NavLink to="/register" className="btn btn-primary btn-sm">Register</NavLink>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
