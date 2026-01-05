import { useEffect, useState, useCallback } from 'react';
import { useSelector } from 'react-redux';
import type { RootState } from '../store/store';
import { restaurantAPI, aiAPI } from '../services/api';
import './Home.css';
import { Link } from 'react-router-dom';

interface Recommendation {
    restaurantId: number;
    restaurantName: string;
    score: number;
    reason: string;
}

interface Restaurant {
    id: number;
    name: string;
    imageUrl?: string;
    isOpen: boolean;
    cuisine: string;
    rating: number;
    deliveryTime: number;
    deliveryFee: number;
}

function Home() {
    const { isAuthenticated, user } = useSelector((state: RootState) => state.auth);
    const [recommendations, setRecommendations] = useState<Recommendation[]>([]);
    const [popularRestaurants, setPopularRestaurants] = useState<Restaurant[]>([]);
    const [offers, setOffers] = useState<string[]>([]);
    const [loading, setLoading] = useState(true);

    const loadData = useCallback(async () => {
        setLoading(true);
        try {
            // Load popular restaurants
            const restaurantsRes = await restaurantAPI.getAll();
            setPopularRestaurants(restaurantsRes.data.slice(0, 6));

            if (isAuthenticated && user) {
                // Load AI recommendations
                try {
                    const recsRes = await aiAPI.getRecommendations(user.id);
                    setRecommendations(recsRes.data);
                } catch (_) {
                    console.log('No recommendations yet');
                }

                // Load offers
                try {
                    const offersRes = await aiAPI.getOffers(user.id);
                    setOffers(offersRes.data);
                } catch (_) {
                    console.log('No offers available');
                }
            }
        } catch (error) {
            console.error('Error loading data:', error);
        } finally {
            setLoading(false);
        }
    }, [isAuthenticated, user]);

    useEffect(() => {
        loadData();
    }, [loadData]);

    return (
        <div className="home fade-in">
            {/* Hero Section */}
            <section className="hero">
                <div className="container">
                    <div className="hero-content">
                        <h1 className="hero-title">
                            Delicious Food <br />
                            <span className="text-gradient">Delivered Fast</span>
                        </h1>
                        <p className="hero-subtitle">
                            AI-powered recommendations just for you. Order from your favorite restaurants with lightning-fast delivery.
                        </p>
                        <div className="hero-actions">
                            <Link to="/restaurants" className="btn btn-primary btn-lg">
                                Order Now
                            </Link>
                            {!isAuthenticated && (
                                <Link to="/register" className="btn btn-secondary btn-lg">
                                    Sign Up Free
                                </Link>
                            )}
                        </div>
                    </div>
                </div>
            </section>

            {/* AI-Powered Offers */}
            {offers.length > 0 && (
                <section className="offers-section">
                    <div className="container">
                        <h2 className="section-title">🎉 Special Offers For You</h2>
                        <div className="offers-grid">
                            {offers.map((offer, index) => (
                                <div key={index} className="offer-card glass">
                                    <div className="offer-icon">🎁</div>
                                    <p className="offer-text">{offer}</p>
                                </div>
                            ))}
                        </div>
                    </div>
                </section>
            )}

            {/* AI Recommendations */}
            {recommendations.length > 0 && (
                <section className="recommendations-section">
                    <div className="container">
                        <h2 className="section-title">
                            <span className="ai-badge">🧠 AI</span> Recommended For You
                        </h2>
                        <div className="restaurants-grid">
                            {recommendations.map((rec) => (
                                <Link
                                    key={rec.restaurantId}
                                    to={`/restaurants/${rec.restaurantId}`}
                                    className="restaurant-card card"
                                >
                                    <div className="restaurant-image">
                                        <img src={`https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400&h=300&fit=crop`} alt={rec.restaurantName} />
                                        <span className="badge badge-primary ai-score">
                                            {Math.round(rec.score * 100)}% Match
                                        </span>
                                    </div>
                                    <div className="restaurant-info">
                                        <h3>{rec.restaurantName}</h3>
                                        <p className="recommendation-reason">{rec.reason}</p>
                                    </div>
                                </Link>
                            ))}
                        </div>
                    </div>
                </section>
            )}

            {/* Popular Restaurants */}
            <section className="popular-section">
                <div className="container">
                    <h2 className="section-title">🔥 Popular Restaurants</h2>
                    {loading ? (
                        <div className="loading-container">
                            <div className="spinner"></div>
                        </div>
                    ) : (
                        <div className="restaurants-grid">
                            {popularRestaurants.map((restaurant) => (
                                <Link
                                    key={restaurant.id}
                                    to={`/restaurants/${restaurant.id}`}
                                    className="restaurant-card card"
                                >
                                    <div className="restaurant-image">
                                        <img src={restaurant.imageUrl || `https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400&h=300&fit=crop`} alt={restaurant.name} />
                                        {restaurant.isOpen && <span className="badge badge-success">Open Now</span>}
                                    </div>
                                    <div className="restaurant-info">
                                        <h3>{restaurant.name}</h3>
                                        <p className="restaurant-cuisine">{restaurant.cuisine}</p>
                                        <div className="restaurant-meta">
                                            <span>⭐ {restaurant.rating}</span>
                                            <span>🚚 {restaurant.deliveryTime} min</span>
                                            <span>💵 ${restaurant.deliveryFee}</span>
                                        </div>
                                    </div>
                                </Link>
                            ))}
                        </div>
                    )}
                </div>
            </section>

            {/* Features Section */}
            <section className="features-section">
                <div className="container">
                    <h2 className="section-title">Why Choose Us</h2>
                    <div className="features-grid">
                        <div className="feature-card glass">
                            <div className="feature-icon">🧠</div>
                            <h3>AI-Powered</h3>
                            <p>Smart recommendations based on your preferences and order history</p>
                        </div>
                        <div className="feature-card glass">
                            <div className="feature-icon">⚡</div>
                            <h3>Fast Delivery</h3>
                            <p>Real-time tracking with accurate ETA predictions</p>
                        </div>
                        <div className="feature-card glass">
                            <div className="feature-icon">🎯</div>
                            <h3>Personalized</h3>
                            <p>Tailored offers and deals just for you</p>
                        </div>
                    </div>
                </div>
            </section>
        </div>
    );
}

export default Home;
