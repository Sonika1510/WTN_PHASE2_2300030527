import React, { useState } from 'react';

function StudentList({ students, loggerInfo }) {
  const [query, setQuery] = useState('');
  const filtered = students.filter((student) => `${student.name} ${student.id} ${student.department}`.toLowerCase().includes(query.toLowerCase()));

  return (
    <section className="data-card">
      <div className="data-card-head"><div><span className="pattern-label">HOC WRAPPED · withLogger</span><h3>StudentList</h3></div><span className="record-count">{filtered.length} / {students.length}</span></div>
      <label className="search-control"><span aria-hidden="true">⌕</span><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Find a student…" aria-label="Search student list" /></label>
      <div className="record-list">{filtered.map((student) => <article className="record-row" key={student.id}><span className={`record-avatar tone-${student.tone}`}>{student.initials}</span><span className="record-main"><strong>{student.name}</strong><small>{student.department}</small></span><span className="record-aside"><strong>{student.id}</strong><small>{student.year}</small></span></article>)}{filtered.length === 0 && <p className="no-results">No students match that search.</p>}</div>
      <div className="logger-status"><span className="logger-dot" /><span>Logger active</span><code>{loggerInfo.componentName} · render {loggerInfo.renderCount}</code></div>
    </section>
  );
}

StudentList.displayName = 'StudentList';
export default StudentList;
