import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import LoginPage from '../pages/LoginPage.jsx';
import { AuthProvider } from '../context/AuthContext.jsx';
import { authApi } from '../api/authApi.js';

vi.mock('../api/authApi.js', () => ({
  authApi: { login: vi.fn(), register: vi.fn(), me: vi.fn(), users: vi.fn() },
}));

function renderLogin() {
  return render(
    <MemoryRouter initialEntries={['/login']} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/courses" element={<div>Courses page</div>} />
          <Route path="/admin" element={<div>Admin page</div>} />
          <Route path="/" element={<div>Home</div>} />
        </Routes>
      </AuthProvider>
    </MemoryRouter>,
  );
}

describe('LoginPage', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('shows validation errors and does not call the API when fields are empty', async () => {
    renderLogin();
    await userEvent.click(screen.getByRole('button', { name: 'Login' }));

    expect(screen.getByText('Email is required')).toBeInTheDocument();
    expect(screen.getByText('Password is required')).toBeInTheDocument();
    expect(authApi.login).not.toHaveBeenCalled();
  });

  it('logs in a student and redirects to the course list', async () => {
    authApi.login.mockResolvedValue({
      token: 'jwt-token',
      user: { id: 2, name: 'Demo Student', email: 'student@skillconnect.com', role: 'STUDENT' },
    });
    renderLogin();

    await userEvent.type(screen.getByLabelText('Email'), 'student@skillconnect.com');
    await userEvent.type(screen.getByLabelText('Password'), 'Student@123');
    await userEvent.click(screen.getByRole('button', { name: 'Login' }));

    expect(await screen.findByText('Courses page')).toBeInTheDocument();
    expect(authApi.login).toHaveBeenCalledWith({ email: 'student@skillconnect.com', password: 'Student@123' });
    expect(localStorage.getItem('skillconnect_token')).toBe('jwt-token');
  });

  it('shows the server message on failed login', async () => {
    authApi.login.mockRejectedValue({ response: { status: 401, data: { message: 'Invalid email or password' } } });
    renderLogin();

    await userEvent.type(screen.getByLabelText('Email'), 'student@skillconnect.com');
    await userEvent.type(screen.getByLabelText('Password'), 'wrong');
    await userEvent.click(screen.getByRole('button', { name: 'Login' }));

    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Invalid email or password'));
    expect(localStorage.getItem('skillconnect_token')).toBeNull();
  });
});
