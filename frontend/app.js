// Main Application Controller
const App = {
    currentView: 'client',

    init() {
        console.log('Iniciando Sistema de Carrito Arka...');

        // Initialize controllers
        ClientController.init();
        OperatorController.init();

        // Setup view switching
        this.setupViewSwitching();

        // Show initial view
        this.showView('client');

        // Auto-load cart for client 1 on start
        setTimeout(() => {
            ClientController.loadCart();
        }, 500);

        // Show welcome message
        Utils.showToast('Bienvenido al Sistema de Carrito Arka', 'success');

        console.log('Sistema iniciado correctamente');
        console.log('API Base URL:', API_CONFIG.BASE_URL);
    },

    setupViewSwitching() {
        document.getElementById('btnViewClient').addEventListener('click', () => {
            this.showView('client');
        });

        document.getElementById('btnViewOperator').addEventListener('click', () => {
            this.showView('operator');
        });
    },

    showView(viewName) {
        // Update current view
        this.currentView = viewName;

        // Hide all views
        document.querySelectorAll('.view').forEach(view => {
            view.classList.remove('active');
        });

        // Show selected view
        if (viewName === 'client') {
            document.getElementById('clientView').classList.add('active');
            document.getElementById('btnViewClient').classList.add('active');
            document.getElementById('btnViewOperator').classList.remove('active');
        } else if (viewName === 'operator') {
            document.getElementById('operatorView').classList.add('active');
            document.getElementById('btnViewOperator').classList.add('active');
            document.getElementById('btnViewClient').classList.remove('active');

            // Load orders when switching to operator view
            OperatorController.loadOrders();
        }
    }
};

// Initialize app when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    App.init();
});

// Global error handler
window.addEventListener('error', (event) => {
    console.error('Global error:', event.error);
    Utils.showToast('Error inesperado en la aplicación', 'error');
});

// Handle unhandled promise rejections
window.addEventListener('unhandledrejection', (event) => {
    console.error('Unhandled promise rejection:', event.reason);
    Utils.showToast('Error en operación asíncrona', 'error');
});
