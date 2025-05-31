import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './FoodSearch.css';

function FoodSearch() {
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
            const url = `http://localhost:8080/api/foods/search?lat=${userLocation.lat}&lng=${userLocation.lng}&q=${query}&page=1&size=10`;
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
        setInput(item.item_name);
        setSuggestions([]);
        navigate(`/restaurant/${item.restaurant_id}`);
    };

    return (
        <div className='food-search-wrapper'>
            <input
                className='search-input'
                type='text'
                value={input}
                placeholder={locationError ? 'Location required for search' : 'Search Nearby Foods...'}
                onChange={handleChange}
                disabled={locationError}
            />

            {suggestions.length > 0 &&
                <ul className='suggestions-list'>
                    {suggestions.map((item, index) => (
                        <li
                            key={`${item.item_id}-${index}`}
                            onClick={() => handleClick(item)}
                        >
                            {item.item_name} <span className="suggestion-distance">from {item.restaurant_name} ({item.distance_in_km} km)</span>
                        </li>
                    ))}
                </ul>
            }
        </div>
    );
}

export default FoodSearch;
