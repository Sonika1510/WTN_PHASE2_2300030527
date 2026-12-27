import React from 'react';

export default function AboutPage() {
  return <main className="page-content inner-page"><div className="page-intro"><p className="eyebrow"><span/> ABOUT THIS WORKSHOP</p><h1>Follow the route.<br/><em>Understand the server.</em></h1><p>This small campus project puts frontend navigation and a simple backend in one learning space.</p></div><section className="about-panel"><div className="about-emblem">P<span>·</span></div><div><span className="section-kicker">THE IDEA</span><h2>Pages are part of a path.</h2><p>React Router lets a page respond to the URL and navigate without a full reload. The student directory uses a parent route for shared layout, then a student ID parameter to choose an individual profile. The Node.js server makes the same records available as JSON.</p><div className="about-points"><span><b>01</b> Nest a route</span><span><b>02</b> Read a URL parameter</span><span><b>03</b> Serve JSON from Node</span></div></div></section></main>;
}
