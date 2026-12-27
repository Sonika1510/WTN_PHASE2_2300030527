import React from 'react';
import { courses } from '../data/courses.js';

export default function CoursesPage() {
  return <main className="page-content inner-page"><div className="page-intro"><p className="eyebrow"><span /> COURSE CATALOGUE</p><h1>Choose a path<br /><em>to follow.</em></h1><p>A few foundations and electives for the curious learner.</p></div><div className="course-grid">{courses.map((course, index) => <article className="course-card" key={course.code}><div className="course-card-top"><span className={`course-mark tone-${course.tone}`}>{course.code.slice(0, 2)}</span><span>0{index + 1} / 0{courses.length}</span></div><small>{course.code} <i/> {course.credits} CREDITS</small><h2>{course.name}</h2><p>{course.description}</p><div className="course-footer"><span>{course.department}</span><span>↗</span></div></article>)}</div></main>;
}
