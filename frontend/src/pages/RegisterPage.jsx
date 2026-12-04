import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import FormField from '../components/FormField.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage, getFieldErrors } from '../utils/errors.js';
import { hasErrors, validateRegister } from '../utils/validation.js';

export default function RegisterPage() {
  const { user, register } = useAuth();
  const navigate = useNavigate();
  const [values, setValues] = useState({ name: '', email: '', password: '', confirmPassword: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const handleChange = (e) => {
    const { name, value } = e.target;
    setValues((v) => ({ ...v, [name]: value }));
    if (errors[name]) setErrors((errs) => ({ ...errs, [name]: undefined }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setServerError('');
    const validation = validateRegister(values);
    setErrors(validation);
    if (hasErrors(validation)) return;

    setSubmitting(true);
    try {
      await register({ name: values.name.trim(), email: values.email.trim(), password: values.password });
      navigate('/courses', { replace: true, state: { flash: 'Registration successful. Welcome to SkillConnect!' } });
    } catch (err) {
      setErrors(getFieldErrors(err));
      setServerError(getErrorMessage(err, 'Registration failed. Please try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="auth-page">
      <div className="card auth-card">
        <h1>Create your account</h1>
        <p className="muted">Register as a student to enroll in courses.</p>
        <Alert type="error" onClose={() => setServerError('')}>{serverError}</Alert>
        <form className="form" onSubmit={handleSubmit} noValidate>
          <FormField label="Full Name" name="name" autoComplete="name" value={values.name}
            onChange={handleChange} error={errors.name} placeholder="Your full name" />
          <FormField label="Email" name="email" type="email" autoComplete="email" value={values.email}
            onChange={handleChange} error={errors.email} placeholder="you@example.com" />
          <FormField label="Password" name="password" type="password" autoComplete="new-password"
            value={values.password} onChange={handleChange} error={errors.password}
            placeholder="At least 6 characters, a letter and a number" />
          <FormField label="Confirm Password" name="confirmPassword" type="password" autoComplete="new-password"
            value={values.confirmPassword} onChange={handleChange} error={errors.confirmPassword}
            placeholder="Repeat your password" />
          <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
            {submitting ? 'Creating account...' : 'Register'}
          </button>
        </form>
        <p className="auth-switch">
          Already have an account? <Link to="/login">Log in</Link>
        </p>
      </div>
    </section>
  );
}
