import React from "react";
import "./cart.css";
import { useCart } from "../../context/CartContext";
import { useNavigate } from "react-router-dom";

const Cart = () => {
  const { cartItems, cartRestaurant, updateQuantity, total, removeItem, isLoading } = useCart();
  const navigate = useNavigate();

  const handleCheckout = () => {
    if (!cartItems.length) return;
    navigate("/checkout");
  };

  if (isLoading) {
    return (
      <div className="cart-page-container">
        <div className="cart-status-message">Loading your delicious picks...</div>
      </div>
    );
  }

  if (!cartItems.length) {
    return (
      <div className="cart-page-container empty">
        <div className="cart-empty-state">
            <div className="empty-cart-icon">🛒</div>
            <h3>Your cart is empty</h3>
            <p>Looks like you haven't added anything yet.</p>
            <button className="browse-btn" onClick={() => navigate('/')}>
                Browse Restaurants
            </button>
        </div>
      </div>
    );
  }

  return (
    <div className="cart-page-container">
      <div className="cart-container">
        <div className="cart-header">
            <h2>Your Order</h2>
            {cartRestaurant && (
                <p className="cart-restaurant">from <span>{cartRestaurant.name}</span></p>
            )}
        </div>

        <div className="cart-items-list">
          {cartItems.map((item) => (
            <div className="cart-item-card" key={item.item_id}>
              <div className="cart-item-image">
                <img src={item.image_url} alt={item.item_name} onError={(e) => { e.target.onerror = null; }} />
              </div>
              
              <div className="cart-item-details">
                <h4 className="cart-item-name">{item.item_name}</h4>
                <div className="cart-item-price">₹{item.price}</div>
              </div>

              <div className="cart-actions">
                <div className="quantity-controls">
                  <button 
                    className="qty-btn minus"
                    onClick={() => updateQuantity(item.item_id, item.quantity - 1)}
                    disabled={item.quantity <= 1}
                  >
                    -
                  </button>
                  <span className="qty-value">{item.quantity}</span>
                  <button 
                    className="qty-btn plus"
                    onClick={() => updateQuantity(item.item_id, item.quantity + 1)}
                  >
                    +
                  </button>
                </div>
                
                <div className="item-total-price">
                    ₹{item.price * item.quantity}
                </div>

                <button 
                    className="remove-btn" 
                    onClick={() => removeItem(item.item_id)}
                    title="Remove Item"
                >
                  &times;
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="cart-footer">
          <div className="cart-summary">
            <div className="summary-row">
                <span>Subtotal</span>
                <span>₹{total}</span>
            </div>
            <div className="summary-row total">
                <span>Total</span>
                <span className="total-amount">₹{total}</span>
            </div>
          </div>
          
          <button className="checkout-button" onClick={handleCheckout}>
            Proceed to Checkout
          </button>
        </div>
      </div>
    </div>
  );
};

export default Cart;