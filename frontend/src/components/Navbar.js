import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import ThemeToggle from './ThemeToggle';
import './Navbar.css';

const Navbar = () => {
  const { user, logout, isAdmin } = useAuth();
  const { cart } = useCart();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
    setMenuOpen(false);
  };

  const cartItemCount = cart?.totalItems || 0;

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-logo">
          <span className="logo-icon">📚</span>
          <span className="logo-text">Bookstore</span>
        </Link>

        {user && (
          <>
            <div className={`navbar-menu ${menuOpen ? 'active' : ''}`}>
              <Link to="/" className="navbar-link" onClick={() => setMenuOpen(false)}>
                Home
              </Link>
              
              {isAdmin() && (
                <>
                  <Link to="/admin" className="navbar-link" onClick={() => setMenuOpen(false)}>
                    Admin Dashboard
                  </Link>
                  <Link to="/admin/books" className="navbar-link" onClick={() => setMenuOpen(false)}>
                    Manage Books
                  </Link>
                  <Link to="/admin/orders" className="navbar-link" onClick={() => setMenuOpen(false)}>
                    Manage Orders
                  </Link>
                </>
              )}
              
              {!isAdmin() && (
                <Link to="/orders" className="navbar-link" onClick={() => setMenuOpen(false)}>
                  My Orders
                </Link>
              )}
              
              <Link to="/profile" className="navbar-link" onClick={() => setMenuOpen(false)}>
                Profile
              </Link>
            </div>

            <div className="navbar-actions">
              <ThemeToggle />
              
              {!isAdmin() && (
                <Link to="/cart" className="cart-button">
                  <span className="cart-icon">🛒</span>
                  {cartItemCount > 0 && (
                    <span className="cart-badge">{cartItemCount}</span>
                  )}
                </Link>
              )}
              
              <button className="logout-button" onClick={handleLogout}>
                Logout
              </button>

              <button 
                className="menu-toggle"
                onClick={() => setMenuOpen(!menuOpen)}
              >
                <span></span>
                <span></span>
                <span></span>
              </button>
            </div>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
