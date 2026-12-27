import React, { useMemo, useState } from 'react';
import StudentCard from './StudentCard.jsx';

export default function StudentSearch({ students }) {
  const [query, setQuery] = useState('');
  const filteredStudents = useMemo(() => {
    const normalizedQuery = query.trim().toLowerCase();
    if (!normalizedQuery) return students;
    return students.filter((student) => [student.id, student.name, student.department].some((value) => value.toLowerCase().includes(normalizedQuery)));
  }, [query, students]);

  return (
    <section className="panel search-panel" aria-labelledby="search-heading">
      <div className="panel-heading"><div><span className="exercise-label">EXERCISE 04 · LIVE FILTER</span><h2 id="search-heading">Find a student</h2></div><span className="panel-icon icon-search" aria-hidden="true">⌕</span></div>
      <p className="panel-description">Search by name, student ID, or department.</p>
      <label className="search-box"><span className="search-symbol" aria-hidden="true">⌕</span><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Try “Maya” or “Data Science”" aria-label="Search students by name, ID, or department" />{query && <button type="button" className="clear-search" onClick={() => setQuery('')} aria-label="Clear search">×</button>}</label>
      <div className="search-result-heading"><span>STUDENT RECORDS</span><span>{filteredStudents.length} {filteredStudents.length === 1 ? 'result' : 'results'}</span></div>
      {filteredStudents.length > 0 ? <div className="search-results">{filteredStudents.map((student) => <StudentCard key={student.id} studentId={student.id} studentName={student.name} department={student.department} marks={student.marks} tone={student.tone} compact />)}</div> : <div className="empty-state"><span aria-hidden="true">⌕</span><strong>No students found</strong><p>Try a different name, ID, or department.</p></div>}
    </section>
  );
}
