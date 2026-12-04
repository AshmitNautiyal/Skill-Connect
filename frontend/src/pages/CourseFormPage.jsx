import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import CourseForm from '../components/CourseForm.jsx';
import Spinner from '../components/Spinner.jsx';
import { courseApi } from '../api/courseApi.js';
import { getErrorMessage, getFieldErrors } from '../utils/errors.js';

/** Used for both "Add Course" (/admin/courses/new) and "Update Course" (/admin/courses/:id/edit). */
export default function CourseFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const [initialValues, setInitialValues] = useState(undefined);
  const [loading, setLoading] = useState(isEdit);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [serverErrors, setServerErrors] = useState({});

  useEffect(() => {
    if (!isEdit) return;
    courseApi
      .getById(id)
      .then((c) =>
        setInitialValues({
          title: c.title,
          category: c.category,
          description: c.description,
          duration: c.duration,
          trainer: c.trainer,
          fee: String(c.fee),
        }),
      )
      .catch((err) => setError(getErrorMessage(err, 'Could not load the course.')))
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  const handleSubmit = async (course) => {
    setSubmitting(true);
    setError('');
    try {
      const saved = isEdit ? await courseApi.update(id, course) : await courseApi.create(course);
      navigate('/admin', {
        state: { flash: `Course "${saved.title}" was ${isEdit ? 'updated' : 'added'} successfully.` },
      });
    } catch (err) {
      setServerErrors(getFieldErrors(err));
      setError(getErrorMessage(err, 'Could not save the course.'));
      setSubmitting(false);
    }
  };

  return (
    <section className="narrow">
      <Link to="/admin" className="back-link">← Back to dashboard</Link>
      <div className="card">
        <h1>{isEdit ? 'Update Course' : 'Add New Course'}</h1>
        <Alert type="error" onClose={() => setError('')}>{error}</Alert>
        {loading ? (
          <Spinner label="Loading course..." />
        ) : isEdit && !initialValues ? null : (
          <CourseForm
            initialValues={initialValues}
            onSubmit={handleSubmit}
            submitting={submitting}
            serverErrors={serverErrors}
            submitLabel={isEdit ? 'Update Course' : 'Add Course'}
            onCancel={() => navigate('/admin')}
          />
        )}
      </div>
    </section>
  );
}
