
import { useState } from 'react';
import './Register.css';
import {
  registerUser,
  verifyRegistrationOtp
} from '../services/api';

function Register({ onLoginClick }) {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: ''
  });

  const [otp, setOtp] = useState('');
  const [otpStep, setOtpStep] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData(previous => ({
      ...previous,
      [name]: value
    }));

    setErrorMessage('');
  }

  // STEP 1: Send registration OTP
  async function handleSubmit(event) {
    event.preventDefault();

    setErrorMessage('');
    setSuccessMessage('');

    if (formData.password !== formData.confirmPassword) {
      setErrorMessage('Passwords do not match!');
      return;
    }

    if (formData.password.length < 8) {
      setErrorMessage('Password must contain at least 8 characters.');
      return;
    }

    if (!/^[0-9]{10}$/.test(formData.phone.trim())) {
      setErrorMessage('Please enter a valid 10-digit phone number.');
      return;
    }

    try {
      setSubmitting(true);

      const userData = {
        name: formData.name.trim(),
        email: formData.email.trim().toLowerCase(),
        phone: formData.phone.trim(),
        password: formData.password
      };

      const response = await registerUser(userData);

      setOtpStep(true);
      setSuccessMessage(
        typeof response === 'string'
          ? response
          : 'Verification OTP sent successfully. Please check your email.'
      );

    } catch (error) {
      setErrorMessage(
        error.message || 'Unable to send OTP. Please try again.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  // STEP 2: Verify OTP
  async function handleVerifyOtp(event) {
    event.preventDefault();

    setErrorMessage('');
    setSuccessMessage('');

    if (!/^[0-9]{6}$/.test(otp)) {
      setErrorMessage('Please enter a valid 6-digit OTP.');
      return;
    }

    try {
      setSubmitting(true);

      const response = await verifyRegistrationOtp({
        email: formData.email.trim().toLowerCase(),
        otp: otp.trim()
      });

      alert(
        typeof response === 'string'
          ? response
          : 'Email verified! Your HomeBite account has been created. Please login.'
      );

      if (onLoginClick) {
        onLoginClick();
      }

    } catch (error) {
      setErrorMessage(
        error.message || 'OTP verification failed. Please try again.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  // Resend OTP using the same registration details
  async function handleResendOtp() {
    setErrorMessage('');
    setSuccessMessage('');

    try {
      setSubmitting(true);

      const userData = {
        name: formData.name.trim(),
        email: formData.email.trim().toLowerCase(),
        phone: formData.phone.trim(),
        password: formData.password
      };

      const response = await registerUser(userData);

      setOtp('');

      setSuccessMessage(
        typeof response === 'string'
          ? response
          : 'A new OTP has been sent to your email.'
      );

    } catch (error) {
      setErrorMessage(
        error.message || 'Unable to resend OTP. Please try again.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  function handleBackToDetails() {
    setOtpStep(false);
    setOtp('');
    setErrorMessage('');
    setSuccessMessage('');
  }

  return (
    <div className="register-page">
      <div className="register-card">

        <div className="register-header">
          <span className="register-icon">🍲</span>

          <h1>
            {otpStep ? 'Verify Your Email' : 'Create Your Account'}
          </h1>

          <p>
            {otpStep
              ? 'Enter the verification code sent to your email.'
              : 'Join HomeBite and enjoy homemade goodness.'}
          </p>
        </div>

        {!otpStep ? (

          // REGISTRATION FORM
          <form onSubmit={handleSubmit}>

            <label>Full Name</label>
            <input
              type="text"
              name="name"
              placeholder="Enter your full name"
              value={formData.name}
              onChange={handleChange}
              maxLength={100}
              required
            />

            <label>Email Address</label>
            <input
              type="email"
              name="email"
              placeholder="Enter your email"
              value={formData.email}
              onChange={handleChange}
              maxLength={120}
              required
            />

            <label>Phone Number</label>
            <input
              type="tel"
              name="phone"
              placeholder="Enter your 10-digit phone number"
              value={formData.phone}
              onChange={handleChange}
              pattern="[0-9]{10}"
              maxLength={10}
              required
            />

            <label>Password</label>
            <input
              type="password"
              name="password"
              placeholder="Create a password"
              value={formData.password}
              onChange={handleChange}
              minLength={8}
              maxLength={72}
              required
            />

            <label>Confirm Password</label>
            <input
              type="password"
              name="confirmPassword"
              placeholder="Confirm your password"
              value={formData.confirmPassword}
              onChange={handleChange}
              minLength={8}
              maxLength={72}
              required
            />

            {errorMessage && (
              <p className="register-error" role="alert">
                {errorMessage}
              </p>
            )}

            <button
              type="submit"
              className="register-button"
              disabled={submitting}
            >
              {submitting ? 'Sending OTP...' : 'Send Verification OTP'}
            </button>

          </form>

        ) : (

          // OTP VERIFICATION FORM
          <form onSubmit={handleVerifyOtp}>

            <p className="register-otp-info">
              We've sent a six-digit verification code to:
              <strong> {formData.email}</strong>
            </p>

            <label>Email Verification OTP</label>

            <input
              type="text"
              name="otp"
              placeholder="Enter 6-digit OTP"
              value={otp}
              onChange={(event) => {
                setOtp(event.target.value.replace(/\D/g, '').slice(0, 6));
                setErrorMessage('');
              }}
              inputMode="numeric"
              autoComplete="one-time-code"
              maxLength={6}
              pattern="[0-9]{6}"
              required
            />

            {errorMessage && (
              <p className="register-error" role="alert">
                {errorMessage}
              </p>
            )}

            <button
              type="submit"
              className="register-button"
              disabled={submitting || otp.length !== 6}
            >
              {submitting ? 'Verifying...' : 'Verify OTP & Create Account'}
            </button>

            <button
              type="button"
              className="register-button"
              disabled={submitting}
              onClick={handleResendOtp}
            >
              {submitting ? 'Please wait...' : 'Resend OTP'}
            </button>

            <button
              type="button"
              className="register-back-button"
              disabled={submitting}
              onClick={handleBackToDetails}
            >
              Back to Registration
            </button>

          </form>
        )}

        {successMessage && (
          <p className="register-success" role="status">
            {successMessage}
          </p>
        )}

        <p className="register-footer">
          Already have an account?{' '}
          <button type="button" onClick={onLoginClick}>
            Login
          </button>
        </p>

      </div>
    </div>
  );
}

export default Register;
