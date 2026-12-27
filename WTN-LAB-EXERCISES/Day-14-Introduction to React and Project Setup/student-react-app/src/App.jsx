import React from 'react';
import Welcome from './components/Welcome.jsx';

const student = {
  name: 'Penti Sonika',
  course: 'Java Full Stack Development',
  institution: 'Wipro',
  year: '2026',
};

export default function App() {
  return (
    <main className="page-shell">
      <Welcome student={student} />
    </main>
  );
}
