import { describe, expect, it } from 'vitest';
import { hasErrors, validateCourse, validateLogin, validateRegister } from '../utils/validation.js';

describe('validateLogin', () => {
  it('requires email and password', () => {
    expect(validateLogin({ email: '', password: '' })).toEqual({
      email: 'Email is required',
      password: 'Password is required',
    });
  });

  it('rejects an invalid email', () => {
    expect(validateLogin({ email: 'abc', password: 'x' }).email).toBe('Please enter a valid email address');
  });

  it('accepts valid credentials', () => {
    expect(hasErrors(validateLogin({ email: 'a@b.com', password: 'secret1' }))).toBe(false);
  });
});

describe('validateRegister', () => {
  const valid = { name: 'Asha', email: 'asha@example.com', password: 'secret123', confirmPassword: 'secret123' };

  it('accepts valid data', () => {
    expect(validateRegister(valid)).toEqual({});
  });

  it('requires password with a letter and a number', () => {
    expect(validateRegister({ ...valid, password: 'abcdefg', confirmPassword: 'abcdefg' }).password).toBe(
      'Password must contain at least one letter and one number',
    );
  });

  it('requires matching passwords', () => {
    expect(validateRegister({ ...valid, confirmPassword: 'different1' }).confirmPassword).toBe('Passwords do not match');
  });

  it('rejects a one-letter name', () => {
    expect(validateRegister({ ...valid, name: 'A' }).name).toBe('Name must be between 2 and 100 characters');
  });
});

describe('validateCourse', () => {
  const valid = {
    title: 'React Basics',
    category: 'Frontend',
    description: 'Learn components, props and state.',
    duration: '4 weeks',
    trainer: 'Vikram',
    fee: '4999.50',
  };

  it('accepts a valid course', () => {
    expect(validateCourse(valid)).toEqual({});
  });

  it('reports every missing field', () => {
    const errors = validateCourse({ title: '', category: '', description: '', duration: '', trainer: '', fee: '' });
    expect(Object.keys(errors).sort()).toEqual(['category', 'description', 'duration', 'fee', 'title', 'trainer']);
  });

  it('rejects negative and badly formatted fees', () => {
    expect(validateCourse({ ...valid, fee: '-1' }).fee).toBe('Fee cannot be negative');
    expect(validateCourse({ ...valid, fee: '10.555' }).fee).toBe('Fee can have at most 2 decimal places');
    expect(validateCourse({ ...valid, fee: 'abc' }).fee).toBe('Fee must be a number');
  });

  it('rejects a too-short description', () => {
    expect(validateCourse({ ...valid, description: 'short' }).description).toBe(
      'Description must be between 10 and 2000 characters',
    );
  });
});
