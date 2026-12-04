import { useEffect, useState } from 'react';
import FormField from './FormField.jsx';
import { hasErrors, validateCourse } from '../utils/validation.js';

const EMPTY = { title: '', category: '', description: '', duration: '', trainer: '', fee: '' };

/**
 * Reusable add / edit course form with client-side validation.
 * serverErrors: field errors returned by the backend (shown next to the fields).
 */
export default function CourseForm({ initialValues, onSubmit, submitLabel = 'Save Course', submitting, serverErrors, onCancel }) {
  const [values, setValues] = useState({ ...EMPTY, ...initialValues });
  const [errors, setErrors] = useState({});

  useEffect(() => {
    if (initialValues) setValues({ ...EMPTY, ...initialValues });
  }, [initialValues]);

  useEffect(() => {
    if (serverErrors && hasErrors(serverErrors)) setErrors(serverErrors);
  }, [serverErrors]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setValues((v) => ({ ...v, [name]: value }));
    if (errors[name]) setErrors((errs) => ({ ...errs, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const validation = validateCourse(values);
    setErrors(validation);
    if (hasErrors(validation)) return;
    onSubmit({
      title: values.title.trim(),
      category: values.category.trim(),
      description: values.description.trim(),
      duration: values.duration.trim(),
      trainer: values.trainer.trim(),
      fee: Number(values.fee),
    });
  };

  return (
    <form className="form" onSubmit={handleSubmit} noValidate>
      <FormField label="Course Title" name="title" value={values.title} onChange={handleChange} error={errors.title}
        placeholder="e.g. Spring Boot Microservices" />
      <div className="form-row">
        <FormField label="Category" name="category" value={values.category} onChange={handleChange} error={errors.category}
          placeholder="e.g. Backend" />
        <FormField label="Trainer" name="trainer" value={values.trainer} onChange={handleChange} error={errors.trainer}
          placeholder="Trainer name" />
      </div>
      <div className="form-row">
        <FormField label="Duration" name="duration" value={values.duration} onChange={handleChange} error={errors.duration}
          placeholder="e.g. 6 weeks" />
        <FormField label="Fee (INR)" name="fee" type="number" min="0" step="0.01" value={values.fee} onChange={handleChange}
          error={errors.fee} placeholder="e.g. 9999" />
      </div>
      <FormField as="textarea" rows={5} label="Description" name="description" value={values.description}
        onChange={handleChange} error={errors.description} placeholder="What will students learn?" />
      <div className="form-actions">
        {onCancel && (
          <button type="button" className="btn btn-outline" onClick={onCancel} disabled={submitting}>
            Cancel
          </button>
        )}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving...' : submitLabel}
        </button>
      </div>
    </form>
  );
}
