import React, { useState } from 'react';

function CourseList({ courses, loggerInfo }) {
  const [query, setQuery] = useState('');
  const filtered = courses.filter((course) => `${course.title} ${course.code} ${course.department}`.toLowerCase().includes(query.toLowerCase()));

  return (
    <section className="data-card">
      <div className="data-card-head"><div><span className="pattern-label">HOC WRAPPED · withLogger</span><h3>CourseList</h3></div><span className="record-count">{filtered.length} / {courses.length}</span></div>
      <label className="search-control"><span aria-hidden="true">⌕</span><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Find a course…" aria-label="Search course list" /></label>
      <div className="record-list">{filtered.map((course) => <article className="record-row course-row" key={course.code}><span className={`course-icon tone-${course.tone}`} aria-hidden="true">{course.code.slice(0, 2)}</span><span className="record-main"><strong>{course.title}</strong><small>{course.department}</small></span><span className="record-aside"><strong>{course.code}</strong><small>{course.credits} credits</small></span></article>)}{filtered.length === 0 && <p className="no-results">No courses match that search.</p>}</div>
      <div className="logger-status"><span className="logger-dot" /><span>Logger active</span><code>{loggerInfo.componentName} · render {loggerInfo.renderCount}</code></div>
    </section>
  );
}

CourseList.displayName = 'CourseList';
export default CourseList;
