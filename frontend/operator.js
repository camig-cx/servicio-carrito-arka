// Operator View Controller
const OperatorController = {
    allCarts: [],
    selectedCart: null,

    init() {
        this.setupEventListeners();
    },

    setupEventListeners() {
        // Refresh orders
        document.getElementById('btnRefreshOrders').addEventListener('click', () => {
            this.loadOrders();
        });

        // Filter by status
        document.getElementById('filterStatus').addEventListener('change', (e) => {
            this.filterOrders(e.target.value);
        });

        // Close detail panel
        document.getElementById('btnCloseDetail').addEventListener('click', () => {
            this.closeDetailPanel();
        });
    },

    async loadOrders() {
        try {
            // Since there's no endpoint to list all carts, we'll simulate it
            // In a real scenario, you would have an endpoint like GET /api/v1/carritos
            Utils.showToast('Nota: Esta funcionalidad requiere un endpoint para listar todos los carritos', 'info');

            // For demonstration, we'll create some mock carts
            this.allCarts = this.generateMockCarts();
            this.renderOrders(this.allCarts);

        } catch (error) {
            Utils.showToast(`Error al cargar órdenes: ${error.message}`, 'error');
        }
    },

    generateMockCarts() {
        // Generate mock carts for demonstration
        const statuses = ['ABIERTO', 'CERRADO', 'ABANDONADO'];
        const mockCarts = [];

        for (let i = 1; i <= 10; i++) {
            const status = statuses[Math.floor(Math.random() * statuses.length)];
            const itemCount = Math.floor(Math.random() * 5) + 1;
            const total = (Math.random() * 1000 + 50).toFixed(2);

            mockCarts.push({
                id: i,
                clienteId: Math.floor(Math.random() * 20) + 1,
                estado: status,
                items: Array(itemCount).fill(null).map((_, idx) => ({
                    id: i * 100 + idx,
                    productoId: Math.floor(Math.random() * 10) + 1,
                    cantidad: Math.floor(Math.random() * 5) + 1,
                    precioUnitario: (Math.random() * 200 + 10).toFixed(2),
                    subtotal: (Math.random() * 500 + 10).toFixed(2)
                })),
                total: parseFloat(total),
                fechaCreacion: new Date(Date.now() - Math.random() * 7 * 24 * 60 * 60 * 1000).toISOString(),
                fechaActualizacion: new Date(Date.now() - Math.random() * 24 * 60 * 60 * 1000).toISOString()
            });
        }

        return mockCarts;
    },

    filterOrders(status) {
        if (status === 'all') {
            this.renderOrders(this.allCarts);
        } else {
            const filtered = this.allCarts.filter(cart => cart.estado === status);
            this.renderOrders(filtered);
        }
    },

    renderOrders(carts) {
        const ordersList = document.getElementById('ordersList');

        if (!carts || carts.length === 0) {
            ordersList.innerHTML = '<p class="text-center" style="color: #a0aec0; padding: 40px;">No hay carritos para mostrar</p>';
            return;
        }

        ordersList.innerHTML = carts.map(cart => `
            <div class="order-card" onclick="OperatorController.showOrderDetail(${cart.id})">
                <div class="order-header">
                    <span class="order-id">Carrito #${cart.id}</span>
                    <span class="cart-status ${cart.estado}">${cart.estado}</span>
                </div>
                <div class="order-body">
                    <div class="order-info-item">
                        <strong>Cliente:</strong> #${cart.clienteId}
                    </div>
                    <div class="order-info-item">
                        <strong>Items:</strong> ${cart.items.length}
                    </div>
                    <div class="order-info-item">
                        <strong>Creado:</strong> ${Utils.formatDate(cart.fechaCreacion)}
                    </div>
                    <div class="order-info-item">
                        <strong>Actualizado:</strong> ${Utils.formatDate(cart.fechaActualizacion)}
                    </div>
                </div>
                <div class="order-footer">
                    <span class="order-total">${Utils.formatCurrency(cart.total)}</span>
                    <button onclick="event.stopPropagation(); OperatorController.showOrderDetail(${cart.id})"
                            style="padding: 8px 16px; background: #667eea; color: white; border: none; border-radius: 6px; cursor: pointer;">
                        Ver Detalle
                    </button>
                </div>
            </div>
        `).join('');
    },

    async showOrderDetail(cartId) {
        try {
            // Try to fetch the real cart from the API
            const url = `${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.GET_CART}/${cartId}`;

            try {
                const cart = await Utils.fetchAPI(url);
                this.selectedCart = cart;
            } catch (error) {
                // If API call fails, use mock data
                this.selectedCart = this.allCarts.find(c => c.id === cartId);
                if (!this.selectedCart) {
                    Utils.showToast('Carrito no encontrado', 'error');
                    return;
                }
            }

            this.renderOrderDetail();

        } catch (error) {
            Utils.showToast(`Error al cargar detalle: ${error.message}`, 'error');
        }
    },

    renderOrderDetail() {
        const panel = document.getElementById('orderDetailPanel');
        const content = document.getElementById('orderDetailContent');

        if (!this.selectedCart) return;

        content.innerHTML = `
            <div class="detail-section">
                <h3>Información del Carrito</h3>
                <div class="detail-grid">
                    <div class="detail-item">
                        <strong>ID:</strong>
                        <span>${this.selectedCart.id}</span>
                    </div>
                    <div class="detail-item">
                        <strong>Cliente:</strong>
                        <span>#${this.selectedCart.clienteId}</span>
                    </div>
                    <div class="detail-item">
                        <strong>Estado:</strong>
                        <span class="cart-status ${this.selectedCart.estado}">${this.selectedCart.estado}</span>
                    </div>
                    <div class="detail-item">
                        <strong>Creado:</strong>
                        <span>${Utils.formatDate(this.selectedCart.fechaCreacion)}</span>
                    </div>
                    <div class="detail-item">
                        <strong>Última actualización:</strong>
                        <span>${Utils.formatDate(this.selectedCart.fechaActualizacion)}</span>
                    </div>
                </div>
            </div>

            <div class="detail-section">
                <h3>Productos (${this.selectedCart.items.length} items)</h3>
                <div class="detail-grid">
                    ${this.selectedCart.items.map(item => {
                        const product = MOCK_PRODUCTS.find(p => p.id === item.productoId);
                        const productName = product ? product.nombre : `Producto #${item.productoId}`;

                        return `
                            <div class="detail-item" style="flex-direction: column; align-items: start; gap: 5px;">
                                <strong>${productName}</strong>
                                <span>Cantidad: ${item.cantidad} × ${Utils.formatCurrency(item.precioUnitario)}</span>
                                <span style="color: #667eea; font-weight: 600;">Subtotal: ${Utils.formatCurrency(item.subtotal)}</span>
                            </div>
                        `;
                    }).join('')}
                </div>
            </div>

            <div class="detail-section">
                <div class="detail-item" style="background: #f7fafc; padding: 15px; border-radius: 8px;">
                    <strong style="font-size: 18px;">Total:</strong>
                    <span style="font-size: 24px; color: #667eea; font-weight: 700;">${Utils.formatCurrency(this.selectedCart.total)}</span>
                </div>
            </div>

            <div class="detail-section">
                <h3>Acciones del Operario</h3>
                <div class="state-controls">
                    ${this.selectedCart.estado === 'ABIERTO' ? `
                        <button class="btn-close-cart" onclick="OperatorController.closeCart()">
                            Cerrar Carrito
                        </button>
                        <button class="btn-abandon" onclick="OperatorController.abandonCart()">
                            Marcar Abandonado
                        </button>
                    ` : ''}
                    ${this.selectedCart.estado === 'ABANDONADO' ? `
                        <button class="btn-reactivate" onclick="OperatorController.reactivateCart()">
                            Reactivar Carrito
                        </button>
                    ` : ''}
                    ${this.selectedCart.estado === 'CERRADO' ? `
                        <p style="color: #718096; text-align: center; padding: 20px;">
                            Este carrito está cerrado y no se pueden realizar más acciones.
                        </p>
                    ` : ''}
                </div>
            </div>
        `;

        panel.classList.remove('hidden');
    },

    closeDetailPanel() {
        const panel = document.getElementById('orderDetailPanel');
        panel.classList.add('hidden');
        this.selectedCart = null;
    },

    async closeCart() {
        if (!confirm('¿Está seguro de cerrar este carrito? Esta acción marca el carrito como procesado.')) {
            return;
        }

        try {
            // Note: There's no endpoint to close a cart in the current API
            // In a real implementation, you would call something like:
            // PUT /api/v1/carritos/{id}/cerrar

            Utils.showToast('Funcionalidad no disponible: Se requiere endpoint para cerrar carritos', 'warning');

            // Mock implementation for demonstration
            this.selectedCart.estado = 'CERRADO';
            this.renderOrderDetail();
            this.loadOrders(); // Refresh the list

            Utils.showToast('Carrito cerrado correctamente', 'success');

        } catch (error) {
            Utils.showToast(`Error al cerrar carrito: ${error.message}`, 'error');
        }
    },

    async abandonCart() {
        if (!confirm('¿Está seguro de marcar este carrito como abandonado? El stock será liberado.')) {
            return;
        }

        try {
            // Note: There's no endpoint to manually abandon a cart in the current API
            // The system does it automatically via scheduled job
            // In a real implementation, you might have:
            // PUT /api/v1/carritos/{id}/abandonar

            Utils.showToast('Funcionalidad no disponible: Se requiere endpoint para abandonar carritos', 'warning');

            // Mock implementation for demonstration
            this.selectedCart.estado = 'ABANDONADO';
            this.renderOrderDetail();
            this.loadOrders(); // Refresh the list

            Utils.showToast('Carrito marcado como abandonado y stock liberado', 'success');

        } catch (error) {
            Utils.showToast(`Error al abandonar carrito: ${error.message}`, 'error');
        }
    },

    async reactivateCart() {
        if (!confirm('¿Está seguro de reactivar este carrito?')) {
            return;
        }

        try {
            // Note: There's no endpoint to reactivate a cart in the current API
            // In a real implementation, you would call something like:
            // PUT /api/v1/carritos/{id}/reactivar

            Utils.showToast('Funcionalidad no disponible: Se requiere endpoint para reactivar carritos', 'warning');

            // Mock implementation for demonstration
            this.selectedCart.estado = 'ABIERTO';
            this.renderOrderDetail();
            this.loadOrders(); // Refresh the list

            Utils.showToast('Carrito reactivado correctamente', 'success');

        } catch (error) {
            Utils.showToast(`Error al reactivar carrito: ${error.message}`, 'error');
        }
    }
};
