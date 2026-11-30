import { useEffect, useState } from 'react';
import { getClasses, registerForClass } from '../api/gymApi';
import { useAuth } from '../context/AuthContext';

export default function ClassesPage() {
  const [classes, setClasses] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const { user } = useAuth();

  const loadClasses = async (title = '') => {
    setLoading(true);
    setError('');
    try {
      const res = await getClasses(title);
      setClasses(res.data);
    } catch (err) {
      setError('Failed to load classes.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadClasses();
  }, []);

  const handleBook = async (classId) => {
    setMessage('');
    setError('');
    try {
      const res = await registerForClass(user.id, classId);
      setMessage(`Booked! Status: ${res.data.status}`);
      loadClasses(search);
    } catch (err) {
      setError(err.response?.data?.message || 'Could not register for class.');
    }
  };

  return (
    <div className="classes-page">
      <section className="classes-hero">
        <div className="hero-copy">
          <p className="eyebrow"><span className="eyebrow-dot" /> YOUR NEXT SESSION STARTS HERE</p>
          <h1>Make time<br />to <span>move.</span></h1>
          <p className="hero-description">
            Find your rhythm, meet your people, and feel stronger with every session.
          </p>
          <div className="hero-footnote">
            <span className="hero-footnote-line" />
            <span>GOOD ENERGY. GREAT COMPANY.</span>
          </div>
        </div>
        <div className="hero-art" aria-hidden="true">
          <span className="hero-orbit hero-orbit-one" />
          <span className="hero-orbit hero-orbit-two" />
          <span className="hero-art-number">01</span>
          <span className="hero-art-label">SHOW UP<br />FOR YOURSELF</span>
          <span className="hero-art-spark">✳</span>
        </div>
      </section>

      <section className="class-list-section">
        <div className="section-heading">
          <div>
            <p className="eyebrow">FIND YOUR FLOW</p>
            <h2>Studio classes</h2>
          </div>
          <p className="section-note">A little movement goes a long way.</p>
        </div>

        <form className="search-bar" onSubmit={(e) => { e.preventDefault(); loadClasses(search); }}>
          <label className="search-field">
            <span className="search-icon" aria-hidden="true">⌕</span>
            <input
              aria-label="Search classes by title"
              placeholder="Search classes by name..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </label>
          <button className="button" type="submit" disabled={loading}>
            {loading ? 'Searching...' : 'Find a class'}
            <span aria-hidden="true">↗</span>
          </button>
        </form>

      {message && <p className="notice notice-success" role="status">{message}</p>}
      {error && <p className="notice notice-error" role="alert">{error}</p>}

      {loading ? (
        <div className="loading-state"><span className="loading-spinner" /> Loading classes...</div>
      ) : classes.length === 0 ? (
        <div className="empty-state">
          <span className="empty-state-icon">✳</span>
          <h3>No classes found</h3>
          <p>Try a different search, or check back soon for new sessions.</p>
        </div>
      ) : (
        <div className="table-card">
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Class</th>
                  <th>Coach</th>
                  <th>When</th>
                  <th>Duration</th>
                  <th>Availability</th>
                  {user?.role === 'MEMBER' && <th><span className="sr-only">Action</span></th>}
                </tr>
              </thead>
              <tbody>
                {classes.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div className="class-name">{c.title}</div>
                      <div className="class-description">{c.description || 'A great way to get moving.'}</div>
                    </td>
                    <td>{c.trainerName}</td>
                    <td>{new Date(c.startTime).toLocaleString()}</td>
                    <td>{c.durationMinutes} min</td>
                    <td>
                      <span className="capacity-label">
                        {Math.max(c.maxCapacity - c.currentConfirmedCount, 0)} spots left
                      </span>
                    </td>
                    {user?.role === 'MEMBER' && (
                      <td><button className="button button-outline" onClick={() => handleBook(c.id)}>Join class <span aria-hidden="true">↗</span></button></td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="table-footer">
            <span>MOVE AT YOUR OWN PACE</span>
            <span>{classes.length} {classes.length === 1 ? 'CLASS' : 'CLASSES'} AVAILABLE</span>
          </div>
        </div>
      )}
      </section>
    </div>
  );
}