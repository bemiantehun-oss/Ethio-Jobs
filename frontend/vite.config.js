import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

const mockUsers = [];

function parseJsonBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', (chunk) => {
      body += chunk;
    });
    req.on('end', () => {
      try {
        resolve(JSON.parse(body || '{}'));
      } catch (error) {
        reject(error);
      }
    });
    req.on('error', reject);
  });
}

const mockJobs = [
  {
    id: 1,
    title: 'Senior React Developer',
    description: 'Looking for an experienced React developer',
    location: 'Addis Ababa',
    type: 'FULL_TIME',
    salary: '50000-70000',
    company: { id: 1, name: 'Tech Corp', logo: '' },
    createdAt: new Date().toISOString(),
  },
  {
    id: 2,
    title: 'UI/UX Designer',
    description: 'Design amazing user interfaces',
    location: 'Addis Ababa',
    type: 'FULL_TIME',
    salary: '40000-55000',
    company: { id: 2, name: 'Design Studio', logo: '' },
    createdAt: new Date().toISOString(),
  },
];

const mockApplications = [];
const mockSavedJobs = [];
const mockNotifications = [];

// Initialize with sample saved jobs
function initializeSavedJobs() {
  mockSavedJobs.push({ id: 1, jobId: 1, job: mockJobs[0] });
  mockSavedJobs.push({ id: 2, jobId: 2, job: mockJobs[1] });
}

function mockAuthPlugin() {
  return {
    name: 'mock-auth',
    configureServer(server) {
      // Initialize saved jobs on server start
      initializeSavedJobs();
      
      server.middlewares.use(async (req, res, next) => {
        if (!req.url?.startsWith('/api')) {
          return next();
        }

        try {
          // Auth endpoints
          if (req.url === '/api/auth/register' && req.method === 'POST') {
            const data = await parseJsonBody(req);
            if (!data.email || !data.password) {
              res.statusCode = 400;
              res.setHeader('Content-Type', 'application/json');
              res.end(JSON.stringify({ message: 'Email and password are required' }));
              return;
            }

            if (mockUsers.some((user) => user.email === data.email)) {
              res.statusCode = 400;
              res.setHeader('Content-Type', 'application/json');
              res.end(JSON.stringify({ message: 'User already exists' }));
              return;
            }

            const user = {
              id: mockUsers.length + 1,
              fullName: data.fullName ?? 'User',
              role: data.role ?? 'JOB_SEEKER',
              location: data.location ?? 'Addis Ababa',
              phone: data.phone ?? '',
              email: data.email,
            };
            mockUsers.push({ ...user, password: data.password });

            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({
              message: 'Registration successful',
              user,
              accessToken: 'mock-access-token',
              refreshToken: 'mock-refresh-token',
            }));
            return;
          }

          if (req.url === '/api/auth/login' && req.method === 'POST') {
            const data = await parseJsonBody(req);
            const stored = mockUsers.find((user) => user.email === data.email && user.password === data.password);
            if (!stored) {
              res.statusCode = 401;
              res.setHeader('Content-Type', 'application/json');
              res.end(JSON.stringify({ message: 'Invalid credentials' }));
              return;
            }

            const { password, ...user } = stored;
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({
              message: 'Login successful',
              user,
              accessToken: 'mock-access-token',
              refreshToken: 'mock-refresh-token',
            }));
            return;
          }

          // Jobs endpoints
          if (req.url === '/api/jobs' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(mockJobs));
            return;
          }

          if (req.url.startsWith('/api/jobs/search') && req.method === 'GET') {
            const url = new URL(req.url, 'http://localhost');
            const q = url.searchParams.get('q') || '';
            const location = url.searchParams.get('location') || '';
            const type = url.searchParams.get('type') || '';
            
            let filtered = mockJobs.filter((job) => {
              const matchesSearch = !q || job.title.toLowerCase().includes(q.toLowerCase()) || job.description.toLowerCase().includes(q.toLowerCase());
              const matchesLocation = !location || job.location === location;
              const matchesType = !type || job.type === type;
              return matchesSearch && matchesLocation && matchesType;
            });
            
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(filtered));
            return;
          }

          if (req.url === '/api/jobs' && req.method === 'POST') {
            const data = await parseJsonBody(req);
            const job = {
              id: mockJobs.length + 1,
              title: data.title,
              description: data.description,
              location: data.location,
              type: data.type,
              salary: data.salaryMin && data.salaryMax ? `${data.salaryMin}-${data.salaryMax}` : '',
              company: { id: 1, name: 'Your Company', logo: '' },
              createdAt: new Date().toISOString(),
            };
            mockJobs.push(job);
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Job posted', job }));
            return;
          }

          if (req.url.match(/^\/api\/jobs\/\d+$/) && req.method === 'GET') {
            const jobId = parseInt(req.url.split('/')[3]);
            const job = mockJobs.find((j) => j.id === jobId);
            if (!job) {
              res.statusCode = 404;
              res.setHeader('Content-Type', 'application/json');
              res.end(JSON.stringify({ message: 'Job not found' }));
              return;
            }
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(job));
            return;
          }

          if (req.url.match(/^\/api\/jobs\/\d+\/applications$/) && req.method === 'GET') {
            const jobId = parseInt(req.url.split('/')[3]);
            const jobApplications = mockApplications.filter((app) => app.jobId === jobId);
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(jobApplications));
            return;
          }

          // Notifications endpoints
          if (req.url === '/api/notifications' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(mockNotifications));
            return;
          }

          if (req.url === '/api/notifications/read-all' && req.method === 'PUT') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Notifications marked as read' }));
            return;
          }

          // Applications endpoints
          if (req.url === '/api/applications/my' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(mockApplications));
            return;
          }

          if (req.url === '/api/applications' && req.method === 'POST') {
            const data = await parseJsonBody(req);
            const application = {
              id: mockApplications.length + 1,
              jobId: data.jobId,
              coverLetter: data.coverLetter || '',
              status: 'REVIEWING',
              createdAt: new Date().toISOString(),
            };
            mockApplications.push(application);
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Application submitted', application }));
            return;
          }

          // Saved jobs endpoints
          if (req.url === '/api/saved-jobs' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify(mockSavedJobs));
            return;
          }

          if (req.url.match(/^\/api\/saved-jobs\/\d+$/) && req.method === 'POST') {
            const jobId = parseInt(req.url.split('/')[3]);
            const job = mockJobs.find((j) => j.id === jobId);
            if (job && !mockSavedJobs.find((s) => s.jobId === jobId)) {
              mockSavedJobs.push({
                id: mockSavedJobs.length + 1,
                jobId: jobId,
                job: job
              });
            }
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Job saved' }));
            return;
          }

          // Admin endpoints
          if (req.url === '/api/admin/stats' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({
              totalUsers: mockUsers.length,
              totalJobs: mockJobs.length,
              totalApplications: mockApplications.length,
            }));
            return;
          }

          // Profile endpoints
          if (req.url === '/api/profiles/me' && req.method === 'GET') {
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Profile retrieved' }));
            return;
          }

          if (req.url === '/api/profiles/me' && req.method === 'PUT') {
            const data = await parseJsonBody(req);
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({ message: 'Profile updated', profile: data }));
            return;
          }
        } catch (error) {
          res.statusCode = 500;
          res.setHeader('Content-Type', 'application/json');
          res.end(JSON.stringify({ message: 'Mock server error' }));
          return;
        }

        next();
      });
    },
  };
}

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
