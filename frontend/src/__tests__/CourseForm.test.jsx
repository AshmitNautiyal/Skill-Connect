import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import CourseForm from '../components/CourseForm.jsx';

describe('CourseForm', () => {
  it('blocks submission and shows errors when required fields are empty', async () => {
    const onSubmit = vi.fn();
    render(<CourseForm onSubmit={onSubmit} />);

    await userEvent.click(screen.getByRole('button', { name: 'Save Course' }));

    expect(screen.getByText('Title is required')).toBeInTheDocument();
    expect(screen.getByText('Category is required')).toBeInTheDocument();
    expect(screen.getByText('Fee is required')).toBeInTheDocument();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('submits trimmed values with a numeric fee', async () => {
    const onSubmit = vi.fn();
    render(<CourseForm onSubmit={onSubmit} submitLabel="Add Course" />);

    await userEvent.type(screen.getByLabelText('Course Title'), '  Docker Basics ');
    await userEvent.type(screen.getByLabelText('Category'), 'DevOps');
    await userEvent.type(screen.getByLabelText('Trainer'), 'Sanjay Rao');
    await userEvent.type(screen.getByLabelText('Duration'), '2 weeks');
    await userEvent.type(screen.getByLabelText('Fee (INR)'), '2999');
    await userEvent.type(screen.getByLabelText('Description'), 'Images, containers, volumes and compose.');
    await userEvent.click(screen.getByRole('button', { name: 'Add Course' }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: 'Docker Basics',
      category: 'DevOps',
      description: 'Images, containers, volumes and compose.',
      duration: '2 weeks',
      trainer: 'Sanjay Rao',
      fee: 2999,
    });
  });

  it('pre-fills values when editing', () => {
    render(
      <CourseForm
        onSubmit={vi.fn()}
        initialValues={{ title: 'Java', category: 'Programming', description: 'Core Java course', duration: '8 weeks', trainer: 'Ravi', fee: '100' }}
      />,
    );
    expect(screen.getByLabelText('Course Title')).toHaveValue('Java');
    expect(screen.getByLabelText('Fee (INR)')).toHaveValue(100);
  });
});
