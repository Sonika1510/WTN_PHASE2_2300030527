const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const { Buffer } = require('node:buffer');

const PORT = Number(process.env.PORT) || 3001;
const studentsFile = path.join(__dirname, 'students.json');
const allowedOrigin = 'http://localhost:5173';

function setCommonHeaders(response) {
  response.setHeader('Access-Control-Allow-Origin', allowedOrigin);
  response.setHeader('Access-Control-Allow-Methods', 'GET, OPTIONS');
  response.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  response.setHeader('X-Content-Type-Options', 'nosniff');
}

function sendJson(response, statusCode, data) {
  const body = Buffer.from(JSON.stringify(data, null, 2), 'utf8');
  response.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': body.length,
  });
  response.end(body);
}

async function readStudents() {
  const fileBuffer = await fs.promises.readFile(studentsFile);
  return JSON.parse(fileBuffer.toString('utf8'));
}

const server = http.createServer(async (request, response) => {
  setCommonHeaders(response);
  if (request.method === 'OPTIONS') {
    response.writeHead(204);
    response.end();
    return;
  }
  if (request.method !== 'GET') {
    sendJson(response, 405, { error: 'Method not allowed. Use GET.' });
    return;
  }

  const requestUrl = new URL(request.url, `http://${request.headers.host || 'localhost'}`);
  if (requestUrl.pathname === '/api/health') {
    sendJson(response, 200, { status: 'ok', service: 'student-json-server' });
    return;
  }
  if (requestUrl.pathname === '/api/students/export') {
    response.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
    const fileStream = fs.createReadStream(studentsFile);
    fileStream.on('error', (error) => {
      console.error('Unable to stream student data:', error.message);
      if (!response.headersSent) sendJson(response, 500, { error: 'Could not read student data.' });
      else response.destroy(error);
    });
    fileStream.pipe(response);
    return;
  }

  try {
    if (requestUrl.pathname === '/api/students') {
      const students = await readStudents();
      sendJson(response, 200, { count: students.length, students });
      return;
    }

    const studentMatch = requestUrl.pathname.match(/^\/api\/students\/([^/]+)$/);
    if (studentMatch) {
      const requestedId = decodeURIComponent(studentMatch[1]).toLowerCase();
      const students = await readStudents();
      const student = students.find((record) => record.id.toLowerCase() === requestedId);
      if (!student) {
        sendJson(response, 404, { error: 'Student not found.', studentId: studentMatch[1] });
        return;
      }
      sendJson(response, 200, { student });
      return;
    }

    sendJson(response, 404, { error: 'Route not found.', availableRoutes: ['/api/health', '/api/students', '/api/students/:studentId', '/api/students/export'] });
  } catch (error) {
    console.error('Student API error:', error.message);
    sendJson(response, 500, { error: 'Could not read student data.' });
  }
});

server.listen(PORT, () => {
  console.log(`Student JSON server listening at http://localhost:${PORT}`);
  console.log('Try GET /api/students or /api/students/ST-2418');
});

server.on('error', (error) => {
  console.error('Server failed to start:', error.message);
  process.exitCode = 1;
});
