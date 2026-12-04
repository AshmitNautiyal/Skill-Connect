import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';
import { courseApi } from '../api/courseApi.js';
import { enrollmentApi } from '../api/enrollmentApi.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/errors.js';
import { formatDate, formatFee } from '../utils/format.js';

export default function CourseDetailsPage() {
  const { id } = useParams();
  const { isAdmin } = useAuth();
  const navigate = useNavigate();
  const [course, setCourse] = useState(null);
  const [enrolled, setEnrolled] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    Promise.all([courseApi.getById(id), isAdmin ? Promise.resolve(null) : enrollmentApi.check(id)])
      .then(([courseData, check]) => {
        if (!active) return;
        setCourse(courseData);
        setEnrolled(Boolean(check?.enrolled));
      })
      .catch((err) => active && setError(getErrorMessage(err, 'Could not load this course.')))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [id, isAdmin]);

  const handleEnroll = async () => {
    setBusy(true);
    setError('');
    setSuccess('');
    try {
      await enrollmentApi.enroll(Number(id));
      setEnrolled(true);
      setSuccess(`You have successfully enrolled in "${course.title}".`);
    } catch (err) {
      if (err.response?.status === 409) setEnrolled(true);
      setError(getErrorMessage(err, 'Enrollment failed. Please try again.'));
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm(`Delete "${course.title}"? This cannot be undone.`)) return;
    setBusy(true);
    try {
      await courseApi.remove(course.id);
      navigate('/admin', { state: { flash: `Course "${course.title}" was deleted.` } });
    } catch (err) {
      setError(getErrorMessage(err, 'Could not delete the course.'));
      setBusy(false);
    }
  };

  if (loading) return <Spinner label="Loading course..." />;

  if (!course) {
    return (
      <section>
        <Alert type="error">{error || 'Course not found.'}</Alert>
        <Link to="/courses" className="btn btn-outline">Back to courses</Link>
      </section>
    );
  }

  return (
    <section>
      <Link to="/courses" className="back-link">← Back to courses</Link>
      <div className="card details-card">
        <div className="details-head">
          <div>
            <span className="tag">{course.category}</span>
            {enrolled && <span className="tag tag-success">Enrolled</span>}
            <h1>{course.title}</h1>
          </div>
          <div className="price">{formatFee(course.fee)}</div>
        </div>

        <Alert type="success" onClose={() => setSuccess('')}>
          {success && (
            <>
              {success} <Link to="/my-enrollments">View My Enrollments</Link>
            </>
          )}
        </Alert>
        <Alert type="error" onClose={() => setError('')}>{error}</Alert>

        <p className="description">{course.description}</p>

        <dl className="details-grid">
          <div><dt>Trainer</dt><dd>{course.trainer}</dd></div>
          <div><dt>Duration</dt><dd>{course.duration}</dd></div>
          <div><dt>Category</dt><dd>{course.category}</dd></div>
          <div><dt>Last updated</dt><dd>{formatDate(course.updatedAt)}</dd></div>
        </dl>

        <div className="form-actions">
          {isAdmin ? (
            <>
              <Link to={`/admin/courses/${course.id}/edit`} className="btn btn-primary">Edit Course</Link>
              <button type="button" className="btn btn-danger" onClick={handleDelete} disabled={busy}>
                Delete Course
              </button>
            </>
          ) : enrolled ? (
            <button type="button" className="btn btn-success" disabled>Already Enrolled</button>
          ) : (
            <button type="button" className="btn btn-primary" onClick={handleEnroll} disabled={busy}>
              {busy ? 'Enrolling...' : 'Enroll Now'}
            </button>
          )}
        </div>
      </div>
    </section>
  );
}
