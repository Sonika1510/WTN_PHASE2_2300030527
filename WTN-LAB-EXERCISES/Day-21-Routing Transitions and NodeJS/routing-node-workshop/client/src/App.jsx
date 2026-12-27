import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import SiteLayout from './components/SiteLayout.jsx';
import StudentDirectoryLayout from './components/StudentDirectoryLayout.jsx';
import HomePage from './pages/HomePage.jsx';
import StudentListPage from './pages/StudentListPage.jsx';
import StudentDetailPage from './pages/StudentDetailPage.jsx';
import CoursesPage from './pages/CoursesPage.jsx';
import AboutPage from './pages/AboutPage.jsx';
import NodePage from './pages/NodePage.jsx';

export default function App() {
  return <BrowserRouter><Routes><Route element={<SiteLayout />}><Route index element={<HomePage />} /><Route path="students" element={<StudentDirectoryLayout />}><Route index element={<StudentListPage />} /><Route path=":studentId" element={<StudentDetailPage />} /></Route><Route path="courses" element={<CoursesPage />} /><Route path="about" element={<AboutPage />} /><Route path="nodejs" element={<NodePage />} /><Route path="*" element={<Navigate to="/" replace />} /></Route></Routes></BrowserRouter>;
}
