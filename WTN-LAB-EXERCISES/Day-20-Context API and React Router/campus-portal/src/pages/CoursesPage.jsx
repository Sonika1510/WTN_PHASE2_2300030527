import React from 'react';
import { courses } from '../data/campus.js';

export default function CoursesPage() {
  return <main className="page-content inner-page"><div className="page-intro"><p className="eyebrow"><span /> LEARN SOMETHING NEW</p><h1>Curiosity has<br /><em>a curriculum.</em></h1><p>Explore a few of the courses shaping tomorrow’s makers, thinkers, and leaders.</p></div><div className="course-grid">{courses.map((course, index) => <article className="course-tile" key={course.code}><div className="course-tile-top"><span className={`course-monogram tone-${course.tone}`}>{course.code.slice(0, 2)}</span><span className="course-number">0{index + 1} / 0{courses.length}</span></div><span className="course-code">{course.code} <i /> {course.credits} CREDITS</span><h2>{course.name}</h2><p className="course-description">{course.description}</p><div className="course-tile-foot"><span>{course.department}</span><span aria-hidden="true">↗</span></div></article>)}</div></main>;
}
