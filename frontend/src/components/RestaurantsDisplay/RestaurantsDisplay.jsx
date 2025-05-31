import React, { useEffect, useState } from "react";
import "./RestaurantsDisplay.css";
import { Link } from "react-router-dom";

function RestaurantsDisplay() {
  const [restaurants, setRestaurants] = useState([]);
  const [page, setPage] = useState(1);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(true);
  const [locationError, setLocationError] = useState(false);
  const [userLocation, setUserLocation] = useState(null);

  useEffect(() => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setUserLocation({
            lat: position.coords.latitude,
            lng: position.coords.longitude
          });
          setLocationError(false);
        },
        (error) => {
          console.warn("Geolocation denied or error.");
          setLocationError(true);
          setLoading(false);
        },
        { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
      );
    } else {
      setLocationError(true);
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!userLocation) return;

    const fetchRestaurants = async () => {
      setLoading(true);
      try {
        const url = `http://localhost:8080/api/restaurants/all?lat=${userLocation.lat}&lng=${userLocation.lng}&page=${page}&size=6`;
        
        const token = localStorage.getItem('token');
        const res = await fetch(url, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });
        if (res.status === 401 || res.status === 403) {
          localStorage.removeItem('token');
          window.location.href = '/login';
          return;
        }
        if (!res.ok) throw new Error("Failed to fetch");
        
        const data = await res.json();
        
        if (data.length === 0 || data.length < 6) {
          setHasMore(false);
        } else {
          setHasMore(true);
        }

        if (page === 1) {
          setRestaurants(data);
        } else {
          setRestaurants(prev => [...prev, ...data]);
        }
      } catch (err) {
        console.error("Fetch error:", err);
      } finally {
        setLoading(false);
      }
    };

    fetchRestaurants();
  }, [userLocation, page]);

  const loadMore = () => {
    setPage(prev => prev + 1);
  };

  if (locationError) {
    return (
      <div className="location-error-message">
        <h3>Location Access Required</h3>
        <p>Please enable location services or enter your delivery address to see restaurants near you.</p>
      </div>
    );
  }

  return (
    <div className="restaurant-section-wrapper">
      <div className="restaurant-list-container">
        {restaurants.map((item, index) => (
          <Link to={`/restaurant/${item.id}`} className="card-rest" key={item.location_id ? `${item.id}-${item.location_id}-${page}` : `${item.id}-${index}-${page}`}>
            <div className="image-container">
              <img
                src={item.image_url}
                className="rest-photo"
                alt={item.restaurant_name}
                onError={(e) => { e.target.onerror = null; }}
              />
            </div>

            <div className="card-info">
              <h3 className="rest-name">{item.restaurant_name}</h3>

              <div className="location-rating">
                <span className="location">
                  {item.street_address}, {item.city} - {item.pincode}
                </span>
                <span className="rating">{item.cuisine_type}</span>
              </div>
              
              {item.distance_in_km && (
                <div className="distance-badge">
                  {item.distance_in_km} km away
                </div>
              )}
            </div>
          </Link>
        ))}
      </div>
      
      {loading && <div className="rest-loading-state">Loading nearby restaurants...</div>}
      
      {!loading && hasMore && restaurants.length > 0 && (
        <div className="load-more-wrapper">
          <button className="load-more-btn" onClick={loadMore}>
            Load More Nearby Restaurants
          </button>
        </div>
      )}
      
      {!hasMore && restaurants.length > 0 && (
        <div className="no-more-text">
          You've seen all nearby restaurants!
        </div>
      )}

      {!loading && restaurants.length === 0 && (
        <div className="no-more-text" style={{ textAlign: 'center', margin: '40px' }}>
          <h3>No restaurants found within 20 km of your location!</h3>
          <p>Your browser is reporting your location as:<br/>Latitude: <b>{userLocation?.lat}</b>, Longitude: <b>{userLocation?.lng}</b></p>
          <p>Please check your browser's location settings or create a restaurant at these exact coordinates to test the radius limit.</p>
        </div>
      )}
    </div>
  );
}

export default RestaurantsDisplay;
