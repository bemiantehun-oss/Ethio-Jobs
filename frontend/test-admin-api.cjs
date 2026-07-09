const http = require('http');

function request(path, method='GET', body=null, token=null) {
  const options = {
    hostname: 'localhost',
    port: 8080,
    path,
    method,
    headers: {
      'Content-Type': 'application/json',
    },
  };
  if (token) options.headers['Authorization'] = `Bearer ${token}`;
  return new Promise((resolve, reject) => {
    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => data += chunk);
      res.on('end', () => {
        try {
          const parsed = data ? JSON.parse(data) : null;
          resolve({ status: res.statusCode, body: parsed });
        } catch (e) {
          resolve({ status: res.statusCode, body: data });
        }
      });
    });
    req.on('error', reject);
    if (body) req.write(JSON.stringify(body));
    req.end();
  });
}

(async () => {
  try {
    console.log('Logging in as admin...');
    const login = await request('/api/auth/login', 'POST', { email: 'admin@ethiojobsconnect.com', password: 'ChangeMe123!' });
    console.log('Login status:', login.status);
    console.log('Login body:', login.body);
    const token = login.body?.accessToken;
    if (!token) {
      console.error('No access token returned');
      process.exit(1);
    }

    console.log('Posting job...');
    const job = {
      title: 'Test Job from Script',
      description: 'Description',
      requirements: 'Requirements',
      type: 'FULL_TIME',
      category: 'Engineering',
      salaryMin: 0,
      salaryMax: 0,
      currency: 'ETB',
      location: 'Addis Ababa',
      deadline: '2027-01-01',
      status: 'OPEN',
      featured: false
    };
    const post = await request('/api/jobs', 'POST', job, token);
    console.log('Post status:', post.status);
    console.log('Post body:', post.body);
  } catch (err) {
    console.error('Error:', err.message || err);
    process.exit(1);
  }
})();
