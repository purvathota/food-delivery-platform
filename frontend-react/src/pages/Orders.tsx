import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import type { RootState, AppDispatch } from '../store/store';
import { fetchUserOrders } from '../store/orderSlice';

function Orders() {
    const dispatch = useDispatch<AppDispatch>();
    const { user } = useSelector((state: RootState) => state.auth);
    const { orders, loading } = useSelector((state: RootState) => state.orders);

    useEffect(() => {
        if (user) {
            dispatch(fetchUserOrders(user.id));
        }
    }, [user, dispatch]);

    const getStatusBadgeClass = (status: string) => {
        switch (status.toUpperCase()) {
            case 'DELIVERED': return 'badge-success';
            case 'CANCELLED': return 'badge-error';
            case 'PENDING': return 'badge-warning';
            default: return 'badge-primary';
        }
    };

    if (loading) return <div className="container mt-4">Loading your orders...</div>;

    return (
        <div className="orders-page container mt-4 fade-in">
            <h1 className="mb-4">Your Orders</h1>

            {orders.length === 0 ? (
                <div className="card glass p-5 text-center">
                    <h3>You haven't placed any orders yet</h3>
                    <Link to="/restaurants" className="btn btn-primary mt-3">Start Browsing</Link>
                </div>
            ) : (
                <div className="orders-list">
                    {orders.map((order) => (
                        <div key={order.id} className="card glass mb-4 p-4 hover-lift">
                            <div className="d-flex justify-content-between align-items-start">
                                <div>
                                    <h3 className="mb-1">Order #{order.id}</h3>
                                    <p className="text-secondary mb-2">Placed on {new Date(order.createdAt).toLocaleDateString()}</p>
                                    <span className={`badge ${getStatusBadgeClass(order.status)}`}>
                                        {order.status}
                                    </span>
                                </div>
                                <div className="text-right">
                                    <h2 className="text-primary">${order.totalAmount.toFixed(2)}</h2>
                                    <Link to={`/orders/${order.id}`} className="btn btn-secondary btn-sm mt-2">
                                        Track Order
                                    </Link>
                                </div>
                            </div>

                            <div className="order-items-preview mt-3">
                                <p className="mb-1"><strong>Items:</strong></p>
                                <p className="text-secondary">
                                    {order.items.map(item => `${item.quantity}x ${item.menuItemName}`).join(', ')}
                                </p>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}

export default Orders;
