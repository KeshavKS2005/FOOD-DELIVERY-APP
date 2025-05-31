import React from "react";
import './HomePage.css'
import FoodItems from "../../components/foodItemsLeft/FoodItems";
import Restaurants from "../../components/restaurants/Restaurants";
import FoodSearch from "../../components/foodSearch/FoodSearch";
import RestaurantsDisplay from "../../components/RestaurantsDisplay/RestaurantsDisplay";
import TasteTwinRecommendations from "../../components/TasteTwinRecom/TasteTwinRecommendations";

function HomePage() {
    const token = localStorage.getItem('token');

    return (
        <div className="homePage">
            <section className="home-hero-section">
                <div className="hero-content">
                    <h1 className="hero-title">Welcome to SRK Food Delivery</h1>
                    <p className="hero-subtitle">
                        Your favorite place to order delicious meals from the best restaurants around you.
                        Simple, fast, and reliable delivery for every craving.
                    </p>
                </div>
            </section>

            {token ? (
                <>
                    <div className="search-section-container">
                        <div className="search-wrapper">
                            <Restaurants />
                        </div>
                        <div className="search-wrapper">
                            <FoodSearch />
                        </div>
                    </div>

                    <main className="main-content">
                        <section className="food-display-section" id="food-items">
                            <div className="section-header">
                                <h2 className="section-title">Explore Our Menu</h2>
                                <p className="section-description">Discover delicious options from our curated list.</p>
                            </div>
                            <FoodItems />
                        </section>

                        <section className="restaurant-display-section" id="restaurants">
                            <div className="section-header">
                                <h2 className="section-title">Top Restaurants</h2>
                                <p className="section-description">Order from the most popular spots in town.</p>
                            </div>
                            <RestaurantsDisplay />
                        </section>

                        <section className="recommendation-section" id="recommendations">
                            <div className="section-header">
                                <h2 className="section-title">Recommended for You</h2>
                                <p className="section-description">Personalized picks based on your taste.</p>
                            </div>
                            <TasteTwinRecommendations />
                        </section>
                    </main>
                </>
            ) : (
                <div style={{ textAlign: 'center', margin: '40px' }}>
                    <h2>Please log in to browse restaurants and order food!</h2>
                </div>
            )}
        </div>
    )
}

export default HomePage