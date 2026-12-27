import React from 'react';
import StudentCard from './StudentCard.jsx';

export default function StudentDetails({ student }) {
  return (
    <section className="spotlight" aria-labelledby="spotlight-heading">
      <span className="component-tag section-tag">StudentDetails</span>
      <div className="spotlight-label"><span className="sparkle" aria-hidden="true">✳</span> A STUDENT SPOTLIGHT</div>
      <h2 id="spotlight-heading">Meet someone<br />doing <em>great things.</em></h2>
      <p className="spotlight-copy">Every student brings a different point of view. Get to know one of the people making our campus a little brighter.</p>
      <StudentCard student={student} featured />
    </section>
  );
}
