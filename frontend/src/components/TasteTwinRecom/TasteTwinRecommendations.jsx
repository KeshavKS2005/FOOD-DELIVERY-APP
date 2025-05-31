import React, { useState, useEffect } from 'react';
import './TasteTwinRecommendations.css';
import { useNavigate } from 'react-router-dom';

function TasteTwinRecommendations() {
    const [recommendations, setRecommendations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [locationError, setLocationError] = useState(false);
    const navigate = useNavigate();

    const token = localStorage.getItem('token');

    useEffect(() => {
        if (!token) {
            setLoading(false);
            return;
        }

        const fetchRecommendations = async (lat, lng) => {
            try {
                const url = `http://localhost:8080/api/recommendations/taste-twins?lat=${lat}&lng=${lng}`;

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

                if (response.ok) {
                    const data = await response.json();
                    setRecommendations(data);
                } else {
                    const text = await response.text();
                    setError("Failed to fetch recommendations.");
                    console.error("Recommendation API Error:", text);
                }
            } catch (err) {
                setError("Network error while fetching recommendations.");
                console.error("Network error:", err);
            } finally {
                setLoading(false);
            }
        };

        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                (position) => {
                    fetchRecommendations(position.coords.latitude, position.coords.longitude);
                },
                (error) => {
                    console.warn("Geolocation denied, recommendations disabled.");
                    setLocationError(true);
                    setLoading(false);
                },
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        } else {
            setLocationError(true);
            setLoading(false);
        }
    }, [token]);

    const handleItemClick = (item) => {
        navigate(`/restaurant/${item.restaurant_id}`);
    };

    if (loading) return <div className="recommend-status">Analyzing your unique taste profile...</div>;

    if (locationError) return <div className="recommend-error">Location access required for personalized recommendations.</div>;

    if (error) return <div className="recommend-error">Could not load recommendations.</div>;

    if (recommendations.length === 0) {
        return <div className="recommend-status">No personalized suggestions yet. Try ordering a few items!</div>;
    }

    return (
        <div className="state-twin-container">
            <div className="recommend-grid">
                {recommendations.map(item => (
                    <div
                        key={item.item_id}
                        className="recommend-card"
                        onClick={() => handleItemClick(item)}
                    >
                        <div className="card-info">
                            <h4 className="item-name">{item.item_name}</h4>
                            <p className="restaurant-name">from {item.restaurant_name}</p>
                        </div>
                        <div className="card-score">
                            <span className="score-label">Match</span>
                            <span className="score-value">{(item.similarity_score * 100).toFixed(0)}%</span>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}

export default TasteTwinRecommendations;
