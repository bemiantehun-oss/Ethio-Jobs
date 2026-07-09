const http = require('http');

function request(path, method = 'GET', body = null, token = null) {
  const options = {
    hostname: 'localhost',
    port: 8080,
    path,
    method,
    headers: {
      'Content-Type': 'application/json',
    },
  };
  if (token) options.headers.Authorization = `Bearer ${token}`;
  return new Promise((resolve, reject) => {
    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => (data += chunk));
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, body: data ? JSON.parse(data) : null });
        } catch (err) {
          resolve({ status: res.statusCode, body: data });
        }
      });
    });
    req.on('error', reject);
    if (body) req.write(JSON.stringify(body));
    req.end();
  });
}

function randomEmail() {
  return `company+${Date.now()}@example.com`;
}

(async () => {
  try {
    const email = randomEmail();
    console.log('Registering company user with email', email);
    const register = await request('/api/auth/register', 'POST', {
      fullName: 'Test Company',
      email,
      password: 'Test1234!',
      role: 'COMPANY',
      phone: '+251911000000',
      location: 'Addis Ababa',
    });
    console.log('register status', register.status, register.body?.message || register.body);

    const adminLogin = await request('/api/auth/login', 'POST', {
      email: 'admin@ethiojobsconnect.com',
      password: 'ChangeMe123!'
    });
    const adminToken = adminLogin.body?.accessToken;
    if (!adminToken) throw new Error('Admin login failed');
    console.log('Admin login ok');

    const users = await request('/api/admin/users', 'GET', null, adminToken);
    console.log('admin users', users.status, users.body?.length);
    const companyUser = users.body?.find((u) => u.email === email);
    if (!companyUser) throw new Error('Company user not found in admin users list');

    const approve = await request(`/api/admin/users/${companyUser.id}/approve`, 'PUT', null, adminToken);
    console.log('approve status', approve.status, approve.body);

    const tokenResponse = await request(`/api/auth/verification-token/${encodeURIComponent(companyUser.email)}`, 'GET', null, adminToken);
    console.log('token status', tokenResponse.status, tokenResponse.body);
    const verifyToken = tokenResponse.body?.token;
    if (!verifyToken) {
      throw new Error('Verification token not found');
    }

    const verify = await request(`/api/auth/verify-email/${verifyToken}`, 'GET');
    console.log('verify status', verify.status, verify.body);

    const login = await request('/api/auth/login', 'POST', {
      email,
      password: 'Test1234!',
    });
    const token = login.body?.accessToken;
    console.log('company login status', login.status, login.body?.user?.role);
    if (!token) throw new Error('Company login failed');

    const profile = await request('/api/profiles/me', 'PUT', {
      companyName: 'Test Company LLC',
      industry: 'Technology',
      description: 'Test company profile for job posting',
      website: 'https://example.com',
      size: '10-50',
      location: 'Addis Ababa',
    }, token);
    console.log('profile update status', profile.status, profile.body?.companyProfile?.companyName);

    const post = await request('/api/jobs', 'POST', {
      title: 'Company Flow Test Job',
      description: 'Job description',
      requirements: 'Job requirements',
      type: 'FULL_TIME',
      category: 'Engineering',
      salaryMin: 1000,
      salaryMax: 2000,
      currency: 'ETB',
      location: 'Addis Ababa',
      deadline: '2027-01-01',
      status: 'OPEN',
      featured: false,
    }, token);
    console.log('job post status', post.status, post.body);
  } catch (err) {
    console.error('ERROR', err.message || err);
    process.exit(1);
  }
})();