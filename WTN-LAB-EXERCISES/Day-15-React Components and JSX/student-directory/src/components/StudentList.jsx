import React from 'react';
import StudentCard from './StudentCard.jsx';

export default function StudentList({ students }) {
  return (
    <section className="directory-section" aria-labelledby="directory-heading">
      <span className="component-tag section-tag">StudentList</span>
      <div className="section-heading">
        <div>
          <p className="section-kicker">THE COMMUNITY</p>
          <h2 id="directory-heading">Student directory <span className="count-pill">{students.length}</span></h2>
        </div>
        <p className="section-caption">A few familiar faces from around campus.</p>
      </div>
      <div className="student-list">
        {students.map((student) => <StudentCard key={student.id} student={student} />)}
      </div>
    </section>
  );
}
