// Client View Controller
const ClientController = {
    currentCart: null,
    products: MOCK_PRODUCTS,

    init() {
        this.setupEventListeners();
        this.loadProducts();
    },

    setupEventListeners() {
        // Search products
        document.getElementById('btnSearch').addEventListener('click', () => {
            const searchTerm = document.getElementById('searchProduct').value;
            this.searchProducts(searchTerm);
        });

        document.getElementById('searchProduct').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                const searchTerm = document.getElementById('searchProduct').value;
                this.searchProducts(searchTerm);
            }
        });

        // Load cart
        document.getElementById('btnLoadCart').addEventListener('click', () => {
            this.loadCart();
        });

        // Checkout
        document.getElementById('btnCheckout').addEventListener('click', () => {
            this.checkout();
        });
    },

    loadProducts(filter = '') {
        const productList = document.getElementById('productList');
        const filteredProducts = this.products.filter(p =>
            p.nombre.toLowerCase().includes(filter.toLowerCase())
        );

        if (filteredProducts.length === 0) {
            productList.innerHTML = '<p class="text-center" style="color: #a0aec0; padding: 40px;">No se encontraron productos</p>';
            return;
        }

        productList.innerHTML = filteredProducts.map(product => `
            <div class="product-card">
                <div class="product-info">
                    <h3>${product.nombre}</h3>
                    <div class="product-price">${Utils.formatCurrency(product.precio)}</div>
                    <span class="product-stock ${this.getStockClass(product.stock)}">
                        ${this.getStockLabel(product.stock)}
                    </span>
                </div>
                <div class="product-actions">
                    <input type="number"
                           id="qty-${product.id}"
                           value="1"
                           min="1"
                           max="${product.stock || 0}"
                           ${product.stock === 0 ? 'disabled' : ''}>
                    <button onclick="ClientController.addToCart(${product.id})"
                            ${product.stock === 0 ? 'disabled' : ''}>
                        Agregar
                    </button>
                </div>
            </div>
        `).join('');
    },

    searchProducts(term) {
        this.loadProducts(term);
    },

    getStockClass(stock) {
        if (stock === 0) return 'out-of-stock';
        if (stock <= 5) return 'low-stock';
        return 'in-stock';
    },

    getStockLabel(stock) {
        if (stock === 0) return 'Sin stock';
        if (stock <= 5) return `Solo ${stock} disponibles`;
        return `${stock} en stock`;
    },

    async addToCart(productId) {
        const clientId = document.getElementById('clientId').value;
        const quantityInput = document.getElementById(`qty-${productId}`);
        const cantidad = parseInt(quantityInput.value);

        if (!clientId || clientId < 1) {
            Utils.showToast('Por favor ingrese un ID de cliente válido', 'error');
            return;
        }

        if (!cantidad || cantidad < 1) {
            Utils.showToast('La cantidad debe ser mayor a 0', 'error');
            return;
        }

        try {
            const url = `${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.ADD_ITEM}`;
            const data = await Utils.fetchAPI(url, {
                method: 'POST',
                body: JSON.stringify({
                    clienteId: parseInt(clientId),
                    productoId: productId,
                    cantidad: cantidad
                })
            });

            // Display stock messages
            this.displayStockMessages(data.mensajesStock);

            // Update cart display
            this.currentCart = data.carrito;
            this.renderCart();

            // Show success message
            if (data.stockCompleto) {
                Utils.showToast('Producto agregado al carrito', 'success');
            } else {
                Utils.showToast('Producto agregado con stock limitado', 'warning');
            }

            // Reset quantity input
            quantityInput.value = 1;

        } catch (error) {
            Utils.showToast(`Error al agregar producto: ${error.message}`, 'error');
        }
    },

    async loadCart() {
        const clientId = document.getElementById('clientId').value;

        if (!clientId || clientId < 1) {
            Utils.showToast('Por favor ingrese un ID de cliente válido', 'error');
            return;
        }

        try {
            const url = `${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.GET_CART_BY_CLIENT}/${clientId}`;
            const cart = await Utils.fetchAPI(url);

            this.currentCart = cart;
            this.renderCart();
            Utils.showToast('Carrito cargado correctamente', 'success');

        } catch (error) {
            // If cart not found, show empty cart
            if (error.message.includes('404') || error.message.includes('no encontrado')) {
                this.currentCart = null;
                this.renderCart();
                Utils.showToast('No hay carrito activo para este cliente', 'info');
            } else {
                Utils.showToast(`Error al cargar carrito: ${error.message}`, 'error');
            }
        }
    },

    renderCart() {
        const cartInfo = document.getElementById('cartInfo');
        const cartItems = document.getElementById('cartItems');
        const cartTotal = document.getElementById('cartTotal');
        const btnCheckout = document.getElementById('btnCheckout');

        if (!this.currentCart || !this.currentCart.items || this.currentCart.items.length === 0) {
            cartInfo.innerHTML = '<p class="empty-cart">Carrito vacío</p>';
            cartItems.innerHTML = '';
            cartTotal.textContent = '$0.00';
            btnCheckout.disabled = true;
            return;
        }

        // Render cart info
        cartInfo.innerHTML = `
            <p><strong>Carrito ID:</strong> ${this.currentCart.id}</p>
            <p><strong>Cliente ID:</strong> ${this.currentCart.clienteId}</p>
            <p><strong>Estado:</strong> <span class="cart-status ${this.currentCart.estado}">${this.currentCart.estado}</span></p>
            <p><strong>Última actualización:</strong> ${Utils.formatDate(this.currentCart.fechaActualizacion)}</p>
        `;

        // Render cart items
        cartItems.innerHTML = this.currentCart.items.map(item => {
            const product = this.products.find(p => p.id === item.productoId);
            const productName = product ? product.nombre : `Producto #${item.productoId}`;

            return `
                <div class="cart-item">
                    <div class="cart-item-info">
                        <h4>${productName}</h4>
                        <div class="item-details">
                            ${Utils.formatCurrency(item.precioUnitario)} × ${item.cantidad} =
                            <strong>${Utils.formatCurrency(item.subtotal)}</strong>
                        </div>
                    </div>
                    <div class="cart-item-actions">
                        <div class="quantity-control">
                            <button onclick="ClientController.updateQuantity(${item.id}, ${item.cantidad - 1})"
                                    ${item.cantidad <= 1 ? 'disabled' : ''}>-</button>
                            <span>${item.cantidad}</span>
                            <button onclick="ClientController.updateQuantity(${item.id}, ${item.cantidad + 1})">+</button>
                        </div>
                        <button class="btn-remove" onclick="ClientController.removeItem(${item.id})">
                            Eliminar
                        </button>
                    </div>
                </div>
            `;
        }).join('');

        // Render total
        cartTotal.textContent = Utils.formatCurrency(this.currentCart.total);

        // Enable checkout if cart has items and is open
        btnCheckout.disabled = this.currentCart.estado !== 'ABIERTO';
    },

    async updateQuantity(itemId, newQuantity) {
        if (newQuantity < 1) return;

        try {
            const url = `${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.UPDATE_ITEM}/${this.currentCart.id}/items`;
            const data = await Utils.fetchAPI(url, {
                method: 'PUT',
                body: JSON.stringify({
                    itemId: itemId,
                    nuevaCantidad: newQuantity
                })
            });

            // Display stock messages
            this.displayStockMessages(data.mensajesStock);

            // Update cart
            this.currentCart = data.carrito;
            this.renderCart();

            Utils.showToast('Cantidad actualizada', 'success');

        } catch (error) {
            Utils.showToast(`Error al actualizar cantidad: ${error.message}`, 'error');
        }
    },

    async removeItem(itemId) {
        if (!confirm('¿Está seguro de eliminar este producto del carrito?')) {
            return;
        }

        try {
            const url = `${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.DELETE_ITEM}/${this.currentCart.id}/items/${itemId}`;
            const data = await Utils.fetchAPI(url, {
                method: 'DELETE'
            });

            // Display stock messages
            this.displayStockMessages(data.mensajesStock);

            // Update cart
            this.currentCart = data.carrito;
            this.renderCart();

            Utils.showToast('Producto eliminado del carrito', 'success');

        } catch (error) {
            Utils.showToast(`Error al eliminar producto: ${error.message}`, 'error');
        }
    },

    displayStockMessages(messages) {
        const container = document.getElementById('stockMessages');

        if (!messages || messages.length === 0) {
            container.innerHTML = '';
            return;
        }

        container.innerHTML = `
            <h3 style="margin-bottom: 15px; color: #2d3748;">Información de Inventario</h3>
            ${messages.map(msg => {
                const product = this.products.find(p => p.id === msg.productoId);
                const productName = product ? product.nombre : `Producto #${msg.productoId}`;

                return `
                    <div class="stock-message ${msg.tipo}">
                        <strong>${productName}:</strong> ${msg.mensaje}
                        ${msg.cantidadSolicitada ? `<br><small>Solicitado: ${msg.cantidadSolicitada} | Asignado: ${msg.cantidadAsignada || 0}</small>` : ''}
                    </div>
                `;
            }).join('')}
        `;

        // Auto-hide after 10 seconds
        setTimeout(() => {
            container.innerHTML = '';
        }, 10000);
    },

    async checkout() {
        if (!this.currentCart || this.currentCart.items.length === 0) {
            Utils.showToast('El carrito está vacío', 'error');
            return;
        }

        if (!confirm(`¿Confirmar pedido por un total de ${Utils.formatCurrency(this.currentCart.total)}?`)) {
            return;
        }

        try {
            // In a real scenario, this would call an endpoint to process the order
            // For now, we'll just show a success message
            Utils.showToast('¡Pedido confirmado! El operario lo procesará pronto.', 'success');

            // Show order summary in a toast
            setTimeout(() => {
                Utils.showToast(
                    `Pedido #${this.currentCart.id} - Total: ${Utils.formatCurrency(this.currentCart.total)} - ${this.currentCart.items.length} items`,
                    'info'
                );
            }, 1000);

            // Note: In a real implementation, you would call an endpoint to create an order
            // and transition the cart to CERRADO state

        } catch (error) {
            Utils.showToast(`Error al procesar pedido: ${error.message}`, 'error');
        }
    }
};
