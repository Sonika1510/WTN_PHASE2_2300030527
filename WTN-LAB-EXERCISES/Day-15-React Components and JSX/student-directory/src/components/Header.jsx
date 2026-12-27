import React from 'react';

export default function Header() {
  return (
    <header className="site-header">
      <span className="component-tag header-tag">Header</span>
      <a className="brand" href="#top" aria-label="Campus directory home">
        <span className="brand-mark" aria-hidden="true">C</span>
        <span>campus<span className="brand-light">/directory</span></span>
      </a>
      <div className="header-note"><span className="live-dot" /> Student community <span className="header-divider">/</span> 2026</div>
      <div className="header-avatar" aria-label="Profile">SM</div>
    </header>
  );
}
