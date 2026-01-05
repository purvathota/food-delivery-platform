import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { restaurantAPI } from '../services/api';
import './Restaurants.css';

function Restaurants() {
    const [restaurants, setRestaurants] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');

    useEffect(() => {
        loadRestaurants();
    }, []);

    const loadRestaurants = async () => {
        setLoading(true);
        try {
            const response = await restaurantAPI.getAll();
            setRestaurants(response.data);
        } catch (error) {
            console.error('Error loading restaurants:', error);
        } finally {
            setLoading(false);
        }
    };

    const filteredRestaurants = restaurants.filter(restaurant =>
        restaurant.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        restaurant.cuisine?.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="restaurants-page fade-in">
            <div className="container">
                <div className="restaurants-header">
                    <h1>All Restaurants</h1>
                    <div className="search-container">
                        <input
                            type="text"
                            className="input search-input"
                            placeholder="Search restaurants or cuisines..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                        />
                    </div>
                </div>

                {loading ? (
                    <div className="loading-container">
                        <div className="spinner"></div>
                    </div>
                ) : (
                    <div className="restaurants-grid">
                        {filteredRestaurants.length > 0 ? (
                            filteredRestaurants.map((restaurant) => (
                                <Link
                                    key={restaurant.id}
                                    to={`/restaurants/${restaurant.id}`}
                                    className="restaurant-card card"
                                >
                                    <div className="restaurant-image">
                                        <img src={restaurant.imageUrl || `https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400&h=300&fit=crop`} alt={restaurant.name} />
                                        <div className="restaurant-badges">
                                            {restaurant.isOpen && <span className="badge badge-success">Open Now</span>}
                                            {restaurant.rating >= 4.5 && <span className="badge badge-warning">⭐ Top Rated</span>}
                                        </div>
                                    </div>
                                    <div className="restaurant-info">
                                        <h3>{restaurant.name}</h3>
                                        <p className="restaurant-cuisine">{restaurant.cuisine}</p>
                                        <p className="restaurant-address">{restaurant.address}</p>
                                        <div className="restaurant-meta">
                                            <span>⭐ {restaurant.rating || 'New'}</span>
                                            <span>🚚 {restaurant.deliveryTime || '30-40'} min</span>
                                            <span>💵 ${restaurant.deliveryFee || '2.99'}</span>
                                        </div>
                                    </div>
                                </Link>
                            ))
                        ) : (
                            <div className="empty-state">
                                <p>No restaurants found matching "{searchTerm}"</p>
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
}

export default Restaurants;
