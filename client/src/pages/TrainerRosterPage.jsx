import { useEffect, useState } from 'react';
import { getClasses, getClassRoster } from '../api/gymApi';

export default function TrainerRosterPage() {
  const [classes, setClasses] = useState([]);
  const [selectedClassId, setSelectedClassId] = useState('');
  const [roster, setRoster] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    getClasses().then((res) => setClasses(res.data)).catch(() => setError('Failed to load classes.'));
  }, []);

  const handleSelect = async (classId) => {
    setSelectedClassId(classId);
    if (!classId) {
      setRoster([]);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await getClassRoster(classId);
      setRoster(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load roster.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h2>Class Roster (Live Attendees)</h2>
      {error && <p style={{ color: 'crimson' }}>{error}</p>}
      <select value={selectedClassId} onChange={(e) => handleSelect(e.target.value)}>
        <option value="">-- Select a Class --</option>
        {classes.map((c) => (
          <option key={c.id} value={c.id}>
            {c.title} ({new Date(c.startTime).toLocaleString()})
          </option>
        ))}
      </select>

      {loading && <p>Loading attendees...</p>}

      {selectedClassId && !loading && (
        <div style={{ marginTop: '1rem' }}>
          <p>Confirmed Attendees: <strong>{roster.length}</strong></p>
          <ul>
            {roster.map((r) => (
              <li key={r.id}>
                {r.memberName} (Registered: {new Date(r.registeredAt).toLocaleString()})
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}