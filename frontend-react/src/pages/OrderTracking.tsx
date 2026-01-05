import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { orderAPI, deliveryAPI } from '../services/api';

function OrderTracking() {
    const { id } = useParams<{ id: string }>();
    const [order, setOrder] = useState<any>(null);
    const [delivery, setDelivery] = useState<any>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        if (id) {
            loadTrackingData();
            const interval = setInterval(loadTrackingData, 10000); // Poll every 10s
            return () => clearInterval(interval);
        }
    }, [id]);

    const loadTrackingData = async () => {
        try {
            const [orderRes, deliveryRes] = await Promise.all([
                orderAPI.getById(Number(id)),
                deliveryAPI.getByOrderId(Number(id)).catch(() => ({ data: null }))
            ]);
            setOrder(orderRes.data);
            setDelivery(deliveryRes.data);
        } catch (error) {
            console.error('Error loading tracking data:', error);
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="container mt-4">Loading tracking information...</div>;
    if (!order) return <div className="container mt-4">Order not found</div>;

    const deliveryStatus = delivery?.status || order.status;

    return (
        <div className="tracking-page container mt-4 fade-in">
            <h1 className="mb-4">Track Order #{order.id}</h1>

            <div className="row">
                <div className="col-md-7">
                    <div className="card glass p-4 mb-4">
                        <h3>Delivery Status</h3>
                        <div className="status-timeline mt-4">
                            <div className={`status-step ${['PENDING', 'ASSIGNED', 'PICKED_UP', 'DELIVERED'].includes(deliveryStatus) ? 'active' : ''}`}>
                                <div className="status-dot"></div>
                                <div className="status-info">
                                    <strong>Order Placed</strong>
                                    <p className="text-secondary">We've received your order</p>
                                </div>
                            </div>
                            <div className={`status-step ${['ASSIGNED', 'PICKED_UP', 'DELIVERED'].includes(deliveryStatus) ? 'active' : ''}`}>
                                <div className="status-dot"></div>
                                <div className="status-info">
                                    <strong>Driver Assigned</strong>
                                    <p className="text-secondary">{delivery?.driver?.name ? `Driver ${delivery.driver.name} is on the way` : 'Finding a delivery partner...'}</p>
                                </div>
                            </div>
                            <div className={`status-step ${['PICKED_UP', 'DELIVERED'].includes(deliveryStatus) ? 'active' : ''}`}>
                                <div className="status-dot"></div>
                                <div className="status-info">
                                    <strong>Picked Up</strong>
                                    <p className="text-secondary">Driver has collected your food</p>
                                </div>
                            </div>
                            <div className={`status-step ${deliveryStatus === 'DELIVERED' ? 'active' : ''}`}>
                                <div className="status-dot"></div>
                                <div className="status-info">
                                    <strong>Delivered</strong>
                                    <p className="text-secondary">Enjoy your meal!</p>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div className="card glass p-4">
                        <h3>Order Details</h3>
                        <div className="mt-3">
                            <p><strong>Delivery Address:</strong> {order.deliveryAddress}</p>
                            <hr />
                            {order.items.map((item: any, idx: number) => (
                                <div key={idx} className="d-flex justify-content-between mb-1">
                                    <span>{item.quantity}x {item.menuItemName}</span>
                                    <span>${item.subtotal.toFixed(2)}</span>
                                </div>
                            ))}
                            <hr />
                            <div className="d-flex justify-content-between">
                                <strong>Total</strong>
                                <strong className="text-primary">${order.totalAmount.toFixed(2)}</strong>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="col-md-5">
                    <div className="card glass p-4 h-100 d-flex flex-column align-items-center justify-content-center text-center">
                        <div className="tracking-map-placeholder mb-4">
                            <div className="map-icon">📍</div>
                            <p className="mt-2 text-secondary">Live maps integration coming soon</p>
                            {delivery?.driver?.currentLatitude && (
                                <div className="driver-coords mt-2 p-2 badge badge-primary">
                                    Live: {delivery.driver.currentLatitude.toFixed(4)}, {delivery.driver.currentLongitude.toFixed(4)}
                                </div>
                            )}
                        </div>
                        {delivery?.driver && (
                            <div className="driver-info">
                                <div className="driver-avatar mb-2">👤</div>
                                <h4>{delivery.driver.name}</h4>
                                <p className="badge badge-success">Top Rated Driver</p>
                            </div>
                        )}
                    </div>
                </div>
            </div>

            <style>{`
                .status-timeline {
                    display: flex;
                    flex-direction: column;
                    gap: var(--spacing-lg);
                }
                .status-step {
                    display: flex;
                    gap: var(--spacing-md);
                    opacity: 0.4;
                    position: relative;
                }
                .status-step.active {
                    opacity: 1;
                }
                .status-step:not(:last-child)::after {
                    content: '';
                    position: absolute;
                    left: 7px;
                    top: 20px;
                    bottom: -20px;
                    width: 2px;
                    background: var(--border);
                }
                .status-step.active:not(:last-child)::after {
                    background: var(--primary);
                }
                .status-dot {
                    width: 16px;
                    height: 16px;
                    border-radius: 50%;
                    background: var(--bg-tertiary);
                    border: 2px solid var(--border);
                    position: relative;
                    z-index: 1;
                    margin-top: 4px;
                }
                .status-step.active .status-dot {
                    background: var(--primary);
                    border-color: var(--primary);
                    box-shadow: 0 0 10px var(--primary);
                }
                .tracking-map-placeholder {
                    width: 100%;
                    height: 250px;
                    background: var(--bg-tertiary);
                    border-radius: var(--radius-lg);
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    justify-content: center;
                    border: 1px dashed var(--border);
                }
                .map-icon { font-size: 3rem; }
                .driver-avatar { font-size: 3rem; }
            `}</style>
        </div>
    );
}

export default OrderTracking;
