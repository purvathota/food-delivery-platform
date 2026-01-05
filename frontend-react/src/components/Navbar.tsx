import { Link } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import type { RootState } from '../store/store';
import { logout } from '../store/authSlice';
import './Navbar.css';

function Navbar() {
    const { isAuthenticated, user } = useSelector((state: RootState) => state.auth);
    const { cart } = useSelector((state: RootState) => state.cart);
    const dispatch = useDispatch();

    const handleLogout = () => {
        dispatch(logout());
    };

    const cartCount = cart?.items.reduce((acc, item) => acc + item.quantity, 0) || 0;

    return (
        <nav className="navbar glass">
            <div className="container">
                <div className="navbar-content">
                    <Link to="/" className="navbar-brand">
                        <span className="text-gradient">🍔 FoodDelivery</span>
                    </Link>

                    <div className="navbar-links">
                        <Link to="/restaurants" className="nav-link">Restaurants</Link>

                        {isAuthenticated ? (
                            <>
                                <Link to="/orders" className="nav-link">My Orders</Link>
                                <Link to="/cart" className="nav-link cart-link">
                                    🛒 Cart {cartCount > 0 && <span className="cart-badge">{cartCount}</span>}
                                </Link>
                                <span className="nav-user">Hello, {user?.firstName}!</span>
                                <button onClick={handleLogout} className="btn btn-secondary">
                                    Logout
                                </button>
                            </>
                        ) : (
                            <>
                                <Link to="/login" className="btn btn-secondary">Login</Link>
                                <Link to="/register" className="btn btn-primary">Sign Up</Link>
                            </>
                        )}
                    </div>
                </div>
            </div>
        </nav>
    );
}

export default Navbar;
