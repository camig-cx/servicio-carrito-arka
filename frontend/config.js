// API Configuration
const API_CONFIG = {
    // Servicio de Carrito (puerto 8081)
    BASE_URL: 'http://localhost:8081',

    // Servicio de Inventario (puerto 8080)
    // Nota: Actualmente solo tiene endpoint GET /api/v1/productos/{id}
    // No existe endpoint para listar todos los productos
    INVENTARIO_URL: 'http://localhost:8080',

    ENDPOINTS: {
        // Cart endpoints (servicio-carrito-arka)
        ADD_ITEM: '/api/v1/carritos/agregar',
        GET_CART: '/api/v1/carritos',
        GET_CART_BY_CLIENT: '/api/v1/carritos/cliente',
        UPDATE_ITEM: '/api/v1/carritos',
        DELETE_ITEM: '/api/v1/carritos',
        DELETE_CART: '/api/v1/carritos',

        // Diagnostic endpoints (for getting products)
        DIAGNOSTICS: '/api/v1/diagnostics',
        HEALTH_DB: '/api/v1/diagnostics/health/database',

        // Inventario endpoints (servicio-inventario)
        GET_PRODUCT: '/api/v1/productos' // + /{id}
    },
    TIMEOUT: 5000
};

// Mock Products (since there's no product listing endpoint)
const MOCK_PRODUCTS = [
    { id: 1, nombre: 'Laptop HP', precio: 1200.00, stock: 10 },
    { id: 2, nombre: 'Mouse Logitech', precio: 25.00, stock: 50 },
    { id: 3, nombre: 'Teclado Mecánico', precio: 85.00, stock: 5 },
    { id: 4, nombre: 'Monitor Samsung 24"', precio: 320.00, stock: 15 },
    { id: 5, nombre: 'Webcam HD', precio: 45.00, stock: 0 },
    { id: 6, nombre: 'Auriculares Sony', precio: 65.00, stock: 8 },
    { id: 7, nombre: 'Disco SSD 1TB', precio: 110.00, stock: 20 },
    { id: 8, nombre: 'RAM 16GB DDR4', precio: 75.00, stock: 12 },
    { id: 9, nombre: 'Mousepad RGB', precio: 15.00, stock: 30 },
    { id: 10, nombre: 'Hub USB-C', precio: 35.00, stock: 3 }
];

// Utility Functions
const Utils = {
    formatCurrency(amount) {
        return new Intl.NumberFormat('es-MX', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    },

    formatDate(dateString) {
        return new Date(dateString).toLocaleString('es-MX', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    },

    async fetchAPI(url, options = {}) {
        try {
            const response = await fetch(url, {
                ...options,
                headers: {
                    'Content-Type': 'application/json',
                    ...options.headers
                }
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.mensaje || `HTTP ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },

    showToast(message, type = 'info') {
        const container = document.getElementById('toastContainer');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;

        const icons = {
            success: '✓',
            error: '✗',
            warning: '⚠',
            info: 'ℹ'
        };

        toast.innerHTML = `
            <span class="toast-icon">${icons[type]}</span>
            <span class="toast-message">${message}</span>
        `;

        container.appendChild(toast);

        setTimeout(() => {
            toast.style.animation = 'slideIn 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }
};
