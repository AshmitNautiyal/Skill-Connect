import { useCallback, useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import CourseCard from '../components/CourseCard.jsx';
import Spinner from '../components/Spinner.jsx';
import { courseApi } from '../api/courseApi.js';
import { enrollmentApi } from '../api/enrollmentApi.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/errors.js';

export default function CourseListPage() {
  const { user, isAdmin } = useAuth();
  const location = useLocation();
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [enrolledIds, setEnrolledIds] = useState(new Set());
  const [keyword, setKeyword] = useState('');
  const [category, setCategory] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [flash, setFlash] = useState(location.state?.flash || '');

  const loadCourses = useCallback(async (kw = '', cat = '') => {
    setLoading(true);
    setError('');
    try {
      const data = kw || cat ? await courseApi.search(kw, cat) : await courseApi.getAll();
      setCourses(data);
    } catch (err) {
      setError(getErrorMessage(err, 'Could not load courses.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadCourses();
    courseApi.categories().then(setCategories).catch(() => setCategories([]));
    if (!isAdmin) {
      enrollmentApi
        .byStudent(user.id)
        .then((list) => setEnrolledIds(new Set(list.filter((e) => e.status === 'ENROLLED').map((e) => e.courseId))))
        .catch(() => setEnrolledIds(new Set()));
    }
  }, [loadCourses, isAdmin, user.id]);

  const handleSearch = (e) => {
    e.preventDefault();
    loadCourses(keyword.trim(), category);
  };

  const handleReset = () => {
    setKeyword('');
    setCategory('');
    loadCourses();
  };

  return (
    <section>
      <div className="page-header">
        <div>
          <h1>Available Courses</h1>
          <p className="muted">Browse training courses and register for the ones you like.</p>
        </div>
      </div>

      <Alert type="success" onClose={() => setFlash('')}>{flash}</Alert>

      <form className="card search-bar" onSubmit={handleSearch} role="search">
        <input
          type="search"
          aria-label="Search by course name"
          placeholder="Search by course name..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <select aria-label="Filter by category" value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c} value={c}>{c}</option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">Search</button>
        <button type="button" className="btn btn-outline" onClick={handleReset}>Reset</button>
      </form>

      <Alert type="error">{error}</Alert>

      {loading ? (
        <Spinner label="Loading courses..." />
      ) : courses.length === 0 ? (
        !error && <div className="empty-state">No courses match your search.</div>
      ) : (
        <div className="course-grid">
          {courses.map((course) => (
            <CourseCard key={course.id} course={course} enrolled={enrolledIds.has(course.id)} />
          ))}
        </div>
      )}
    </section>
  );
}
