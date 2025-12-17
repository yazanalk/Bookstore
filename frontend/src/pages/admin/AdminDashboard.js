import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { bookAPI, orderAPI } from '../../services/api';
import './AdminDashboard.css';

const AdminDashboard = () => {
  const [stats, setStats] = useState({
    totalBooks: 0,
    totalOrders: 0,
    pendingOrders: 0,
    revenue: 0,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      setLoading(true);
      const [booksRes, ordersRes] = await Promise.all([
        bookAPI.getAllBooks(),
        orderAPI.getAllOrders(),
      ]);

      const books = booksRes.data;
      const orders = ordersRes.data;
      
      const pendingOrders = orders.filter(o => o.status === 'PENDING').length;
      const revenue = orders.reduce((sum, o) => sum + parseFloat(o.totalAmount), 0);

      setStats({
        totalBooks: books.length,
        totalOrders: orders.length,
        pendingOrders,
        revenue,
      });
    } catch (error) {
      console.error('Failed to fetch stats');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading dashboard...</div>;
  }

  return (
    <div className="admin-dashboard">
      <h1 className="dashboard-title">Admin Dashboard</h1>

      <div className="stats-grid">
        <div className="stat-card stat-primary">
          <div className="stat-icon">📚</div>
          <div className="stat-content">
            <h3>Total Books</h3>
            <p className="stat-number">{stats.totalBooks}</p>
          </div>
        </div>

        <div className="stat-card stat-success">
          <div className="stat-icon">📦</div>
          <div className="stat-content">
            <h3>Total Orders</h3>
            <p className="stat-number">{stats.totalOrders}</p>
          </div>
        </div>

        <div className="stat-card stat-warning">
          <div className="stat-icon">⏳</div>
          <div className="stat-content">
            <h3>Pending Orders</h3>
            <p className="stat-number">{stats.pendingOrders}</p>
          </div>
        </div>

        <div className="stat-card stat-accent">
          <div className="stat-icon">💰</div>
          <div className="stat-content">
            <h3>Total Revenue</h3>
            <p className="stat-number">${stats.revenue.toFixed(2)}</p>
          </div>
        </div>
      </div>

      <div className="quick-actions">
        <h2>Quick Actions</h2>
        <div className="actions-grid">
          <Link to="/admin/books" className="action-card">
            <span className="action-icon">📖</span>
            <h3>Manage Books</h3>
            <p>Add, edit, or remove books from inventory</p>
          </Link>

          <Link to="/admin/orders" className="action-card">
            <span className="action-icon">📋</span>
            <h3>Manage Orders</h3>
            <p>View and update order statuses</p>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
