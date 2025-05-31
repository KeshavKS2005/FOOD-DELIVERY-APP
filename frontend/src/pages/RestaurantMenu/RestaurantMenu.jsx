import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import "./RestaurantMenu.css";
import defaultFoodImage from "../../assets/default-food.jpg";

function RestaurantMenu() {
  const { id } = useParams(); 
  const [data, setData] = useState(null);

  useEffect(() => {
    fetch(`http://localhost:3000/restaurants/${id}`)
      .then(res => res.json())
      .then(data => setData(data))
      .catch(err => console.error("Menu fetch error:", err));
  }, [id]);

  const addToCart = async (itemId) => {
    const token = localStorage.getItem("token");

    const response = await fetch("http://localhost:3000/cart/add", {
      method: "POST",
      headers: { 
        "Content-Type": "application/json",
        "Authorization": `Bearer ${token}`
      },
      body: JSON.stringify({
        item_id: itemId,
        quantity: 1
      })
    });

    const res = await response.json();
    alert(res.msg);
  };

  if (!data) return <h3>Loading...</h3>;

  const { restaurant, menu } = data;

  return (
    <div className="restaurant-menu-page">
      <div className="restaurant-header">
        <h2 className="restaurant-title">{restaurant.name}</h2>
        <p className="restaurant-address">{restaurant.street_address}, {restaurant.city}</p>
      </div>

      <div className="menu-grid">
        {menu.map(item => (
          <div key={item.item_id} className="menu-card">
            <img src={item.image_url || defaultFoodImage} alt={item.item_name} onError={(e) => { e.target.onerror = null; e.target.src = defaultFoodImage; }} />
            
            <div className="menu-card-content">
              <h3>{item.item_name}</h3>
              <p className="description">{item.description}</p>
              <p className="price">₹{item.price}</p>

              <button onClick={() => addToCart(item.item_id)}>
                Add to Cart
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default RestaurantMenu;
