// Client-side form validation. The rules mirror the backend Bean Validation annotations
// so users get instant feedback; the backend still validates every request.

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function validateLogin({ email, password }) {
  const errors = {};
  if (!email?.trim()) errors.email = 'Email is required';
  else if (!EMAIL_REGEX.test(email.trim())) errors.email = 'Please enter a valid email address';
  if (!password) errors.password = 'Password is required';
  return errors;
}

export function validateRegister({ name, email, password, confirmPassword }) {
  const errors = {};
  if (!name?.trim()) errors.name = 'Name is required';
  else if (name.trim().length < 2 || name.trim().length > 100) errors.name = 'Name must be between 2 and 100 characters';

  if (!email?.trim()) errors.email = 'Email is required';
  else if (!EMAIL_REGEX.test(email.trim())) errors.email = 'Please enter a valid email address';

  if (!password) errors.password = 'Password is required';
  else if (password.length < 6 || password.length > 64) errors.password = 'Password must be between 6 and 64 characters';
  else if (!/[A-Za-z]/.test(password) || !/\d/.test(password))
    errors.password = 'Password must contain at least one letter and one number';

  if (!confirmPassword) errors.confirmPassword = 'Please confirm your password';
  else if (password !== confirmPassword) errors.confirmPassword = 'Passwords do not match';
  return errors;
}

export function validateCourse({ title, category, description, duration, trainer, fee }) {
  const errors = {};
  if (!title?.trim()) errors.title = 'Title is required';
  else if (title.trim().length < 3 || title.trim().length > 150) errors.title = 'Title must be between 3 and 150 characters';

  if (!category?.trim()) errors.category = 'Category is required';
  else if (category.trim().length > 60) errors.category = 'Category must be at most 60 characters';

  if (!description?.trim()) errors.description = 'Description is required';
  else if (description.trim().length < 10 || description.trim().length > 2000)
    errors.description = 'Description must be between 10 and 2000 characters';

  if (!duration?.trim()) errors.duration = 'Duration is required';
  else if (duration.trim().length > 50) errors.duration = 'Duration must be at most 50 characters';

  if (!trainer?.trim()) errors.trainer = 'Trainer is required';
  else if (trainer.trim().length > 100) errors.trainer = 'Trainer name must be at most 100 characters';

  if (fee === '' || fee === null || fee === undefined) errors.fee = 'Fee is required';
  else if (Number.isNaN(Number(fee))) errors.fee = 'Fee must be a number';
  else if (Number(fee) < 0) errors.fee = 'Fee cannot be negative';
  else if (!/^\d+(\.\d{1,2})?$/.test(String(fee).trim())) errors.fee = 'Fee can have at most 2 decimal places';
  return errors;
}

export const hasErrors = (errors) => Object.keys(errors).length > 0;
