const API_URL = '/api';
let currentUser = null;

document.addEventListener('DOMContentLoaded', () => {
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');

    if (!token || !userStr) {
        window.location.href = 'index.html';
        return;
    }

    currentUser = JSON.parse(userStr);
    document.getElementById('userNameDisplay').textContent = currentUser.username;

    // Initial Load - Dashboard Home
    loadContent('dashboard-home');

    // Logout
    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = 'index.html';
    });

    // Navigation
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const page = e.target.getAttribute('data-page');
            document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
            e.target.classList.add('active');
            loadContent(page);
        });
    });
});

async function loadContent(page) {
    const contentDiv = document.getElementById('mainContent');
    contentDiv.innerHTML = '<div class="text-center mt-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Loading...</span></div></div>';

    switch (page) {
        case 'dashboard-home':
            await renderDashboardHome(contentDiv);
            break;
        case 'medicines':
            await renderMedicines(contentDiv);
            break;
        case 'suppliers':
            await renderSuppliers(contentDiv);
            break;
        case 'billing':
            cart = []; // Reset cart
            await renderBilling(contentDiv);
            break;
        case 'customers':
            container.innerHTML = '<h2>Customers</h2><p>Customer management...</p>'; // Placeholder
            break;
        case 'reports':
            await renderReports(contentDiv);
            break;
    }
}

async function renderDashboardHome(container) {
    // Determine user role and fetch appropriate quick stats
    // For now static content
    container.innerHTML = `
        <h2>Dashboard</h2>
        <div class="row mt-4">
            <div class="col-md-4">
                <div class="card p-3 mb-3 bg-primary text-white">
                    <h5>Total Medicines</h5>
                    <h3 id="totalMedicines">Loading...</h3>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card p-3 mb-3 bg-danger text-white">
                    <h5>Low Stock Alerts</h5>
                    <h3 id="lowStockCount">Loading...</h3>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card p-3 mb-3 bg-success text-white">
                    <h5>Today's Sales</h5>
                    <h3 id="todaySales">Loading...</h3>
                </div>
            </div>
        </div>
    `;

    // Fetch stats
    try {
        const headers = getHeaders();
        // Parallel fetch for demo
        // In real app maybe a single dashboard endpoint
        const [medsRes, lowStockRes, salesRes] = await Promise.all([
            fetch(`${API_URL}/medicines`, { headers }),
            fetch(`${API_URL}/medicines/low-stock?threshold=10`, { headers }),
            fetch(`${API_URL}/sales/report?startDate=${new Date().toISOString().split('T')[0]}&endDate=${new Date().toISOString().split('T')[0]}`, { headers })
            // Note: date format might need adjustment based on backend parsing
        ]);

        if (medsRes.ok) {
            const meds = await medsRes.json();
            document.getElementById('totalMedicines').textContent = meds.length;
        }
        if (lowStockRes.ok) {
            const low = await lowStockRes.json();
            document.getElementById('lowStockCount').textContent = low.length;
        }
        if (salesRes.ok) {
            const sales = await salesRes.json();
            const total = sales.reduce((acc, sale) => acc + sale.totalAmount, 0);
            document.getElementById('todaySales').textContent = '₹' + total.toFixed(2);
        }

    } catch (e) {
        console.error("Error loading dashboard stats", e);
    }
}

async function renderMedicines(container) {
    container.innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2>Medicine Inventory</h2>
            <button class="btn btn-primary" onclick="showAddMedicineModal()">Add Medicine</button>
        </div>
        <table class="table table-striped table-hover">
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Batch</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Qty</th>
                    <th>Expiry</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody id="medicineTableBody">
                <tr><td colspan="7" class="text-center">Loading...</td></tr>
            </tbody>
        </table>
    `;

    try {
        const response = await fetch(`${API_URL}/medicines`, { headers: getHeaders() });
        const medicines = await response.json();

        const tbody = document.getElementById('medicineTableBody');
        tbody.innerHTML = '';

        medicines.forEach(m => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${m.name}</td>
                <td>${m.batchNumber}</td>
                <td>${m.category}</td>
                <td>₹${m.price}</td>
                <td><span class="badge ${m.quantity < 10 ? 'bg-danger' : 'bg-success'}">${m.quantity}</span></td>
                <td>${m.expiryDate}</td>
                <td>
                    <button class="btn btn-sm btn-info text-white" onclick="editMedicine(${m.id})">Edit</button>
                    <button class="btn btn-sm btn-danger" onclick="deleteMedicine(${m.id})">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        });

    } catch (e) {
        container.innerHTML += `<div class="alert alert-danger">Error loading medicines</div>`;
    }
}

// --- Suppliers ---
async function renderSuppliers(container) {
    container.innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2>Suppliers</h2>
            <button class="btn btn-primary" onclick="showAddSupplierModal()">Add Supplier</button>
        </div>
        <table class="table table-striped table-hover">
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Contact</th>
                    <th>Email</th>
                    <th>Address</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody id="supplierTableBody">
                <tr><td colspan="5" class="text-center">Loading...</td></tr>
            </tbody>
        </table>
    `;

    try {
        const response = await fetch(`${API_URL}/suppliers`, { headers: getHeaders() });
        const suppliers = await response.json();

        const tbody = document.getElementById('supplierTableBody');
        tbody.innerHTML = '';

        suppliers.forEach(s => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${s.name}</td>
                <td>${s.contactNumber}</td>
                <td>${s.email || '-'}</td>
                <td>${s.address || '-'}</td>
                <td>
                    <button class="btn btn-sm btn-info text-white" onclick="editSupplier(${s.id})">Edit</button>
                    <button class="btn btn-sm btn-danger" onclick="deleteSupplier(${s.id})">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        });

    } catch (e) {
        container.innerHTML += `<div class="alert alert-danger">Error loading suppliers</div>`;
    }
}

function getHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + localStorage.getItem('token')
    };
}

// --- Medicine Actions ---
let medicineModal;
let supplierModal;

window.showAddMedicineModal = () => {
    document.getElementById('medicineForm').reset();
    document.getElementById('medicineId').value = '';
    document.getElementById('medicineModalLabel').textContent = 'Add Medicine';
    if (!medicineModal) medicineModal = new bootstrap.Modal(document.getElementById('medicineModal'));
    medicineModal.show();
};

window.saveMedicine = async () => {
    const id = document.getElementById('medicineId').value;
    const medicine = {
        name: document.getElementById('medName').value,
        batchNumber: document.getElementById('medBatch').value,
        category: document.getElementById('medCategory').value,
        expiryDate: document.getElementById('medExpiry').value,
        price: parseFloat(document.getElementById('medPrice').value),
        quantity: parseInt(document.getElementById('medQty').value)
    };

    const method = id ? 'PUT' : 'POST';
    const url = id ? `${API_URL}/medicines/${id}` : `${API_URL}/medicines`;

    if (id) medicine.id = id;

    try {
        const res = await fetch(url, {
            method: method,
            headers: getHeaders(),
            body: JSON.stringify(medicine)
        });

        if (res.ok) {
            medicineModal.hide();
            loadContent('medicines'); // Reload
        } else {
            alert('Failed to save medicine');
        }
    } catch (e) {
        console.error(e);
    }
};

window.editMedicine = async (id) => {
    try {
        const res = await fetch(`${API_URL}/medicines/${id}`, { headers: getHeaders() });
        const m = await res.json();

        document.getElementById('medicineId').value = m.id;
        document.getElementById('medName').value = m.name;
        document.getElementById('medBatch').value = m.batchNumber;
        document.getElementById('medCategory').value = m.category;
        document.getElementById('medExpiry').value = m.expiryDate;
        document.getElementById('medPrice').value = m.price;
        document.getElementById('medQty').value = m.quantity;

        document.getElementById('medicineModalLabel').textContent = 'Edit Medicine';
        if (!medicineModal) medicineModal = new bootstrap.Modal(document.getElementById('medicineModal'));
        medicineModal.show();
    } catch (e) { console.error(e); }
};

window.deleteMedicine = async (id) => {
    if (confirm('Are you sure?')) {
        await fetch(`${API_URL}/medicines/${id}`, { method: 'DELETE', headers: getHeaders() });
        loadContent('medicines');
    }
};

// --- Supplier Actions ---

window.showAddSupplierModal = () => {
    document.getElementById('supplierForm').reset();
    document.getElementById('supplierId').value = '';
    document.getElementById('supplierModalLabel').textContent = 'Add Supplier';
    if (!supplierModal) supplierModal = new bootstrap.Modal(document.getElementById('supplierModal'));
    supplierModal.show();
};

window.saveSupplier = async () => {
    const id = document.getElementById('supplierId').value;
    const supplier = {
        name: document.getElementById('supName').value,
        contactNumber: document.getElementById('supContact').value,
        email: document.getElementById('supEmail').value,
        address: document.getElementById('supAddress').value
    };

    const method = id ? 'PUT' : 'POST';
    const url = id ? `${API_URL}/suppliers/${id}` : `${API_URL}/suppliers`;

    if (id) supplier.id = id;

    try {
        const res = await fetch(url, {
            method: method,
            headers: getHeaders(),
            body: JSON.stringify(supplier)
        });

        if (res.ok) {
            supplierModal.hide();
            loadContent('suppliers');
        } else {
            alert('Failed to save supplier');
        }
    } catch (e) { console.error(e); }
};

window.editSupplier = async (id) => {
    try {
        const res = await fetch(`${API_URL}/suppliers/${id}`, { headers: getHeaders() });
        const s = await res.json();

        document.getElementById('supplierId').value = s.id;
        document.getElementById('supName').value = s.name;
        document.getElementById('supContact').value = s.contactNumber;
        document.getElementById('supEmail').value = s.email;
        document.getElementById('supAddress').value = s.address;

        document.getElementById('supplierModalLabel').textContent = 'Edit Supplier';
        if (!supplierModal) supplierModal = new bootstrap.Modal(document.getElementById('supplierModal'));
        supplierModal.show();
    } catch (e) { console.error(e); }
};

window.deleteSupplier = async (id) => {
    if (confirm('Delete supplier?')) {
        await fetch(`${API_URL}/suppliers/${id}`, { method: 'DELETE', headers: getHeaders() });
        loadContent('suppliers');
    }
};

// --- Billing ---
let cart = [];

async function renderBilling(container) {
    container.innerHTML = `
        <h2>New Sale</h2>
        <div class="row">
            <div class="col-md-5">
                <div class="card p-3">
                    <h5>Add Items</h5>
                    <div class="mb-3">
                        <label>Select Medicine</label>
                        <select class="form-select" id="billingMedSelect"></select>
                    </div>
                    <div class="mb-3">
                        <label>Quantity</label>
                        <input type="number" class="form-control" id="billingQty" value="1" min="1">
                    </div>
                    <button class="btn btn-primary w-100" onclick="addToCart()">Add to Cart</button>
                    
                    <hr>
                    <h5>Customer Details</h5>
                    <div class="mb-3">
                        <label>Customer Name</label>
                        <input type="text" class="form-control" id="billingCustName">
                    </div>
                    <div class="mb-3">
                        <label>Phone Number</label>
                        <input type="text" class="form-control" id="billingCustPhone">
                    </div>
                </div>
            </div>
            <div class="col-md-7">
                <div class="card p-3">
                    <h5>Bill Items</h5>
                    <table class="table table-bordered">
                        <thead>
                            <tr>
                                <th>Medicine</th>
                                <th>Price</th>
                                <th>Qty</th>
                                <th>Total</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody id="cartTableBody"></tbody>
                    </table>
                    <div class="d-flex justify-content-end">
                        <h4>Total: ₹<span id="cartTotal">0.00</span></h4>
                    </div>
                    <button class="btn btn-success w-100 mt-3" onclick="processSale()">Generate Bill</button>
                </div>
            </div>
        </div>
    `;

    // Load medicines for dropdown
    try {
        const res = await fetch(`${API_URL}/medicines`, { headers: getHeaders() });
        const meds = await res.json();
        const select = document.getElementById('billingMedSelect');
        meds.forEach(m => {
            if (m.quantity > 0) {
                const opt = document.createElement('option');
                opt.value = m.id;
                opt.text = `${m.name} (Stock: ${m.quantity}) - ₹${m.price}`;
                opt.dataset.price = m.price;
                opt.dataset.name = m.name;
                select.appendChild(opt);
            }
        });
    } catch (e) { console.error(e); }
}

window.addToCart = () => {
    const select = document.getElementById('billingMedSelect');
    const selectedOpt = select.options[select.selectedIndex];

    if (!selectedOpt) return;

    const medId = selectedOpt.value;
    const name = selectedOpt.dataset.name;
    const price = parseFloat(selectedOpt.dataset.price);
    const qty = parseInt(document.getElementById('billingQty').value);

    const existingItem = cart.find(i => i.medicineId === medId);
    if (existingItem) {
        existingItem.quantity += qty;
    } else {
        cart.push({ medicineId: medId, name, price, quantity: qty });
    }
    updateCartUI();
};

function updateCartUI() {
    const tbody = document.getElementById('cartTableBody');
    tbody.innerHTML = '';
    let total = 0;

    cart.forEach((item, index) => {
        const itemTotal = item.price * item.quantity;
        total += itemTotal;
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${item.name}</td>
            <td>${item.price}</td>
            <td>${item.quantity}</td>
            <td>${itemTotal.toFixed(2)}</td>
            <td><button class="btn btn-sm btn-danger" onclick="removeFromCart(${index})">X</button></td>
        `;
        tbody.appendChild(tr);
    });

    document.getElementById('cartTotal').textContent = total.toFixed(2);
}

window.removeFromCart = (index) => {
    cart.splice(index, 1);
    updateCartUI();
};

window.processSale = async () => {
    if (cart.length === 0) {
        alert("Cart is empty!");
        return;
    }

    const custName = document.getElementById('billingCustName').value;
    const custPhone = document.getElementById('billingCustPhone').value;

    let customerId = null;

    // Simple customer creation/lookup logic
    if (custName && custPhone) {
        try {
            // Check existence logic skipped for brevity, just create/update
            const custRes = await fetch(`${API_URL}/customers`, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify({ name: custName, phoneNumber: custPhone })
            });
            const cust = await custRes.json();
            customerId = cust.id;
        } catch (e) {
            console.error("Customer error", e);
        }
    }

    const saleData = {
        customerId: customerId,
        items: cart.map(i => ({ medicineId: i.medicineId, quantity: i.quantity }))
    };

    try {
        const res = await fetch(`${API_URL}/sales`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(saleData)
        });

        if (res.ok) {
            alert('Sale Successful!');
            cart = [];
            updateCartUI();
            document.getElementById('billingCustName').value = '';
            document.getElementById('billingCustPhone').value = '';
            // Ideally print invoice here or download PDF
        } else {
            alert('Sale Failed');
        }
    } catch (e) {
        console.error(e);
        alert('Error processing sale');
    }
};

// --- Reports ---
async function renderReports(container) {
    container.innerHTML = `
        <h2>Reports</h2>
        <div class="row mt-4">
            <div class="col-md-6">
                <div class="card p-3">
                    <h5>Sales Report</h5>
                    <div class="mb-3">
                        <label>Start Date</label>
                        <input type="date" id="repStartDate" class="form-control">
                    </div>
                    <div class="mb-3">
                        <label>End Date</label>
                        <input type="date" id="repEndDate" class="form-control">
                    </div>
                    <button class="btn btn-primary" onclick="generateSalesReport()">Generate</button>
                    <div class="mt-3" id="salesReportResult"></div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="card p-3">
                    <h5>Inventory Alerts</h5>
                    <button class="btn btn-warning mb-2" onclick="showLowStock()">Show Low Stock</button>
                    <button class="btn btn-danger" onclick="showExpired()">Show Expired</button>
                    <div class="mt-3" id="inventoryAlertResult"></div>
                </div>
            </div>
        </div>
    `;
}

window.generateSalesReport = async () => {
    const start = document.getElementById('repStartDate').value;
    const end = document.getElementById('repEndDate').value;

    try {
        const res = await fetch(`${API_URL}/sales/report?startDate=${start}&endDate=${end}`, { headers: getHeaders() });
        const sales = await res.json();

        let html = '<table class="table table-sm mt-2"><thead><tr><th>ID</th><th>Date</th><th>Amount</th></tr></thead><tbody>';
        let total = 0;
        sales.forEach(s => {
            total += s.totalAmount;
            html += `<tr><td>${s.id}</td><td>${new Date(s.saleDate).toLocaleDateString()}</td><td>${s.totalAmount.toFixed(2)}</td></tr>`;
        });
        html += `</tbody><tfoot><tr><th colspan="2">Total</th><th>${total.toFixed(2)}</th></tr></tfoot></table>`;

        document.getElementById('salesReportResult').innerHTML = html;

    } catch (e) { console.error(e); }
};

window.showLowStock = async () => {
    try {
        const res = await fetch(`${API_URL}/medicines/low-stock?threshold=10`, { headers: getHeaders() });
        const meds = await res.json();
        renderAlertTable(meds, 'Low Stock Medicines');
    } catch (e) { console.error(e); }
};

window.showExpired = async () => {
    try {
        const res = await fetch(`${API_URL}/medicines/expired`, { headers: getHeaders() });
        const meds = await res.json();
        renderAlertTable(meds, 'Expired Medicines');
    } catch (e) { console.error(e); }
};

function renderAlertTable(data, title) {
    let html = `<h6>${title}</h6><ul class="list-group">`;
    if (data.length === 0) html += '<li class="list-group-item">No items found</li>';
    data.forEach(m => {
        html += `<li class="list-group-item d-flex justify-content-between align-items-center">
                    ${m.name} 
                    <span class="badge bg-primary rounded-pill">${m.quantity}</span>
                 </li>`;
    });
    html += '</ul>';
    document.getElementById('inventoryAlertResult').innerHTML = html;
}
