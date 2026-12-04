import { useEffect, useMemo, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';
import { authApi } from '../api/authApi.js';
import { courseApi } from '../api/courseApi.js';
import { enrollmentApi } from '../api/enrollmentApi.js';
import { getErrorMessage } from '../utils/errors.js';
import { formatFee } from '../utils/format.js';

export default function AdminDashboardPage() {
  const location = useLocation();
  const [courses, setCourses] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [studentCount, setStudentCount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(location.state?.flash || '');

  useEffect(() => {
    Promise.all([courseApi.getAll(), enrollmentApi.all().catch(() => []), authApi.users().catch(() => null)])
      .then(([courseData, enrollmentData, users]) => {
        setCourses(courseData);
        setEnrollments(enrollmentData);
        setStudentCount(users ? users.filter((u) => u.role === 'STUDENT').length : null);
      })
      .catch((err) => setError(getErrorMessage(err, 'Could not load dashboard data.')))
      .finally(() => setLoading(false));
  }, []);

  const enrollmentsPerCourse = useMemo(() => {
    const counts = {};
    enrollments
      .filter((e) => e.status === 'ENROLLED')
      .forEach((e) => {
        counts[e.courseId] = (counts[e.courseId] || 0) + 1;
      });
    return counts;
  }, [enrollments]);

  const activeEnrollments = enrollments.filter((e) => e.status === 'ENROLLED').length;
  const categoryCount = new Set(courses.map((c) => c.category)).size;

  const handleDelete = async (course) => {
    if (!window.confirm(`Delete "${course.title}"? This cannot be undone.`)) return;
    setError('');
    setSuccess('');
    try {
      await courseApi.remove(course.id);
      setCourses((list) => list.filter((c) => c.id !== course.id));
      setSuccess(`Course "${course.title}" was deleted.`);
    } catch (err) {
      setError(getErrorMessage(err, 'Could not delete the course.'));
    }
  };

  return (
    <section>
      <div className="page-header">
        <div>
          <h1>Admin Dashboard</h1>
          <p className="muted">Manage the course catalogue.</p>
        </div>
        <Link to="/admin/courses/new" className="btn btn-primary">+ Add Course</Link>
      </div>

      <Alert type="success" onClose={() => setSuccess('')}>{success}</Alert>
      <Alert type="error" onClose={() => setError('')}>{error}</Alert>

      {loading ? (
        <Spinner label="Loading dashboard..." />
      ) : (
        <>
          <div className="stats">
            <div className="card stat"><span className="stat-value">{courses.length}</span><span>Courses</span></div>
            <div className="card stat"><span className="stat-value">{categoryCount}</span><span>Categories</span></div>
            <div className="card stat"><span className="stat-value">{activeEnrollments}</span><span>Active Enrollments</span></div>
            <div className="card stat"><span className="stat-value">{studentCount ?? '-'}</span><span>Students</span></div>
          </div>

          {courses.length === 0 ? (
            <div className="empty-state">No courses yet. <Link to="/admin/courses/new">Add the first course</Link></div>
          ) : (
            <div className="card table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Category</th>
                    <th>Trainer</th>
                    <th>Duration</th>
                    <th>Fee</th>
                    <th>Enrolled</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {courses.map((c) => (
                    <tr key={c.id}>
                      <td>{c.id}</td>
                      <td><Link to={`/courses/${c.id}`}>{c.title}</Link></td>
                      <td>{c.category}</td>
                      <td>{c.trainer}</td>
                      <td>{c.duration}</td>
                      <td>{formatFee(c.fee)}</td>
                      <td>{enrollmentsPerCourse[c.id] || 0}</td>
                      <td className="actions">
                        <Link to={`/admin/courses/${c.id}/edit`} className="btn btn-outline btn-sm">Edit</Link>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(c)}>
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </section>
  );
}
