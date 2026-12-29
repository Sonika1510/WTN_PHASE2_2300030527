import { useEffect, useMemo, useState } from 'react';

async function request(path, token, options = {}) {
  let response;
  try {
    response = await fetch(path, {
      ...options,
      headers: {
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers,
      },
    });
  } catch {
    throw new Error('The API Gateway is unavailable. Start the backend services and retry.');
  }

  const contentType = response.headers.get('content-type') || '';
  const body = contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : await response.text().catch(() => '');
  if (!response.ok) {
    const message = typeof body === 'object' ? body?.message || body?.detail : body;
    throw new Error(message || `Request failed with status ${response.status}.`);
  }
  return body;
}

const api = {
  login: (email, password) => request('/api/auth/login', '', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  }),
  register: (email, password, firstName, lastName) => request('/api/auth/register', '', {
    method: 'POST',
    body: JSON.stringify({ email, password, firstName, lastName }),
  }),
  students: (token) => request('/api/students', token),
  createStudent: (token, values) => request('/api/students', token, {
    method: 'POST',
    body: JSON.stringify(values),
  }),
  updateStudent: (token, id, values) => request(`/api/students/${id}`, token, {
    method: 'PUT',
    body: JSON.stringify(values),
  }),
  deleteStudent: (token, id) => request(`/api/students/${id}`, token, { method: 'DELETE' }),
  courses: (token) => request('/api/courses', token),
  createCourse: (token, values) => request('/api/courses', token, {
    method: 'POST',
    body: JSON.stringify(values),
  }),
  updateCourse: (token, id, values) => request(`/api/courses/${id}`, token, {
    method: 'PUT',
    body: JSON.stringify(values),
  }),
  deleteCourse: (token, id) => request(`/api/courses/${id}`, token, { method: 'DELETE' }),
  marks: (token, studentId, courseId) => request(
    `/api/marks?studentId=${studentId}&courseId=${courseId}`,
    token,
  ),
  saveMark: (token, values, id) => request(id ? `/api/marks/${id}` : '/api/marks', token, {
    method: id ? 'PUT' : 'POST',
    body: JSON.stringify(values),
  }),
  enroll: (token, courseId, studentId) => request(`/api/courses/${courseId}/enrollments`, token, {
    method: 'POST',
    body: JSON.stringify({ studentId }),
  }),
};

const navigation = [
  { id: 'overview', label: 'Overview', icon: '◫' },
  { id: 'students', label: 'Students', icon: '♙' },
  { id: 'courses', label: 'Courses', icon: '▤' },
  { id: 'marks', label: 'Marks & results', icon: '▥' },
];

function App() {
  const [session, setSession] = useState(null);
  const [page, setPage] = useState('overview');
  const [students, setStudents] = useState([]);
  const [courses, setCourses] = useState([]);
  const [marks, setMarks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [studentId, setStudentId] = useState('');
  const [courseId, setCourseId] = useState('');
  const [editingStudent, setEditingStudent] = useState(null);
  const [editingCourse, setEditingCourse] = useState(null);
  const [editingMark, setEditingMark] = useState(null);
  const [loginEmail, setLoginEmail] = useState('');
  const [loginPassword, setLoginPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [registerMode, setRegisterMode] = useState(false);

  async function loadPortal(activeSession = session) {
    if (!activeSession) return;
    setLoading(true);
    setError('');
    try {
      const [courseRows, studentRows] = await Promise.all([
        api.courses(activeSession.accessToken),
        activeSession.role === 'STUDENT' ? Promise.resolve([]) : api.students(activeSession.accessToken),
      ]);
      const selectedStudentId = activeSession.role === 'STUDENT'
        ? activeSession.studentId
        : studentRows[0]?.id;
      const selectedCourseId = courseRows[0]?.id;
      let markRows = [];
      if (selectedStudentId && selectedCourseId) {
        markRows = await api.marks(activeSession.accessToken, selectedStudentId, selectedCourseId);
      }
      setStudents(studentRows);
      setCourses(courseRows);
      setStudentId(selectedStudentId ? String(selectedStudentId) : '');
      setCourseId(selectedCourseId ? String(selectedCourseId) : '');
      setMarks(markRows);
    } catch (loadError) {
      setError(loadError.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (session) void loadPortal(session);
  }, [session]);

  async function submitLogin(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const result = registerMode
        ? await api.register(loginEmail, loginPassword, firstName, lastName)
        : await api.login(loginEmail, loginPassword);
      setSession(result);
      setPage('overview');
      setLoginPassword('');
      setFirstName('');
      setLastName('');
      setNotice(registerMode ? 'Student account created. You are signed in.' : '');
    } catch (loginError) {
      setError(loginError.message);
    } finally {
      setBusy(false);
    }
  }

  async function reloadMarks(nextStudentId = studentId, nextCourseId = courseId) {
    if (!nextStudentId || !nextCourseId) {
      setMarks([]);
      return;
    }
    try {
      setMarks(await api.marks(session.accessToken, nextStudentId, nextCourseId));
      setError('');
    } catch (loadError) {
      setError(loadError.message);
    }
  }

  async function saveStudent(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const values = Object.fromEntries(new FormData(event.currentTarget).entries());
      const updated = editingStudent
        ? await api.updateStudent(session.accessToken, editingStudent.id, values)
        : await api.createStudent(session.accessToken, values);
      setNotice(`${updated.firstName} ${updated.lastName} saved.`);
      setEditingStudent(null);
      await loadPortal(session);
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setBusy(false);
    }
  }

  async function removeStudent(student) {
    if (!window.confirm(`Delete ${student.firstName} ${student.lastName}?`)) return;
    setBusy(true);
    try {
      await api.deleteStudent(session.accessToken, student.id);
      setNotice('Student profile deleted.');
      await loadPortal(session);
    } catch (removeError) {
      setError(removeError.message);
    } finally {
      setBusy(false);
    }
  }

  async function saveCourse(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const formData = new FormData(event.currentTarget);
      const values = {
        code: formData.get('code'),
        name: formData.get('name'),
        credits: Number(formData.get('credits')),
      };
      if (editingCourse) {
        await api.updateCourse(session.accessToken, editingCourse.id, values);
        setNotice('Course updated.');
      } else {
        await api.createCourse(session.accessToken, values);
        setNotice('Course created.');
      }
      setEditingCourse(null);
      await loadPortal(session);
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setBusy(false);
    }
  }

  async function removeCourse(course) {
    if (!window.confirm(`Delete ${course.code} - ${course.name}?`)) return;
    setBusy(true);
    try {
      await api.deleteCourse(session.accessToken, course.id);
      setNotice('Course deleted.');
      await loadPortal(session);
    } catch (removeError) {
      setError(removeError.message);
    } finally {
      setBusy(false);
    }
  }

  async function saveMark(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const formData = new FormData(event.currentTarget);
      const values = {
        studentId: Number(formData.get('studentId')),
        courseId: Number(formData.get('courseId')),
        assessment: formData.get('assessment'),
        score: Number(formData.get('score')),
      };
      await api.saveMark(session.accessToken, values, editingMark?.id);
      setNotice(editingMark ? 'Mark updated and event published.' : 'Mark recorded and event published.');
      setEditingMark(null);
      await reloadMarks(values.studentId, values.courseId);
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setBusy(false);
    }
  }

  async function enroll(course) {
    const ownId = session.role === 'STUDENT' ? session.studentId : Number(studentId);
    if (!ownId) {
      setError('Select a student profile before creating an enrollment.');
      return;
    }
    setBusy(true);
    try {
      await api.enroll(session.accessToken, course.id, ownId);
      setNotice(`Enrollment saved for ${course.code}.`);
      setCourseId(String(course.id));
      await reloadMarks(String(ownId), String(course.id));
    } catch (enrollError) {
      setError(enrollError.message);
    } finally {
      setBusy(false);
    }
  }

  const selectedCourse = courses.find((course) => String(course.id) === courseId);
  const totalStudents = students.length;
  const totalCourses = courses.length;
  const average = useMemo(() => marks.length
    ? Math.round(marks.reduce((sum, mark) => sum + mark.score, 0) / marks.length)
    : 0, [marks]);

  if (!session) {
    return (
      <main className="auth-page">
        <section className="auth-intro">
          <a className="brand" href="#login"><span className="brand-icon">c</span> campusly<span className="brand-period">.</span></a>
          <div className="intro-copy">
            <p className="eyebrow">STUDENT ACADEMIC PORTAL</p>
            <h1>Make room<br />for <em>what’s next.</em></h1>
            <p>One calm workspace for student records, courses, and academic progress.</p>
          </div>
          <div className="intro-note"><span className="note-line" /> A connected campus, built around you.</div>
        </section>
        <section className="auth-form-wrap" id="login">
          <div className="auth-card">
            <div className="auth-mark">↗</div>
            <p className="eyebrow">{registerMode ? 'CREATE YOUR ACCOUNT' : 'WELCOME BACK'}</p>
            <h2>{registerMode ? 'Join Campusly' : 'Sign in to your portal'}</h2>
            <p className="auth-subtitle">Use your campus credentials to continue.</p>
            {error && <div className="alert error" role="alert">{error}</div>}
            <form className="stack-form" onSubmit={submitLogin}>
              {registerMode && <><label>First name<input value={firstName} onChange={(event) => setFirstName(event.target.value)} autoComplete="given-name" required /></label><label>Last name<input value={lastName} onChange={(event) => setLastName(event.target.value)} autoComplete="family-name" required /></label></>}
              <label>Email address<input type="email" autoComplete="username" value={loginEmail} onChange={(event) => setLoginEmail(event.target.value)} placeholder="you@campus.edu" required /></label>
              <label>Password<input type="password" autoComplete={registerMode ? 'new-password' : 'current-password'} minLength={registerMode ? 12 : undefined} value={loginPassword} onChange={(event) => setLoginPassword(event.target.value)} placeholder={registerMode ? 'At least 12 characters' : 'Enter your password'} required /></label>
              <button className="primary-button wide" type="submit" disabled={busy}>{busy ? 'Please wait…' : registerMode ? 'Create student account' : 'Sign in'} <span>→</span></button>
            </form>
            <button className="text-button auth-switch" type="button" onClick={() => { setRegisterMode((current) => !current); setError(''); }}>
              {registerMode ? 'Already registered? Sign in' : 'New student? Create an account'}
            </button>
            <div className="auth-foot"><span className="secure-dot" /> Secured with short-lived JWT access tokens</div>
          </div>
          <span className="auth-copyright">© 2026 Campusly Academic Portal</span>
        </section>
      </main>
    );
  }

  return (
    <div className="portal-shell">
      <aside className="sidebar">
        <a className="brand side-brand" href="#top"><span className="brand-icon">c</span> campusly<span className="brand-period">.</span></a>
        <div className="side-label">WORKSPACE</div>
        <nav aria-label="Main navigation">
          {navigation.map((item) => (
            <button className={`nav-item ${page === item.id ? 'active' : ''}`} key={item.id} onClick={() => { setPage(item.id); setError(''); }}>
              <span className="nav-glyph">{item.icon}</span>{item.label}
              {item.id === 'students' && <span className="nav-count">{totalStudents}</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-spacer" />
        <div className="sidebar-status"><span className="secure-dot" /><span><b>Campus services</b><small>Connected through gateway</small></span></div>
        <button className="profile-button" onClick={() => { setSession(null); setStudents([]); setCourses([]); setMarks([]); }}>
          <span className="avatar">{session.email.slice(0, 1).toUpperCase()}</span>
          <span className="profile-copy"><b>{session.email.split('@')[0]}</b><small>{session.role}</small></span>
          <span className="logout-glyph">↗</span>
        </button>
      </aside>
      <main className="main-content" id="top">
        <header className="topbar">
          <div><span className="crumb">PORTAL</span><span className="crumb-slash">/</span><span className="crumb-current">{navigation.find((item) => item.id === page)?.label}</span></div>
          <div className="topbar-right"><span className="live-indicator"><i /> API CONNECTED</span><span className="today-label">ACADEMIC SERVICES</span></div>
        </header>
        <div className="content-wrap">
          <section className="welcome-row">
            <div><p className="eyebrow">TUESDAY, 29 DECEMBER 2026 <span className="tiny-divider">/</span> {session.role}</p><h1>{page === 'overview' ? <>Good to see you, <em>{session.email.split('@')[0]}.</em></> : navigation.find((item) => item.id === page)?.label}</h1><p className="welcome-copy">{page === 'overview' ? 'Here’s what’s happening across your academic workspace.' : `Manage ${page === 'marks' ? 'assessment records and student progress' : page} in your academic workspace.`}</p></div>
            <button className="outline-button" type="button" onClick={() => loadPortal()} disabled={loading}><span className={loading ? 'spin' : ''}>↻</span> Refresh data</button>
          </section>
          {notice && <div className="alert success" role="status">{notice}<button onClick={() => setNotice('')} aria-label="Dismiss message">×</button></div>}
          {error && <div className="alert error" role="alert">{error}<button onClick={() => setError('')} aria-label="Dismiss error">×</button></div>}
          {loading && <div className="loading-banner"><span className="loader" /> Loading live records from the API Gateway…</div>}
          {!loading && page === 'overview' && (
            <>
              <section className="metric-grid">
                <Metric label="Registered students" value={session.role === 'STUDENT' ? '01' : totalStudents.toString().padStart(2, '0')} detail="Across the portal" icon="♙" tone="sage" />
                <Metric label="Active courses" value={totalCourses.toString().padStart(2, '0')} detail="Available to learners" icon="▤" tone="sand" />
                <Metric label="Your average" value={`${average}%`} detail={`${marks.length} assessments recorded`} icon="↗" tone="blue" />
              </section>
              <section className="overview-grid">
                <article className="surface course-overview">
                  <div className="section-heading"><div><p className="eyebrow">THE CATALOG</p><h2>Courses to explore</h2></div><button className="text-button" onClick={() => setPage('courses')}>View all <span>→</span></button></div>
                  {courses.length ? courses.slice(0, 3).map((course, index) => <CourseRow key={course.id} course={course} index={index} onSelect={() => { setPage('courses'); setCourseId(String(course.id)); }} />) : <EmptyState title="No courses yet" copy="Course records will appear here once they are added." />}
                </article>
                <article className="surface results-overview">
                  <div className="section-heading"><div><p className="eyebrow">YOUR PROGRESS</p><h2>Recent marks</h2></div><button className="text-button" onClick={() => setPage('marks')}>All marks <span>→</span></button></div>
                  {marks.length ? marks.slice(0, 4).map((mark) => <MarkRow key={mark.id} mark={mark} />) : <EmptyState title="No marks to show" copy="Results appear here as your assessments are published." />}
                </article>
              </section>
              <section className="architecture-note"><span className="architecture-icon">✳</span><div><b>Built for a connected campus</b><p>React · Spring Boot microservices · Eureka · Kafka · JWT</p></div><span className="architecture-status"><i /> SYSTEM ONLINE</span></section>
            </>
          )}
          {!loading && page === 'students' && <StudentsPage students={students} role={session.role} editingStudent={editingStudent} setEditingStudent={setEditingStudent} saveStudent={saveStudent} removeStudent={removeStudent} busy={busy} />}
          {!loading && page === 'courses' && <CoursesPage courses={courses} role={session.role} editingCourse={editingCourse} setEditingCourse={setEditingCourse} saveCourse={saveCourse} removeCourse={removeCourse} enroll={enroll} busy={busy} />}
          {!loading && page === 'marks' && <MarksPage marks={marks} students={students} courses={courses} role={session.role} studentId={studentId} courseId={courseId} setStudentId={(value) => { setStudentId(value); void reloadMarks(value, courseId); }} setCourseId={(value) => { setCourseId(value); void reloadMarks(studentId, value); }} saveMark={saveMark} editingMark={editingMark} setEditingMark={setEditingMark} busy={busy} />}
          <footer className="content-footer"><span>Campusly <b>ACADEMIC PORTAL</b></span><span>Service health &nbsp;·&nbsp; <span className="footer-online">All systems operational</span></span></footer>
        </div>
      </main>
    </div>
  );
}

function Metric({ label, value, detail, icon, tone }) {
  return <article className={`metric-card ${tone}`}><div className="metric-top"><span>{label}</span><span className="metric-icon">{icon}</span></div><strong>{value}</strong><small>{detail}</small></article>;
}

function CourseRow({ course, index, onSelect }) {
  const colors = ['sage', 'blue', 'sand'];
  return <button className="course-row" onClick={onSelect}><span className={`course-monogram ${colors[index % colors.length]}`}>{course.code?.slice(0, 2)}</span><span className="course-info"><b>{course.name}</b><small>{course.code} <i /> {course.credits} credits</small></span><span className="row-arrow">↗</span></button>;
}

function MarkRow({ mark }) {
  return <div className="mark-row"><span className="mark-mini-icon">A</span><span className="mark-copy"><b>{mark.assessment}</b><small>Course #{mark.courseId}</small></span><span className="score-pill">{mark.score}%</span></div>;
}

function EmptyState({ title, copy }) {
  return <div className="empty-state"><span className="empty-symbol">◌</span><b>{title}</b><p>{copy}</p></div>;
}

function StudentsPage({ students, role, editingStudent, setEditingStudent, saveStudent, removeStudent, busy }) {
  const canManage = role === 'ADMIN';
  return <section className="surface data-surface"><div className="section-heading"><div><p className="eyebrow">PEOPLE DIRECTORY</p><h2>Student profiles <span className="heading-count">{students.length}</span></h2></div></div>
    {canManage && <form className="inline-form student-inline-form" onSubmit={saveStudent}><input aria-label="First name" name="firstName" placeholder="First name" defaultValue={editingStudent?.firstName || ''} required /><input aria-label="Last name" name="lastName" placeholder="Last name" defaultValue={editingStudent?.lastName || ''} required /><input aria-label="Student email" name="email" type="email" placeholder="student@campus.edu" defaultValue={editingStudent?.email || ''} required /><button className="primary-button" disabled={busy}>{editingStudent ? 'Save changes' : 'Add student'}</button>{editingStudent && <button className="outline-button" type="button" onClick={() => setEditingStudent(null)}>Cancel</button>}</form>}
    <div className="table-scroll"><table><thead><tr><th>STUDENT</th><th>EMAIL</th><th>ID</th>{canManage && <th>ACTIONS</th>}</tr></thead><tbody>{students.map((student) => <tr key={student.id}><td><span className="table-person"><span className="avatar small">{student.firstName?.[0]}{student.lastName?.[0]}</span><b>{student.firstName} {student.lastName}</b></span></td><td>{student.email}</td><td>#{student.id}</td>{canManage && <td><button className="table-action" onClick={() => setEditingStudent(student)}>Edit</button><button className="table-action danger" onClick={() => removeStudent(student)}>Delete</button></td>}</tr>)}</tbody></table></div>
    {!students.length && <EmptyState title="No student profiles" copy="Add a student profile to start the directory." />}
  </section>;
}

function CoursesPage({ courses, role, editingCourse, setEditingCourse, saveCourse, removeCourse, enroll, busy }) {
  const canManage = role === 'ADMIN';
  return <section className="surface data-surface"><div className="section-heading"><div><p className="eyebrow">LEARNING CATALOG</p><h2>Courses <span className="heading-count">{courses.length}</span></h2></div></div>
    {canManage && <form className="inline-form" onSubmit={saveCourse}><input aria-label="Course code" name="code" placeholder="Course code" defaultValue={editingCourse?.code || ''} required /><input aria-label="Course name" name="name" placeholder="Course name" defaultValue={editingCourse?.name || ''} required /><input aria-label="Credits" name="credits" type="number" min="1" max="10" placeholder="Credits" defaultValue={editingCourse?.credits || 3} required /><button className="primary-button" disabled={busy}>{editingCourse ? 'Save course' : 'Add course'}</button>{editingCourse && <button className="outline-button" type="button" onClick={() => setEditingCourse(null)}>Cancel</button>}</form>}
    <div className="course-grid">{courses.map((course, index) => <article className="catalog-card" key={course.id}><div className="catalog-top"><span className="course-monogram sage">{course.code?.slice(0, 2)}</span><span className="catalog-code">{course.code}</span></div><h3>{course.name}</h3><p>{course.credits} credits <span>·</span> Course ID {course.id}</p><div className="catalog-actions"><button className="outline-button" onClick={() => enroll(course)} disabled={busy}>Enroll <span>→</span></button>{canManage && <><button className="table-action" onClick={() => setEditingCourse(course)}>Edit</button><button className="table-action danger" onClick={() => removeCourse(course)}>Delete</button></>}</div></article>)}</div>
    {!courses.length && <EmptyState title="No courses available" copy="Add a course to populate the academic catalog." />}
  </section>;
}

function MarksPage({ marks, students, courses, role, studentId, courseId, setStudentId, setCourseId, saveMark, editingMark, setEditingMark, busy }) {
  const canManage = role === 'ADMIN' || role === 'FACULTY';
  return <section className="surface data-surface"><div className="section-heading"><div><p className="eyebrow">ASSESSMENT RECORDS</p><h2>Marks & results</h2></div></div>
    <div className="filter-row">{role !== 'STUDENT' && <label>Student<select value={studentId} onChange={(event) => setStudentId(event.target.value)}><option value="">Select student</option>{students.map((student) => <option key={student.id} value={student.id}>{student.firstName} {student.lastName}</option>)}</select></label>}<label>Course<select value={courseId} onChange={(event) => setCourseId(event.target.value)}><option value="">Select course</option>{courses.map((course) => <option key={course.id} value={course.id}>{course.code} — {course.name}</option>)}</select></label></div>
    {canManage && <form className="inline-form" onSubmit={saveMark}><input aria-label="Student ID" name="studentId" type="number" min="1" placeholder="Student ID" defaultValue={editingMark?.studentId || studentId} required /><input aria-label="Course ID" name="courseId" type="number" min="1" placeholder="Course ID" defaultValue={editingMark?.courseId || courseId} required /><input aria-label="Assessment" name="assessment" placeholder="Assessment name" defaultValue={editingMark?.assessment || ''} required /><input aria-label="Score" name="score" type="number" min="0" max="100" placeholder="Score" defaultValue={editingMark?.score ?? ''} required /><button className="primary-button" disabled={busy}>{editingMark ? 'Update mark' : 'Record mark'}</button>{editingMark && <button className="outline-button" type="button" onClick={() => setEditingMark(null)}>Cancel</button>}</form>}
    <div className="table-scroll"><table><thead><tr><th>ASSESSMENT</th><th>STUDENT</th><th>COURSE</th><th>SCORE</th>{canManage && <th>ACTIONS</th>}</tr></thead><tbody>{marks.map((mark) => <tr key={mark.id}><td><b>{mark.assessment}</b></td><td>#{mark.studentId}</td><td>#{mark.courseId}</td><td><span className={`grade-pill ${mark.score >= 80 ? 'good' : mark.score >= 60 ? 'mid' : 'low'}`}>{mark.score}%</span></td>{canManage && <td><button className="table-action" onClick={() => setEditingMark(mark)}>Edit</button></td>}</tr>)}</tbody></table></div>
    {!marks.length && <EmptyState title="No assessment marks" copy="Marks appear after an authorized faculty member records an assessment." />}
  </section>;
}

export default App;
