import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { bookAPI } from '../services/api';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import './BookDetails.css';

const BookDetails = () => {
  const { id } = useParams();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);
  const [maxQuantity, setMaxQuantity] = useState(1);
  const { addToCart, cart } = useCart();
  const { isAdmin } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    fetchBook();
  }, [id, cart]);

  const fetchBook = async () => {
    try {
      setLoading(true);
      const response = await bookAPI.getBookById(id);
      const bookData = response.data;
      setBook(bookData);
      
      // Calculate max quantity user can add based on cart
      const cartItem = cart?.items?.find(item => item.bookId === bookData.id);
      const currentInCart = cartItem?.quantity || 0;
      const availableToAdd = bookData.stockQuantity - currentInCart;
      setMaxQuantity(Math.max(1, availableToAdd));
      
      // Adjust quantity if it exceeds available
      if (quantity > availableToAdd) {
        setQuantity(Math.max(1, availableToAdd));
      }
    } catch (error) {
      console.error('Failed to fetch book details');
    } finally {
      setLoading(false);
    }
  };

  const handleAddToCart = () => {
    const cartItem = cart?.items?.find(item => item.bookId === book.id);
    const currentInCart = cartItem?.quantity || 0;
    const availableToAdd = book.stockQuantity - currentInCart;
    
    if (quantity > availableToAdd) {
      toast.warning(`You can only add ${availableToAdd} more. You already have ${currentInCart} in cart.`);
      return;
    }
    
    addToCart(book.id, quantity);
  };

  if (loading) {
    return <div className="loading">Loading book details...</div>;
  }

  if (!book) {
    return <div className="error">Book not found</div>;
  }

  return (
    <div className="book-details-container">
      <button className="back-btn" onClick={() => navigate(-1)}>
        ← Back
      </button>

      <div className="book-details-content">
        <div className="book-details-image">
          {book.imageUrl ? (
            <img src={book.imageUrl} alt={book.title} />
          ) : (
            <div className="book-details-placeholder">📖</div>
          )}
        </div>

        <div className="book-details-info">
          <span className="book-category-badge">{book.category}</span>
          <h1 className="book-details-title">{book.title}</h1>
          <p className="book-details-author">by {book.author}</p>

          <div className="book-meta">
            <div className="meta-item">
              <span className="meta-label">Publisher:</span>
              <span className="meta-value">{book.publisher}</span>
            </div>
            <div className="meta-item">
              <span className="meta-label">ISBN:</span>
              <span className="meta-value">{book.isbn}</span>
            </div>
            {book.publicationYear && (
              <div className="meta-item">
                <span className="meta-label">Year:</span>
                <span className="meta-value">{book.publicationYear}</span>
              </div>
            )}
            {book.pageCount && (
              <div className="meta-item">
                <span className="meta-label">Pages:</span>
                <span className="meta-value">{book.pageCount}</span>
              </div>
            )}
          </div>

          <div className="book-description">
            <h3>Description</h3>
            <p>{book.description || 'No description available.'}</p>
          </div>

          <div className="book-purchase-section">
            <div className="price-stock">
              <span className="book-details-price">${book.price}</span>
              <span className={`stock-status ${
                book.stockQuantity === 0 ? 'out-of-stock' : 
                book.stockQuantity <= 3 ? 'low-stock' : 
                'in-stock'
              }`}>
                {book.stockQuantity === 0 ? 'Out of stock' : 
                 book.stockQuantity <= 3 ? `Only ${book.stockQuantity} left!` : 
                 `${book.stockQuantity} in stock`}
              </span>
            </div>

            {!isAdmin() && book.stockQuantity > 0 && book.available && (
              <div className="purchase-controls">
                <div className="quantity-selector">
                  <button
                    onClick={() => setQuantity(Math.max(1, quantity - 1))}
                    className="qty-btn"
                  >
                    -
                  </button>
                  <input
                    type="number"
                    value={quantity}
                    onChange={(e) => setQuantity(Math.max(1, Math.min(maxQuantity, parseInt(e.target.value) || 1)))}
                    className="qty-input"
                    min="1"
                    max={maxQuantity}
                  />
                  <button
                    onClick={() => setQuantity(Math.min(maxQuantity, quantity + 1))}
                    className="qty-btn"
                    disabled={quantity >= maxQuantity}
                  >
                    +
                  </button>
                </div>
                
                {cart?.items?.find(item => item.bookId === book.id) && (
                  <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', marginTop: 'var(--spacing-sm)' }}>
                    You have {cart.items.find(item => item.bookId === book.id).quantity} in cart. 
                    {maxQuantity > 0 ? ` You can add ${maxQuantity} more.` : ' Maximum reached.'}
                  </p>
                )}

                <button className="add-to-cart-btn-large" onClick={handleAddToCart}>
                  Add to Cart
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default BookDetails;
