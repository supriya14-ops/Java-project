const API_URL = '/api/auth';

document.addEventListener('DOMContentLoaded', () => {
    // Check if already logged in
    if (localStorage.getItem('token')) {
        window.location.href = 'dashboard.html';
    }

    const loginForm = document.getElementById('loginForm');
    const signupForm = document.getElementById('signupForm');
    const showSignupBtn = document.getElementById('showSignup');
    const showLoginBtn = document.getElementById('showLogin');
    const alertMessage = document.getElementById('alertMessage');

    // Toggle forms
    showSignupBtn.addEventListener('click', (e) => {
        e.preventDefault();
        loginForm.classList.add('d-none');
        signupForm.classList.remove('d-none');
        alertMessage.classList.add('d-none');
    });

    showLoginBtn.addEventListener('click', (e) => {
        e.preventDefault();
        signupForm.classList.add('d-none');
        loginForm.classList.remove('d-none');
        alertMessage.classList.add('d-none');
    });

    // Login Handler
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;

        try {
            const response = await fetch(`${API_URL}/signin`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();

            if (response.ok) {
                localStorage.setItem('token', data.token);
                localStorage.setItem('user', JSON.stringify({
                    username: data.username,
                    email: data.email,
                    roles: data.roles
                }));
                window.location.href = 'dashboard.html';
            } else {
                showAlert(data.message || 'Login failed', 'danger');
            }
        } catch (error) {
            showAlert('An error occurred. Please try again.', 'danger');
            console.error(error);
        }
    });

    // Signup Handler
    signupForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('signupUsername').value;
        const email = document.getElementById('signupEmail').value;
        const password = document.getElementById('signupPassword').value;
        const isAdmin = document.getElementById('isAdmin').checked;

        const roles = isAdmin ? ['admin'] : ['pharmacist']; // Logic simplified for demo

        try {
            const response = await fetch(`${API_URL}/signup`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username, email, password, role: roles })
            });

            const data = await response.json();

            if (response.ok) {
                showAlert('Registration successful! Please login.', 'success');
                signupForm.reset();
                signupForm.classList.add('d-none');
                loginForm.classList.remove('d-none');
            } else {
                showAlert(data.message || 'Registration failed', 'danger');
            }
        } catch (error) {
            showAlert('An error occurred. Please try again.', 'danger');
            console.error(error);
        }
    });

    function showAlert(msg, type) {
        alertMessage.textContent = msg;
        alertMessage.className = `alert alert-${type}`;
        alertMessage.classList.remove('d-none');
    }
});
