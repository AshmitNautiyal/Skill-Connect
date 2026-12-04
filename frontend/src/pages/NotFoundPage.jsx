import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <section className="empty-state">
      <h1>404 - Page not found</h1>
      <p>The page you are looking for does not exist.</p>
      <Link to="/" className="btn btn-primary">Go Home</Link>
    </section>
  );
}
