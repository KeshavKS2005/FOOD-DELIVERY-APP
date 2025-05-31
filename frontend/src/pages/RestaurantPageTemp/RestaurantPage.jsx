import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { useCart } from "../../context/CartContext";
import "./RestaurantPage.css";

function RestaurantMenu() {
  const { id } = useParams();
  const [data, setData] = useState(null);
  const { addItem } = useCart();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`http://localhost:8080/api/restaurants/${id}`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
      .then(res => {
        if (!res.ok) throw new Error("Failed to fetch menu");
        return res.json();
      })
      .then(data => setData(data))
      .catch(err => console.error("Menu fetch error:", err));
  }, [id]);

  const handleAddToCart = async (item) => {
    const result = await addItem(item);
    if (result && result.success) {
      alert("Item added to cart!");
    }
  };

  if (!data) return <h3>Loading...</h3>;

  const { restaurant, menu } = data;

  return (
    <div className="restaurant-page">
      <div className="rest-header">
        {restaurant.image_url && <img src={restaurant.image_url} alt={restaurant.name} />}
        <div>
          <h2 className="rest-name">{restaurant.name}</h2>
          <p className="rest-info">{restaurant.street_address}, {restaurant.city}</p>
        </div>
      </div>

      <div className="menu-list">
        {menu.map(item => (
          <div key={item.item_id} className="menu-card">
            <img src={item.image_url} alt={item.item_name} onError={(e) => { e.target.onerror = null;}} />
            <h3 className="menu-title">{item.item_name}</h3>
            <p className="menu-desc">{item.description}</p>
            <p className="menu-price">₹{item.price}</p>

            <button className="add-btn" onClick={() => handleAddToCart(item)}>
              Add to Cart
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

export default RestaurantMenu;
