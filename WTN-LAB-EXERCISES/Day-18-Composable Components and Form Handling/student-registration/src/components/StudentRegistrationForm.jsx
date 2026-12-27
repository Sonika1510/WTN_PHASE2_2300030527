import React, { useRef, useState } from 'react';
import FormField from './FormField.jsx';

const emptyValues = { studentName: '', rollNumber: '', email: '', department: '', gender: '' };
const departments = ['Computer Science', 'Information Technology', 'Electronics', 'Mechanical Engineering', 'Business Administration'];

function validate(values) {
  const errors = {};
  if (!values.studentName.trim()) errors.studentName = 'Enter the student name.';
  if (!values.rollNumber.trim()) errors.rollNumber = 'Enter the roll number.';
  else if (!/^[A-Za-z0-9][A-Za-z0-9/-]{2,19}$/.test(values.rollNumber.trim())) errors.rollNumber = 'Use 3–20 letters or numbers; hyphens and slashes are allowed.';
  if (!values.email.trim()) errors.email = 'Enter an email address.';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(values.email.trim())) errors.email = 'Enter a valid email address.';
  if (!values.department) errors.department = 'Choose a department.';
  if (!values.gender) errors.gender = 'Choose a gender option.';
  return errors;
}

function TextControl({ id, value, onChange, type = 'text', placeholder, autoComplete, name, 'aria-invalid': invalid, 'aria-describedby': describedBy }) {
  return <input id={id} aria-invalid={invalid} aria-describedby={describedBy} className="form-control" type={type} name={name} value={value} onChange={onChange} placeholder={placeholder} autoComplete={autoComplete} />;
}

function DepartmentControl({ id, value, onChange, name, 'aria-invalid': invalid, 'aria-describedby': describedBy }) {
  return <select id={id} aria-invalid={invalid} aria-describedby={describedBy} className="form-control" name={name} value={value} onChange={onChange}><option value="" disabled>Select a department</option>{departments.map((department) => <option key={department} value={department}>{department}</option>)}</select>;
}

function ControlledForm({ onRegister }) {
  const [values, setValues] = useState(emptyValues);
  const [errors, setErrors] = useState({});
  const change = (event) => {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
  };
  const submit = (event) => {
    event.preventDefault();
    const nextErrors = validate(values);
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length === 0) {
      onRegister({ ...values, studentName: values.studentName.trim(), rollNumber: values.rollNumber.trim(), email: values.email.trim() });
      setValues(emptyValues);
    }
  };

  return (
    <form className="registration-form" onSubmit={submit} noValidate>
      <div className="form-grid">
        <FormField id="controlled-name" label="Student name" error={errors.studentName}><TextControl name="studentName" value={values.studentName} onChange={change} placeholder="e.g. Maya Iyer" autoComplete="name" /></FormField>
        <FormField id="controlled-roll" label="Roll number" error={errors.rollNumber} hint="3–20 characters; letters, numbers, - or /"><TextControl name="rollNumber" value={values.rollNumber} onChange={change} placeholder="e.g. CS-2026-014" /></FormField>
        <FormField id="controlled-email" label="Email address" error={errors.email}><TextControl name="email" value={values.email} onChange={change} type="email" placeholder="student@example.edu" autoComplete="email" /></FormField>
        <FormField id="controlled-department" label="Department" error={errors.department}><DepartmentControl name="department" value={values.department} onChange={change} /></FormField>
        <FormField id="controlled-gender" label="Gender" error={errors.gender} className="full-width"><div className="gender-options">{['Female', 'Male', 'Non-binary', 'Prefer not to say'].map((gender) => <label className={`gender-option${values.gender === gender ? ' selected' : ''}`} key={gender}><input type="radio" name="gender" value={gender} checked={values.gender === gender} onChange={change} /><span className="radio-mark" />{gender}</label>)}</div></FormField>
      </div>
      <div className="form-bottom"><p><span className="required-mark">*</span> Required information</p><button className="submit-button" type="submit">Register student <span aria-hidden="true">↗</span></button></div>
    </form>
  );
}

function UncontrolledForm({ onRegister }) {
  const formRef = useRef(null);
  const [errors, setErrors] = useState({});

  const submit = (event) => {
    event.preventDefault();
    const formData = new FormData(formRef.current);
    const values = Object.fromEntries(formData.entries());
    const nextErrors = validate(values);
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length === 0) {
      onRegister({ ...values, studentName: values.studentName.trim(), rollNumber: values.rollNumber.trim(), email: values.email.trim() });
      formRef.current.reset();
    }
  };

  return (
    <form className="registration-form" ref={formRef} onSubmit={submit} noValidate>
      <div className="form-grid">
        <FormField id="uncontrolled-name" label="Student name" error={errors.studentName}><input className="form-control" name="studentName" placeholder="e.g. Maya Iyer" autoComplete="name" /></FormField>
        <FormField id="uncontrolled-roll" label="Roll number" error={errors.rollNumber} hint="3–20 characters; letters, numbers, - or /"><input className="form-control" name="rollNumber" placeholder="e.g. CS-2026-014" /></FormField>
        <FormField id="uncontrolled-email" label="Email address" error={errors.email}><input className="form-control" type="email" name="email" placeholder="student@example.edu" autoComplete="email" /></FormField>
        <FormField id="uncontrolled-department" label="Department" error={errors.department}><select className="form-control" name="department" defaultValue=""><option value="" disabled>Select a department</option>{departments.map((department) => <option key={department} value={department}>{department}</option>)}</select></FormField>
        <FormField id="uncontrolled-gender" label="Gender" error={errors.gender} className="full-width"><div className="gender-options">{['Female', 'Male', 'Non-binary', 'Prefer not to say'].map((gender) => <label className="gender-option" key={gender}><input type="radio" name="gender" value={gender} /><span className="radio-mark" />{gender}</label>)}</div></FormField>
      </div>
      <div className="form-bottom"><p><span className="required-mark">*</span> Required information</p><button className="submit-button" type="submit">Register student <span aria-hidden="true">↗</span></button></div>
    </form>
  );
}

export default function StudentRegistrationForm({ mode, onRegister }) {
  return mode === 'controlled' ? <ControlledForm onRegister={onRegister} /> : <UncontrolledForm onRegister={onRegister} />;
}
