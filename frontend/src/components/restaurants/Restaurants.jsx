import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './Restaurants.css';

function Restaurants() {
    const [suggestions, setSuggestions] = useState([]);
    const [input, setInput] = useState('');
    const [locationError, setLocationError] = useState(false);
    const [userLocation, setUserLocation] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                (position) => {
                    setLocationError(false);
                    setUserLocation({
                        lat: position.coords.latitude,
                        lng: position.coords.longitude
                    });
                },
                (error) => {
                    console.warn("Geolocation denied, search disabled.");
                    setLocationError(true);
                },
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        } else {
            setLocationError(true);
        }
    }, []);

    const fetchSearchResults = async (query) => {
        if (!query || !userLocation) {
            setSuggestions([]);
            return;
        }

        try {
            const url = `http://localhost:8080/api/restaurants/search?lat=${userLocation.lat}&lng=${userLocation.lng}&q=${query}`;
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
            if (!response.ok) throw new Error("Search failed");
            
            const jsonData = await response.json();
            setSuggestions(jsonData);
        } catch (err) {
            console.log("Search fetch error:", err.message);
        }
    };

    const handleChange = (e) => {
        const value = e.target.value;
        setInput(value);
        
        if (value.trim().length > 0) {
            fetchSearchResults(value);
        } else {
            setSuggestions([]);
        }
    };

    const handleClick = (item) => {
        setInput(item.restaurant_name);
        setSuggestions([]);
        navigate(`/restaurant/${item.id}`);
    };

    return (
        <div className='restaurant-search-wrapper'>
            <input
                className='search-input'
                type='text'
                value={input}
                placeholder={locationError ? 'Location required for search' : 'Search Nearby Restaurants...'}
                onChange={handleChange}
                disabled={locationError}
            />
            {suggestions.length > 0 && (
                <ul className='suggestions-list'>
                    {suggestions.map((item, index) => (
                        <li key={`${item.id}-${index}`} onClick={() => handleClick(item)}>
                            {item.restaurant_name} <span className="suggestion-distance">({item.distance_in_km} km)</span>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}

export default Restaurants;
