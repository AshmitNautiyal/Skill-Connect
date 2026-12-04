import { Link } from 'react-router-dom';
import { formatFee } from '../utils/format.js';

export default function CourseCard({ course, enrolled }) {
  return (
    <article className="card course-card">
      <div className="course-card-top">
        <span className="tag">{course.category}</span>
        {enrolled && <span className="tag tag-success">Enrolled</span>}
      </div>
      <h3>{course.title}</h3>
      <p className="muted clamp">{course.description}</p>
      <dl className="course-meta">
        <div><dt>Trainer</dt><dd>{course.trainer}</dd></div>
        <div><dt>Duration</dt><dd>{course.duration}</dd></div>
        <div><dt>Fee</dt><dd>{formatFee(course.fee)}</dd></div>
      </dl>
      <Link to={`/courses/${course.id}`} className="btn btn-primary btn-block">
        View Details
      </Link>
    </article>
  );
}
