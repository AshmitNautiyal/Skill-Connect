import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import FormField from '../components/FormField.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/errors.js';
import { hasErrors, validateLogin } from '../utils/validation.js';

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [values, setValues] = useState({ email: '', password: '' });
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
    const validation = validateLogin(values);
    setErrors(validation);
    if (hasErrors(validation)) return;

    setSubmitting(true);
    try {
      const loggedIn = await login({ email: values.email.trim(), password: values.password });
      const fallback = loggedIn.role === 'ADMIN' ? '/admin' : '/courses';
      navigate(location.state?.from || fallback, { replace: true });
    } catch (err) {
      setServerError(getErrorMessage(err, 'Login failed. Please try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="auth-page">
      <div className="card auth-card">
        <h1>Welcome back</h1>
        <p className="muted">Log in to browse and register for training courses.</p>
        <Alert type="error" onClose={() => setServerError('')}>{serverError}</Alert>
        <form className="form" onSubmit={handleSubmit} noValidate>
          <FormField label="Email" name="email" type="email" autoComplete="email" value={values.email}
            onChange={handleChange} error={errors.email} placeholder="you@example.com" />
          <FormField label="Password" name="password" type="password" autoComplete="current-password"
            value={values.password} onChange={handleChange} error={errors.password} placeholder="Your password" />
          <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
            {submitting ? 'Logging in...' : 'Login'}
          </button>
        </form>
        <p className="auth-switch">
          New to SkillConnect? <Link to="/register">Create an account</Link>
        </p>
      </div>
    </section>
  );
}
