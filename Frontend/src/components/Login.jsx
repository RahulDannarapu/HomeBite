
import { useState } from 'react';
import './Login.css';
import { loginUser } from '../services/api';

function Login({ onRegisterClick, onContinueClick }) {
  const [formData, setFormData] = useState({
    email: '',
    password: ''
  });

  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [showSuccessModal, setShowSuccessModal] = useState(false);
  const [loggedInUser, setLoggedInUser] = useState(null);

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData(previous => ({
      ...previous,
      [name]: value
    }));

    setErrorMessage('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');

    try {
      setSubmitting(true);

      const loginData = {
        email: formData.email.trim(),
        password: formData.password
      };

      const response = await loginUser(loginData);

      if (!response?.token || !response?.user) {
        throw new Error('Invalid login response from server.');
      }

      // Store JWT token for authenticated API requests
      sessionStorage.setItem('token', response.token);
      localStorage.setItem('homebiteUser', JSON.stringify(response.user));

      // Store only the user details in React state
      setLoggedInUser(response.user);
      setShowSuccessModal(true);

    } catch (error) {
      sessionStorage.removeItem('token');
      setErrorMessage(error.message || 'Invalid email or password.');
    } finally {
      setSubmitting(false);
    }
  }

  function handleContinue() {
    setShowSuccessModal(false);

    if (onContinueClick) {
      onContinueClick(loggedInUser);
    }
  }

  const welcomeMessage = {
    CUSTOMER: 'You are now ready to enjoy delicious homemade food.',
    ADMIN: 'Welcome to the HomeBite Admin Dashboard.',
    DELIVERY_PARTNER: 'Welcome to the HomeBite Delivery Partner Dashboard.'
  };

  return (
    <div className="login-page">
      <div className="login-card">

        <div className="login-header">
          <span className="login-icon">🍲</span>
          <h1>Welcome Back!</h1>
          <p>Login to enjoy your favourite homemade food.</p>
        </div>

        <form onSubmit={handleSubmit}>

          <label htmlFor="login-email">Email Address</label>
          <input
            id="login-email"
            type="email"
            name="email"
            placeholder="Enter your email"
            value={formData.email}
            onChange={handleChange}
            required
          />

          <label htmlFor="login-password">Password</label>
          <input
            id="login-password"
            type="password"
            name="password"
            placeholder="Enter your password"
            value={formData.password}
            onChange={handleChange}
            required
          />

          {errorMessage && (
            <p className="login-error" role="alert">
              {errorMessage}
            </p>
          )}

          <button
            type="submit"
            className="login-submit-button"
            disabled={submitting}
          >
            {submitting ? 'Logging in...' : 'Login'}
          </button>

        </form>

        <p className="login-footer">
          Don't have an account?
          <button type="button" onClick={onRegisterClick}>
            Register
          </button>
        </p>

      </div>

      {showSuccessModal && (
        <div className="login-modal-overlay">
          <div className="login-success-modal">

            <div className="success-icon">✓</div>

            <h2>Login Successful!</h2>

            <p>
              Welcome, {loggedInUser?.name || 'HomeBite User'}!
            </p>

            <p>
              {welcomeMessage[loggedInUser?.role] ||
                'Welcome to HomeBite.'}
            </p>

            <button
              type="button"
              className="continue-button"
              onClick={handleContinue}
            >
              Continue
            </button>

          </div>
        </div>
      )}

    </div>
  );
}

export default Login;
