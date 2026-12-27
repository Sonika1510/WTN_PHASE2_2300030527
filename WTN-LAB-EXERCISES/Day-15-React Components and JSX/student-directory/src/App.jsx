import React from 'react';
import Header from './components/Header.jsx';
import Footer from './components/Footer.jsx';
import StudentDetails from './components/StudentDetails.jsx';
import StudentList from './components/StudentList.jsx';
import { students } from './data/students.js';

export default function App() {
  return (
    <div className="app-shell" id="top">
      <Header />
      <main>
        <section className="hero">
          <div className="hero-copy">
            <p className="eyebrow"><span className="eyebrow-line" /> A PLACE TO CONNECT</p>
            <h1>Good people.<br /><span>Bright futures.</span></h1>
            <p className="hero-description">A little corner of campus to meet the people learning, building, and growing right alongside you.</p>
            <a className="explore-link" href="#directory">Get to know your community <span aria-hidden="true">↓</span></a>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="art-sun" />
            <div className="art-ring ring-one" />
            <div className="art-ring ring-two" />
            <div className="art-stamp"><span>LEARN</span><span className="stamp-star">✳</span><span>TOGETHER</span></div>
            <div className="art-caption">PEOPLE MAKE<br />THE PLACE</div>
          </div>
        </section>

        <div className="content-grid" id="directory">
          <StudentDetails student={students[0]} />
          <StudentList students={students} />
        </div>
      </main>
      <Footer />
    </div>
  );
}
