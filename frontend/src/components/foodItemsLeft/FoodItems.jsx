import React, { useEffect, useState } from "react";
import './foodItems.css';
import { Link } from "react-router-dom";
import defaultFoodImage from "../../assets/default-food.jpg";

function FoodItems() {
    const [items, setItems] = useState([]);
    const [page, setPage] = useState(1);
    const [hasMore, setHasMore] = useState(true);
    const [coords, setCoords] = useState(null);
    const [locationError, setLocationError] = useState(false);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                (position) => {
                    setCoords({ lat: position.coords.latitude, lng: position.coords.longitude });
                    setLocationError(false);
                },
                (error) => {
                    console.warn("Geolocation denied, fetching disabled.");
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
        if (!coords) return;

        const fetchItems = async () => {
            setLoading(true);
            try {
                const url = `http://localhost:8080/api/foods/all?page=${page}&size=30&lat=${coords.lat}&lng=${coords.lng}`;

                const token = localStorage.getItem('token');
                const response = await fetch(url, {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                });
                if (response.status === 401 || response.status === 403) {
                    localStorage.removeItem('token');
                    window.location.href = '/login';
                    return;
                }
                if (!response.ok) throw new Error("Failed to fetch");
                
                const jsonData = await response.json();
                
                if (jsonData.length < 30) {
                    setHasMore(false);
                }

                if (page === 1) {
                    setItems(jsonData);
                } else {
                    setItems(prev => [...prev, ...jsonData]);
                }
            } catch (err) {
                console.error("Fetch error:", err.message);
            } finally {
                setLoading(false);
            }
        };

        fetchItems();
    }, [page, coords]);

    if (locationError) {
        return (
            <div className="food-location-error">
                <h3>Location Access Required</h3>
                <p>Please enable location services to view the food catalog near you.</p>
            </div>
        );
    }

    return (
        <>
            <div className="food-items-container">
                {items.map((item, index) => (
                    <Link
                        to={`/restaurant/${item.restaurant_id}`}
                        className="card"
                        key={`${item.id}-${index}`}
                    >
                        <img src={item.image_url || defaultFoodImage} className="food-photo" alt={item.item_name} onError={(e) => { e.target.onerror = null; e.target.src = defaultFoodImage; }}></img>
                        <p className="food-name">{item.item_name}</p>
                    </Link>
                ))}
            </div>
            {hasMore && items.length > 0 && (
                <div className="load-more-wrapper">
                    <button className="load-more-btn" onClick={() => setPage(p => p + 1)}>
                        Load More Items
                    </button>
                </div>
            )}
            
            {!loading && items.length === 0 && (
                <div className="food-location-error" style={{ textAlign: 'center', margin: '40px' }}>
                    <h3>No food items found within 20 km of your location!</h3>
                    <p>Latitude: <b>{coords?.lat}</b>, Longitude: <b>{coords?.lng}</b></p>
                </div>
            )}
        </>
    )
}
export default FoodItems;