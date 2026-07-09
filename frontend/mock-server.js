const http = require('http');

const PORT = 8081;
const users = [];

function parseJson(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', (chunk) => (body += chunk));
    req.on('end', () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch (err) {
        reject(err);
      }
    });
    req.on('error', reject);
  });
}

const server = http.createServer(async (req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') {
    res.writeHead(204);
    return res.end();
  }

  if (req.url === '/api/auth/health' && req.method === 'GET') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    return res.end(JSON.stringify({ status: 'ok' }));
  }

  if (req.url === '/api/auth/register' && req.method === 'POST') {
    try {
      const data = await parseJson(req);
      if (!data.email || !data.password) {
        res.writeHead(400, { 'Content-Type': 'application/json' });
        return res.end(JSON.stringify({ message: 'Email and password are required' }));
      }
      if (users.find((u) => u.email === data.email)) {
        res.writeHead(400, { 'Content-Type': 'application/json' });
        return res.end(JSON.stringify({ message: 'User already exists' }));
      }
      const user = { id: users.length + 1, fullName: data.fullName || 'User', role: data.role || 'JOB_SEEKER', location: data.location || '', phone: data.phone || '', email: data.email };
      users.push({ ...user, password: data.password });
      res.writeHead(200, { 'Content-Type': 'application/json' });
      return res.end(JSON.stringify({ message: 'Registration successful', user, accessToken: 'mock-access-token', refreshToken: 'mock-refresh-token' }));
    } catch (err) {
      res.writeHead(500, { 'Content-Type': 'application/json' });
      return res.end(JSON.stringify({ message: 'Invalid JSON' }));
    }
  }

  if (req.url === '/api/auth/login' && req.method === 'POST') {
    try {
      const data = await parseJson(req);
      const stored = users.find((u) => u.email === data.email && u.password === data.password);
      if (!stored) {
        res.writeHead(401, { 'Content-Type': 'application/json' });
        return res.end(JSON.stringify({ message: 'Invalid credentials' }));
      }
      const { password, ...user } = stored;
      res.writeHead(200, { 'Content-Type': 'application/json' });
      return res.end(JSON.stringify({ message: 'Login successful', user, accessToken: 'mock-access-token', refreshToken: 'mock-refresh-token' }));
    } catch (err) {
      res.writeHead(500, { 'Content-Type': 'application/json' });
      return res.end(JSON.stringify({ message: 'Invalid JSON' }));
    }
  }

  // fallback
  res.writeHead(404, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify({ message: 'Not found' }));
});

server.listen(PORT, () => console.log(`Mock backend listening on http://localhost:${PORT}`));
