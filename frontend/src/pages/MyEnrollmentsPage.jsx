import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';
import { enrollmentApi } from '../api/enrollmentApi.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/errors.js';
import { formatDate, formatFee } from '../utils/format.js';

export default function MyEnrollmentsPage() {
  const { user } = useAuth();
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    enrollmentApi
      .byStudent(user.id)
      .then(setEnrollments)
      .catch((err) => setError(getErrorMessage(err, 'Could not load your enrollments.')))
      .finally(() => setLoading(false));
  }, [user.id]);

  const handleCancel = async (enrollment) => {
    if (!window.confirm(`Cancel your enrollment in "${enrollment.courseTitle}"?`)) return;
    setError('');
    setSuccess('');
    try {
      const updated = await enrollmentApi.cancel(enrollment.id);
      setEnrollments((list) => list.map((e) => (e.id === updated.id ? updated : e)));
      setSuccess(`Enrollment in "${enrollment.courseTitle}" was cancelled.`);
    } catch (err) {
      setError(getErrorMessage(err, 'Could not cancel the enrollment.'));
    }
  };

  const active = enrollments.filter((e) => e.status === 'ENROLLED').length;

  return (
    <section>
      <div className="page-header">
        <div>
          <h1>My Enrollments</h1>
          <p className="muted">
            {active} active enrollment{active === 1 ? '' : 's'}
          </p>
        </div>
        <Link to="/courses" className="btn btn-primary">Browse Courses</Link>
      </div>

      <Alert type="success" onClose={() => setSuccess('')}>{success}</Alert>
      <Alert type="error" onClose={() => setError('')}>{error}</Alert>

      {loading ? (
        <Spinner label="Loading enrollments..." />
      ) : enrollments.length === 0 ? (
        <div className="empty-state">
          You have not enrolled in any course yet. <Link to="/courses">Find a course</Link>
        </div>
      ) : (
        <div className="card table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Course</th>
                <th>Category</th>
                <th>Trainer</th>
                <th>Duration</th>
                <th>Fee</th>
                <th>Enrolled On</th>
                <th>Status</th>
                <th aria-label="Actions" />
              </tr>
            </thead>
            <tbody>
              {enrollments.map((e) => (
                <tr key={e.id}>
                  <td>
                    {e.courseAvailable ? <Link to={`/courses/${e.courseId}`}>{e.courseTitle}</Link> : <em>{e.courseTitle}</em>}
                  </td>
                  <td>{e.courseCategory || '-'}</td>
                  <td>{e.trainer || '-'}</td>
                  <td>{e.duration || '-'}</td>
                  <td>{formatFee(e.fee)}</td>
                  <td>{formatDate(e.enrollmentDate)}</td>
                  <td>
                    <span className={`status status-${e.status.toLowerCase()}`}>{e.status}</span>
                  </td>
                  <td>
                    {e.status === 'ENROLLED' && (
                      <button type="button" className="btn btn-outline btn-sm" onClick={() => handleCancel(e)}>
                        Cancel
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
