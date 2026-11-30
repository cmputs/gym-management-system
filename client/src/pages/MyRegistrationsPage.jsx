import { useEffect, useState } from 'react';
import { cancelRegistration, getMemberRegistrations } from '../api/gymApi';
import { useAuth } from '../context/AuthContext';

export default function MyRegistrationsPage() {
  const { user } = useAuth();
  const [registrations, setRegistrations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await getMemberRegistrations(user.id);
      setRegistrations(res.data);
    } catch (err) {
      setError('Failed to load your registrations.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCancel = async (id) => {
    setError('');
    setMessage('');
    try {
      await cancelRegistration(id);
      setMessage('Registration cancelled.');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to cancel.');
    }
  };

  if (loading) return <p>Loading your registrations...</p>;

  return (
    <div>
      <h2>My Registrations</h2>
      {message && <p style={{ color: 'green' }}>{message}</p>}
      {error && <p style={{ color: 'crimson' }}>{error}</p>}
      <table border="1" cellPadding="8" style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>
            <th>Class</th>
            <th>Status</th>
            <th>Registered At</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {registrations.map((r) => (
            <tr key={r.id}>
              <td>{r.classTitle}</td>
              <td>{r.status}</td>
              <td>{new Date(r.registeredAt).toLocaleString()}</td>
              <td>
                {r.status !== 'CANCELLED' && (
                  <button onClick={() => handleCancel(r.id)}>Cancel</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}