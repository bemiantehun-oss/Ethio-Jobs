import { useEffect, useMemo, useState } from 'react';
import { Link, Navigate, NavLink, Outlet, Route, Routes, useNavigate, useParams } from 'react-router-dom';
import {
  BarChart,
  Bell,
  Briefcase,
  Building2,
  Check,
  FileText,
  LayoutDashboard,
  Loader2,
  LogOut,
  Plus,
  Save,
  Search,
  Shield,
  User,
} from 'lucide-react';
import {
  Bar,
  CartesianGrid,
  Line,
  LineChart,
  Pie,
  PieChart,
  Cell,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { api, apiError } from './api/client.js';
import { useAuth } from './state/AuthContext.jsx';

const LOCATIONS = ['Addis Ababa', 'Hawassa', 'Bahir Dar', 'Dire Dawa', 'Mekelle'];
const JOB_TYPES = ['FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'REMOTE'];
const ROLES = ['JOB_SEEKER', 'COMPANY', 'RECRUITER'];
const STATUS_OPTIONS = ['REVIEWING', 'SHORTLISTED', 'INTERVIEW', 'OFFERED', 'HIRED', 'REJECTED'];
const COLORS = ['#146356', '#d69e2e', '#2563eb', '#c2410c', '#7c3aed', '#0891b2'];

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<AuthPage mode="login" />} />
      <Route path="/register" element={<AuthPage mode="register" />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route path="/verify-email" element={<VerifyEmailPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<Shell />}>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/jobs" element={<JobsPage />} />
          <Route path="/jobs/:id" element={<JobDetailPage />} />
          <Route path="/applications" element={<ApplicationsPage />} />
          <Route path="/saved-jobs" element={<SavedJobsPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route element={<ProtectedRoute roles={['ADMIN']} />}>
            <Route path="/admin" element={<AdminPage />} />
          </Route>
          <Route element={<ProtectedRoute roles={['ADMIN', 'COMPANY', 'RECRUITER']} />}>
            <Route path="/analytics" element={<AnalyticsPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

function ProtectedRoute({ roles }) {
  const auth = useAuth();
  if (!auth.isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  if (roles?.length && !roles.includes(auth.user?.role)) {
    return <Navigate to="/" replace />;
  }
  return <Outlet />;
}

function Shell() {
  const auth = useAuth();
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    api
      .get('/notifications')
      .then((res) => setNotifications(Array.isArray(res.data) ? res.data : []))
      .catch(() => setNotifications([]));
  }, []);

  const unread = Array.isArray(notifications) ? notifications.filter((item) => !item.read).length : 0;
  const links = [
    { to: '/', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/jobs', label: 'Jobs', icon: Briefcase },
    auth.user?.role === 'JOB_SEEKER' && { to: '/applications', label: 'Applications', icon: FileText },
    auth.user?.role === 'JOB_SEEKER' && { to: '/saved-jobs', label: 'Saved', icon: Save },
    { to: '/profile', label: 'Profile', icon: User },
    { to: '/notifications', label: 'Alerts', icon: Bell, badge: unread },
    ['ADMIN', 'COMPANY', 'RECRUITER'].includes(auth.user?.role) && { to: '/analytics', label: 'Analytics', icon: BarChart },
    auth.user?.role === 'ADMIN' && { to: '/admin', label: 'Admin', icon: Shield },
  ].filter(Boolean);

  return (
    <div className="min-h-screen bg-mist">
      <aside className="fixed inset-y-0 left-0 hidden w-64 border-r border-slate-200 bg-white px-4 py-5 lg:block">
          <Link to="/" className="mb-7 flex items-center gap-3 px-2">
          <span className="grid h-10 w-10 place-items-center rounded-md bg-spruce text-white">
            <Building2 size={21} />
          </span>
          <span>
            <strong className="block text-lg leading-tight">Ethio Jobs</strong>
          </span>
        </Link>
        <nav className="space-y-1">
          {links.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center justify-between rounded-md px-3 py-2 text-sm font-semibold ${
                  isActive ? 'bg-spruce text-white' : 'text-slate-700 hover:bg-slate-100'
                }`
              }
            >
              <span className="flex items-center gap-2">
                <item.icon size={17} /> {item.label}
              </span>
              {item.badge > 0 && <span className="rounded-full bg-gold px-2 py-0.5 text-xs text-ink">{item.badge}</span>}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="lg:pl-64">
        <header className="sticky top-0 z-10 border-b border-slate-200 bg-white/95 px-4 py-3 backdrop-blur">
          <div className="flex items-center justify-between gap-3">
            <div>
              <p className="label">Ethiopian job market</p>
              <h1 className="text-xl font-bold text-ink">Ethio Jobs</h1>
            </div>
            <div className="flex items-center gap-2">
              <span className="hidden rounded-md bg-slate-100 px-3 py-2 text-sm font-semibold text-slate-700 sm:inline">
                {auth.user?.fullName} · {auth.user?.role}
              </span>
              <button className="btn-muted" onClick={auth.logout} title="Log out">
                <LogOut size={17} />
              </button>
            </div>
          </div>
          <nav className="mt-3 flex gap-2 overflow-auto lg:hidden">
            {links.map((item) => (
              <NavLink key={item.to} to={item.to} className="btn-muted whitespace-nowrap">
                <item.icon size={16} /> {item.label}
              </NavLink>
            ))}
          </nav>
        </header>
        <main className="mx-auto max-w-7xl px-4 py-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

function AuthPage({ mode }) {
  const auth = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ role: 'JOB_SEEKER', location: 'Addis Ababa' });
  const [state, setState] = useAsyncState();

  if (auth.isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  const submit = async (event) => {
    event.preventDefault();
    setState.loading();
    try {
      if (mode === 'login') {
        await auth.login({ email: form.email, password: form.password });
        navigate('/');
      } else {
        const response = await auth.register(form);
        setState.success(response.message);
        setTimeout(() => {
          navigate('/login');
        }, 1500);
      }
    } catch (error) {
      setState.error(apiError(error));
    }
  };

  return (
    <div className="grid min-h-screen bg-mist lg:grid-cols-[1fr_1.1fr]">
      <section className="flex items-center px-6 py-10 lg:px-12">
        <div className="w-full max-w-md">
          <div className="mb-8 flex items-center gap-3">
            <span className="grid h-11 w-11 place-items-center rounded-md bg-spruce text-white">
              <Building2 />
            </span>
              <div>
              <h1 className="text-2xl font-bold">Ethio Jobs</h1>
              <p className="text-sm text-slate-500">Track Jobs hiring all over Ethiopia</p>
            </div>
          </div>
          <form onSubmit={submit} className="panel space-y-4 p-5">
            <h2 className="text-lg font-bold">{mode === 'login' ? 'Sign in' : 'Create account'}</h2>
            {mode === 'register' && (
              <>
                <Input
                  label="Full name"
                  value={form.fullName}
                  onChange={(fullName) => setForm({ ...form, fullName })}
                  required
                  minLength={2}
                  maxLength={120}
                />
                <Select label="Role" value={form.role} onChange={(role) => setForm({ ...form, role })} options={ROLES} />
                <Select label="Location" value={form.location} onChange={(location) => setForm({ ...form, location })} options={LOCATIONS} />
                <Input
                  label="Phone"
                  value={form.phone}
                  onChange={(phone) => setForm({ ...form, phone })}
                  pattern="\+?[0-9 .()-]{7,30}"
                  title="Phone number must be 7-30 characters and may include +, spaces, dots, parentheses, or dashes"
                />
              </>
            )}
            <Input
              label="Email"
              type="email"
              value={form.email}
              onChange={(email) => setForm({ ...form, email })}
              required
            />
            <Input
              label="Password"
              type="password"
              value={form.password}
              onChange={(password) => setForm({ ...form, password })}
              required
              minLength={8}
              maxLength={72}
            />
            <StateMessage state={state} />
            <button className="btn-primary w-full" disabled={state.status === 'loading'}>
              {state.status === 'loading' && <Loader2 className="animate-spin" size={17} />}
              {mode === 'login' ? 'Sign in' : 'Register'}
            </button>
            <p className="text-center text-sm text-slate-600">
              {mode === 'login' ? 'Need an account?' : 'Already registered?'}{' '}
              <Link className="font-semibold text-spruce" to={mode === 'login' ? '/register' : '/login'}>
                {mode === 'login' ? 'Register' : 'Sign in'}
              </Link>
            </p>
          </form>
        </div>
      </section>
      <section className="hidden bg-[url('https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1600&q=80')] bg-cover bg-center lg:block">
        <div className="h-full bg-ink/35" />
      </section>
    </div>
  );
}

function VerifyEmailPage() {
  const [state, setState] = useAsyncState('loading');
  useEffect(() => {
    const token = new URLSearchParams(window.location.search).get('token');
    if (!token) {
      setState.error('Verification token is missing');
      return;
    }
    api.get(`/auth/verify-email/${token}`).then((res) => setState.success(res.data.message)).catch((error) => setState.error(apiError(error)));
  }, []);
  return (
    <CenteredPanel title="Email verification">
      <StateMessage state={state} />
      <Link className="btn-primary mt-4 w-full" to="/login">Continue to login</Link>
    </CenteredPanel>
  );
}

function ForgotPasswordPage() {
  const [form, setForm] = useState({ email: '' });
  const [state, setState] = useAsyncState();
  const navigate = useNavigate();

  const submit = async (event) => {
    event.preventDefault();
    setState.loading();
    try {
      await api.post('/auth/forgot-password', { email: form.email });
      setState.success('If this email exists, password reset instructions have been sent');
      setTimeout(() => navigate('/login'), 2000);
    } catch (error) {
      setState.error(apiError(error));
    }
  };

  return (
    <CenteredPanel title="Forgot password">
      <form onSubmit={submit} className="space-y-4">
        <p className="text-sm text-slate-600">Enter your account email and we'll send password reset instructions.</p>
        <Input label="Email" type="email" value={form.email} onChange={(email) => setForm({ ...form, email })} required placeholder="you@example.com" />
        <StateMessage state={state} />
        <button className="btn-primary w-full" disabled={state.status === 'loading'}>
          {state.status === 'loading' ? <Loader2 className="animate-spin" size={17} /> : 'Send reset link'}
        </button>
        <Link className="block text-center text-sm font-semibold text-spruce" to="/login">Back to login</Link>
      </form>
    </CenteredPanel>
  );
}

function ResetPasswordPage() {
  const [form, setForm] = useState({ token: '', newPassword: '' });
  const [state, setState] = useAsyncState();
  const navigate = useNavigate();

  useEffect(() => {
    const token = new URLSearchParams(window.location.search).get('token');
    if (token) {
      setForm((current) => ({ ...current, token }));
    }
  }, []);

  const submit = async (event) => {
    event.preventDefault();
    setState.loading();
    try {
      await api.post('/auth/reset-password', form);
      setState.success('Your password has been reset. You can now sign in.');
      setTimeout(() => navigate('/login'), 2000);
    } catch (error) {
      setState.error(apiError(error));
    }
  };

  return (
    <CenteredPanel title="Reset password">
      <form onSubmit={submit} className="space-y-4">
        <Input label="Reset token" value={form.token} onChange={(token) => setForm({ ...form, token })} required placeholder="Enter reset token" />
        <Input label="New password" type="password" value={form.newPassword} onChange={(newPassword) => setForm({ ...form, newPassword })} required minLength={8} placeholder="At least 8 characters" />
        <StateMessage state={state} />
        <button className="btn-primary w-full" disabled={state.status === 'loading'}>
          {state.status === 'loading' ? <Loader2 className="animate-spin" size={17} /> : 'Reset password'}
        </button>
        <Link className="block text-center text-sm font-semibold text-spruce" to="/login">Back to login</Link>
      </form>
    </CenteredPanel>
  );
}

function DashboardPage() {
  const auth = useAuth();
  const [state, setState] = useAsyncState('loading');
  const [data, setData] = useState({ jobs: [], applications: [], stats: null });

  useEffect(() => {
    setState.loading();
    Promise.all([
      api.get('/jobs'),
      auth.user?.role === 'JOB_SEEKER' ? api.get('/applications/my') : Promise.resolve({ data: [] }),
      auth.user?.role === 'ADMIN' ? api.get('/admin/stats') : Promise.resolve({ data: null }),
    ])
      .then(([jobs, applications, stats]) => {
        setData({ jobs: jobs.data, applications: applications.data, stats: stats.data });
        setState.success();
      })
      .catch((error) => setState.error(apiError(error)));
  }, [auth.user?.role]);

  if (state.status === 'loading') return <Loading />;
  if (state.status === 'error') return <ErrorBlock message={state.message} />;

  const jobs = Array.isArray(data.jobs) ? data.jobs : [];
  const applications = Array.isArray(data.applications) ? data.applications : [];
  const openJobs = jobs.length;
  const featured = jobs.filter((job) => job.featured).length;
  const apps = applications.length;
  const role = auth.user?.role;
  const roleLabel = role === 'JOB_SEEKER' ? 'job seeker' : role === 'COMPANY' ? 'company' : role === 'RECRUITER' ? 'recruiter' : 'admin';

  const statsByRole = role === 'JOB_SEEKER'
    ? [
        { label: 'Open jobs', value: openJobs, icon: Briefcase },
        { label: 'Applications', value: apps, icon: FileText },
        { label: 'Featured jobs', value: featured, icon: Check },
      ]
    : role === 'ADMIN'
      ? [
          { label: 'Users', value: data.stats?.users ?? 0, icon: User },
          { label: 'Jobs', value: openJobs, icon: Briefcase },
          { label: 'Featured jobs', value: featured, icon: Check },
        ]
      : [
          { label: 'Active jobs', value: openJobs, icon: Briefcase },
          { label: 'Featured jobs', value: featured, icon: Check },
          { label: 'Applications', value: apps, icon: FileText },
        ];

  const quickActions = role === 'JOB_SEEKER'
    ? [
        { to: '/jobs', label: 'Browse jobs', description: 'Find new openings that fit your profile.' },
        { to: '/applications', label: 'Track applications', description: 'Review the status of each application.' },
        { to: '/saved-jobs', label: 'Saved jobs', description: 'Return to opportunities you bookmarked.' },
      ]
    : role === 'ADMIN'
      ? [
          { to: '/admin', label: 'Manage users', description: 'Approve accounts and review platform activity.' },
          { to: '/analytics', label: 'View analytics', description: 'Monitor hiring performance and trends.' },
          { to: '/profile', label: 'Update profile', description: 'Keep your admin profile information current.' },
        ]
      : [
          { to: '/jobs', label: 'Post or manage jobs', description: 'Create new vacancies and review live listings.' },
          { to: '/analytics', label: 'Review analytics', description: 'Measure candidate flow and hiring progress.' },
          { to: '/profile', label: 'Refresh company profile', description: 'Keep your organization details up to date.' },
        ];

  return (
    <div className="space-y-6">
      <div>
        <p className="label">Dashboard</p>
        <h2 className="text-2xl font-bold">Welcome back, {auth.user?.fullName}</h2>
        <p className="mt-2 text-sm text-slate-600">You are signed in as a {roleLabel} with quick access to the tools you need.</p>
      </div>
      <div className="grid gap-4 md:grid-cols-3">
        {statsByRole.map((card) => (
          <StatCard key={card.label} label={card.label} value={card.value} icon={card.icon} />
        ))}
      </div>
      <section className="panel p-5">
        <div className="mb-4 flex items-center justify-between">
          <h3 className="font-bold">Quick actions</h3>
        </div>
        <div className="grid gap-3 md:grid-cols-3">
          {quickActions.map((action) => (
            <Link key={action.to} to={action.to} className="rounded-lg border border-slate-200 p-4 transition hover:border-spruce hover:bg-slate-50">
              <h4 className="font-semibold text-ink">{action.label}</h4>
              <p className="mt-1 text-sm text-slate-600">{action.description}</p>
            </Link>
          ))}
        </div>
      </section>
      <section className="panel p-5">
        <div className="mb-4 flex items-center justify-between">
          <h3 className="font-bold">Latest jobs</h3>
          <Link to="/jobs" className="btn-muted">Browse</Link>
        </div>
        <JobGrid jobs={data.jobs.slice(0, 6)} />
      </section>
    </div>
  );
}

function JobsPage() {
  const auth = useAuth();
  const [jobs, setJobs] = useState([]);
  const [filters, setFilters] = useState({});
  const [form, setForm] = useState({ type: 'FULL_TIME', currency: 'ETB', location: 'Addis Ababa', status: 'OPEN' });
  const [state, setState] = useAsyncState('loading');
  const [posting, setPosting] = useAsyncState();

  const load = () => {
    setState.loading();
    api
      .get('/jobs/search', { params: clean(filters) })
      .then((res) => {
        setJobs(res.data);
        setState.success();
      })
      .catch((error) => setState.error(apiError(error)));
  };

  useEffect(load, []);

  const createJob = async (event) => {
    event.preventDefault();
    setPosting.loading();
    try {
      await api.post('/jobs', {
        ...form,
        salaryMin: form.salaryMin ? Number(form.salaryMin) : null,
        salaryMax: form.salaryMax ? Number(form.salaryMax) : null,
        featured: Boolean(form.featured),
      });
      setPosting.success('Job posted');
      setForm({ type: 'FULL_TIME', currency: 'ETB', location: 'Addis Ababa', status: 'OPEN' });
      load();
    } catch (error) {
      setPosting.error(apiError(error));
    }
  };

  return (
    <div className="space-y-6">
      <PageTitle label="Jobs" title="Search and manage vacancies" />
      <form
        className="panel grid gap-3 p-4 md:grid-cols-[1fr_160px_150px_150px_auto]"
        onSubmit={(event) => {
          event.preventDefault();
          load();
        }}
      >
        <input className="field" placeholder="Search title, description, requirements" value={filters.q || ''} onChange={(e) => setFilters({ ...filters, q: e.target.value })} />
        <select className="field" value={filters.location || ''} onChange={(e) => setFilters({ ...filters, location: e.target.value })}>
          <option value="">All cities</option>
          {LOCATIONS.map((city) => <option key={city}>{city}</option>)}
        </select>
        <select className="field" value={filters.type || ''} onChange={(e) => setFilters({ ...filters, type: e.target.value })}>
          <option value="">All types</option>
          {JOB_TYPES.map((type) => <option key={type}>{type}</option>)}
        </select>
        <input className="field" placeholder="Category" value={filters.category || ''} onChange={(e) => setFilters({ ...filters, category: e.target.value })} />
        <button className="btn-primary"><Search size={17} /> Search</button>
      </form>

      {auth.user?.role === 'COMPANY' && (
        <form onSubmit={createJob} className="panel grid gap-3 p-5 md:grid-cols-2">
          <h3 className="md:col-span-2 font-bold">Post a job</h3>
          <Input label="Title" value={form.title} onChange={(title) => setForm({ ...form, title })} required />
          <Input label="Category" value={form.category} onChange={(category) => setForm({ ...form, category })} required />
          <Select label="Type" value={form.type} onChange={(type) => setForm({ ...form, type })} options={JOB_TYPES} />
          <Select label="Location" value={form.location} onChange={(location) => setForm({ ...form, location })} options={LOCATIONS} />
          <Input label="Salary min" type="number" value={form.salaryMin} onChange={(salaryMin) => setForm({ ...form, salaryMin })} />
          <Input label="Salary max" type="number" value={form.salaryMax} onChange={(salaryMax) => setForm({ ...form, salaryMax })} />
          <Select label="Currency" value={form.currency} onChange={(currency) => setForm({ ...form, currency })} options={['ETB', 'USD']} />
          <Input label="Deadline" type="date" value={form.deadline} onChange={(deadline) => setForm({ ...form, deadline })} required />
          <Textarea label="Description" value={form.description} onChange={(description) => setForm({ ...form, description })} required />
          <Textarea label="Requirements" value={form.requirements} onChange={(requirements) => setForm({ ...form, requirements })} required />
          <label className="flex items-center gap-2 text-sm font-semibold">
            <input type="checkbox" checked={Boolean(form.featured)} onChange={(e) => setForm({ ...form, featured: e.target.checked })} />
            Featured
          </label>
          <div className="md:col-span-2">
            <StateMessage state={posting} />
            <button className="btn-primary mt-2" disabled={posting.status === 'loading'}><Plus size={17} /> Post job</button>
          </div>
        </form>
      )}

      {state.status === 'loading' ? <Loading /> : state.status === 'error' ? <ErrorBlock message={state.message} /> : <JobGrid jobs={jobs} />}
    </div>
  );
}

function JobDetailPage() {
  const { id } = useParams();
  const auth = useAuth();
  const [job, setJob] = useState(null);
  const [applications, setApplications] = useState([]);
  const [coverLetter, setCoverLetter] = useState('');
  const [state, setState] = useAsyncState('loading');
  const [action, setAction] = useAsyncState();

  const load = () => {
    setState.loading();
    Promise.all([
      api.get(`/jobs/${id}`),
      auth.user?.role === 'COMPANY' ? api.get(`/jobs/${id}/applications`) : Promise.resolve({ data: [] }),
    ])
      .then(([jobRes, appRes]) => {
        setJob(jobRes.data);
        setApplications(appRes.data);
        setState.success();
      })
      .catch((error) => setState.error(apiError(error)));
  };

  useEffect(load, [id, auth.user?.role]);

  const apply = async () => {
    setAction.loading();
    try {
      await api.post('/applications', { jobId: Number(id), coverLetter });
      setAction.success('Application submitted');
    } catch (error) {
      setAction.error(apiError(error));
    }
  };

  const saveJob = async () => {
    setAction.loading();
    try {
      await api.post(`/saved-jobs/${id}`);
      setAction.success('Job saved');
    } catch (error) {
      setAction.error(apiError(error));
    }
  };

  if (state.status === 'loading') return <Loading />;
  if (state.status === 'error') return <ErrorBlock message={state.message} />;

  return (
    <div className="space-y-6">
      <section className="panel p-5">
        <p className="label">{job.companyName}</p>
        <h2 className="text-3xl font-bold">{job.title}</h2>
        <div className="mt-3 flex flex-wrap gap-2 text-sm">
          <Badge>{job.location}</Badge>
          <Badge>{job.type}</Badge>
          <Badge>{job.category}</Badge>
          <Badge>{job.salaryMin || 0} - {job.salaryMax || 'Open'} {job.currency}</Badge>
        </div>
        <div className="mt-5 grid gap-5 lg:grid-cols-2">
          <TextBlock title="Description" text={job.description} />
          <TextBlock title="Requirements" text={job.requirements} />
        </div>
      </section>

      {auth.user?.role === 'JOB_SEEKER' && (
        <section className="panel space-y-3 p-5">
          <h3 className="font-bold">Apply or save</h3>
          <Textarea label="Cover letter" value={coverLetter} onChange={setCoverLetter} />
          <StateMessage state={action} />
          <div className="flex flex-wrap gap-2">
            <button className="btn-primary" onClick={apply}>Apply</button>
            <button className="btn-muted" onClick={saveJob}><Save size={17} /> Save</button>
          </div>
        </section>
      )}

      {auth.user?.role === 'COMPANY' && (
        <ApplicationsTable applications={applications} onUpdated={load} />
      )}
    </div>
  );
}

function ApplicationsPage() {
  const [applications, setApplications] = useState([]);
  const [state, setState] = useAsyncState('loading');
  useEffect(() => {
    api.get('/applications/my').then((res) => {
      setApplications(res.data);
      setState.success();
    }).catch((error) => setState.error(apiError(error)));
  }, []);
  if (state.status === 'loading') return <Loading />;
  if (state.status === 'error') return <ErrorBlock message={state.message} />;
  return <ApplicationsTable applications={applications} />;
}

function SavedJobsPage() {
  const [items, setItems] = useState([]);
  const [state, setState] = useAsyncState('loading');
  useEffect(() => {
    api.get('/saved-jobs').then((res) => {
      setItems(res.data);
      setState.success();
    }).catch((error) => setState.error(apiError(error)));
  }, []);
  if (state.status === 'loading') return <Loading />;
  if (state.status === 'error') return <ErrorBlock message={state.message} />;
  return (
    <div className="space-y-5">
      <PageTitle label="Saved jobs" title="Bookmarked opportunities" />
      <JobGrid jobs={items.map((item) => item.job)} />
    </div>
  );
}

function ProfilePage() {
  const auth = useAuth();
  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState({});
  const [state, setState] = useAsyncState('loading');
  const [action, setAction] = useAsyncState();
  const [reloadKey, setReloadKey] = useState(0);

  const load = () => {
    setState.loading();
    api.get('/profiles/me').then((res) => {
      setProfile(res.data);
      const current = res.data.companyProfile || res.data.jobSeekerProfile || {};
      setForm(current);
      setState.success();
    }).catch((error) => setState.error(apiError(error)));
  };

  useEffect(load, [reloadKey]);

  const save = async (event) => {
    event.preventDefault();
    setAction.loading();
    try {
      await api.put('/profiles/me', form);
      setAction.success('Profile saved');
      setReloadKey((key) => key + 1);
    } catch (error) {
      setAction.error(apiError(error));
    }
  };

  const upload = async (event, type) => {
    const file = event.target.files?.[0];
    if (!file) return;
    const data = new FormData();
    data.append('file', file);
    setAction.loading();
    try {
      await api.post(type === 'logo' ? '/profiles/upload-logo' : '/profiles/upload-cv', data);
      setAction.success('File uploaded');
      setReloadKey((key) => key + 1);
    } catch (error) {
      setAction.error(apiError(error));
    }
  };

  if (state.status === 'loading') return <Loading />;

  const isCompany = auth.user?.role === 'COMPANY';
  return (
    <form onSubmit={save} className="panel grid gap-4 p-5 md:grid-cols-2">
      <div className="md:col-span-2">
        <PageTitle label="Profile" title={isCompany ? 'Company profile' : 'Candidate profile'} />
      </div>
      {isCompany ? (
        <>
          <Input label="Company name" value={form.companyName} onChange={(companyName) => setForm({ ...form, companyName })} />
          <Input label="Industry" value={form.industry} onChange={(industry) => setForm({ ...form, industry })} />
          <Input label="Website" value={form.website} onChange={(website) => setForm({ ...form, website })} />
          <Input label="Size" value={form.size} onChange={(size) => setForm({ ...form, size })} />
          <Select label="Location" value={form.location || 'Addis Ababa'} onChange={(location) => setForm({ ...form, location })} options={LOCATIONS} />
          <FileInput label="Logo" accept="image/png,image/jpeg,image/webp" onChange={(e) => upload(e, 'logo')} />
          <Textarea label="Description" value={form.description} onChange={(description) => setForm({ ...form, description })} />
        </>
      ) : (
        <>
          <Input label="Headline" value={form.headline} onChange={(headline) => setForm({ ...form, headline })} />
          <Input label="Portfolio URL" value={form.portfolioUrl} onChange={(portfolioUrl) => setForm({ ...form, portfolioUrl })} />
          <Select label="Location" value={form.location || 'Addis Ababa'} onChange={(location) => setForm({ ...form, location })} options={LOCATIONS} />
          <FileInput label="CV PDF" accept="application/pdf" onChange={(e) => upload(e, 'cv')} />
          <Textarea label="Bio" value={form.bio} onChange={(bio) => setForm({ ...form, bio })} />
          <Textarea label="Skills" value={form.skills} onChange={(skills) => setForm({ ...form, skills })} />
          <Textarea label="Experience" value={form.experience} onChange={(experience) => setForm({ ...form, experience })} />
          <Textarea label="Education" value={form.education} onChange={(education) => setForm({ ...form, education })} />
        </>
      )}
      <div className="md:col-span-2">
        <StateMessage state={action} />
        <button className="btn-primary mt-2">Save profile</button>
      </div>
    </form>
  );
}

function NotificationsPage() {
  const [items, setItems] = useState([]);
  const [state, setState] = useAsyncState('loading');
  const [reloadKey, setReloadKey] = useState(0);
  const load = () => api.get('/notifications').then((res) => {
    setItems(res.data);
    setState.success();
  }).catch((error) => setState.error(apiError(error)));
  useEffect(() => { load(); }, [reloadKey]);
  const readAll = async () => {
    await api.put('/notifications/read-all');
    load();
  };
  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <PageTitle label="Notifications" title="Latest activity" />
        <button className="btn-muted" onClick={readAll}>Mark all read</button>
      </div>
      {state.status === 'loading' && <Loading />}
      {state.status === 'error' && (
        <div className="space-y-4">
          <ErrorBlock message={state.message || 'Unable to load notifications. Please retry.'} />
          <button className="btn-primary" type="button" onClick={() => setReloadKey((key) => key + 1)}>
            Retry
          </button>
        </div>
      )}
      {state.status !== 'loading' && (
        <div className="space-y-3">
          {items.map((item) => (
            <div key={item.id} className={`panel p-4 ${item.read ? 'opacity-70' : ''}`}>
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h3 className="font-bold">{item.title}</h3>
                  <p className="text-sm text-slate-600">{item.message}</p>
                </div>
                {!item.read && <Badge>New</Badge>}
              </div>
            </div>
          ))}
          {items.length === 0 && <Empty message="No notifications yet" />}
        </div>
      )}
    </div>
  );
}

function AdminPage() {
  const [users, setUsers] = useState([]);
  const [stats, setStats] = useState(null);
  const [state, setState] = useAsyncState('loading');
  const load = () => {
    setState.loading();
    Promise.all([api.get('/admin/users'), api.get('/admin/stats')]).then(([usersRes, statsRes]) => {
      setUsers(usersRes.data);
      setStats(statsRes.data);
      setState.success();
    }).catch((error) => setState.error(apiError(error)));
  };
  useEffect(load, []);
  const approve = async (id) => {
    await api.put(`/admin/users/${id}/approve`);
    load();
  };
  const remove = async (id) => {
    await api.delete(`/admin/users/${id}`);
    load();
  };
  if (state.status === 'loading') return <Loading />;
  if (state.status === 'error') return <ErrorBlock message={state.message} />;
  return (
    <div className="space-y-6">
      <PageTitle label="Admin" title="Platform management" />
      <div className="grid gap-4 md:grid-cols-3">
        <StatCard label="Users" value={stats.users} icon={User} />
        <StatCard label="Jobs" value={stats.jobs} icon={Briefcase} />
        <StatCard label="Applications" value={stats.applications} icon={FileText} />
      </div>
      <div className="panel overflow-hidden">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr><th className="p-3">User</th><th className="p-3">Role</th><th className="p-3">Status</th><th className="p-3">Actions</th></tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id} className="border-t border-slate-100">
                <td className="p-3"><strong>{user.fullName}</strong><br /><span className="text-slate-500">{user.email}</span></td>
                <td className="p-3">{user.role}</td>
                <td className="p-3">{user.verified ? 'Verified' : 'Unverified'} · {user.approved ? 'Approved' : 'Pending'}</td>
                <td className="p-3">
                  <div className="flex gap-2">
                    {!user.approved && <button className="btn-primary" onClick={() => approve(user.id)}>Approve</button>}
                    <button className="btn-danger" onClick={() => remove(user.id)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function AnalyticsPage() {
  const [data, setData] = useState({});
  const [state, setState] = useAsyncState('loading');
  const [reloadKey, setReloadKey] = useState(0);
  useEffect(() => {
    Promise.all([
      api.get('/analytics/applications-per-job'),
      api.get('/analytics/hiring-funnel'),
      api.get('/analytics/top-categories'),
      api.get('/analytics/monthly-trend'),
    ]).then(([apps, funnel, categories, trend]) => {
      setData({ apps: apps.data, funnel: funnel.data, categories: categories.data, trend: trend.data });
      setState.success();
    }).catch((error) => setState.error(apiError(error)));
  }, [reloadKey]);
  if (state.status === 'loading') return <Loading />;
  return (
    <div className="space-y-6">
      <PageTitle label="Analytics" title="Hiring performance" />
      {state.status === 'error' && (
        <div className="space-y-4">
          <ErrorBlock message={state.message || 'Unable to load analytics. Please retry.'} />
          <button className="btn-primary" type="button" onClick={() => setReloadKey((key) => key + 1)}>
            Retry
          </button>
        </div>
      )}
      <div className="grid gap-5 lg:grid-cols-2">
        <ChartPanel title="Applications per job">
          {state.status === 'error' ? <Empty message="Analytics unavailable" /> : (Array.isArray(data.apps) && data.apps.length ? <Bars data={data.apps} /> : <Empty message="No analytics data" />)}
        </ChartPanel>
        <ChartPanel title="Hiring funnel">
          {state.status === 'error' ? <Empty message="Analytics unavailable" /> : (Array.isArray(data.funnel) && data.funnel.length ? <Donut data={data.funnel} /> : <Empty message="No analytics data" />)}
        </ChartPanel>
        <ChartPanel title="Top categories">
          {state.status === 'error' ? <Empty message="Analytics unavailable" /> : (Array.isArray(data.categories) && data.categories.length ? <Bars data={data.categories} /> : <Empty message="No analytics data" />)}
        </ChartPanel>
        <ChartPanel title="Monthly trend">
          {state.status === 'error' ? <Empty message="Analytics unavailable" /> : (Array.isArray(data.trend) && data.trend.length ? <Trend data={data.trend} /> : <Empty message="No analytics data" />)}
        </ChartPanel>
      </div>
    </div>
  );
}

function ApplicationsTable({ applications, onUpdated }) {
  const auth = useAuth();
  const [message, setMessage] = useState('');
  const updateStatus = async (id, status) => {
    try {
      await api.put(`/applications/${id}/status`, { status });
      setMessage('Status updated');
      onUpdated?.();
    } catch (error) {
      setMessage(apiError(error));
    }
  };
  return (
    <section className="panel overflow-hidden">
      <div className="flex items-center justify-between p-4">
        <h3 className="font-bold">Applications</h3>
        {message && <span className="text-sm text-spruce">{message}</span>}
      </div>
      <table className="w-full text-left text-sm">
        <thead className="bg-slate-50 text-xs uppercase text-slate-500">
          <tr><th className="p-3">Job</th><th className="p-3">Applicant</th><th className="p-3">Status</th><th className="p-3">CV</th></tr>
        </thead>
        <tbody>
          {applications.map((app) => (
            <tr key={app.id} className="border-t border-slate-100">
              <td className="p-3">{app.jobTitle}</td>
              <td className="p-3">{app.applicantName}<br /><span className="text-slate-500">{app.applicantEmail}</span></td>
              <td className="p-3">
                {auth.user?.role === 'COMPANY' ? (
                  <select className="field max-w-44" value={app.status} onChange={(e) => updateStatus(app.id, e.target.value)}>
                    <option>{app.status}</option>
                    {STATUS_OPTIONS.map((status) => <option key={status}>{status}</option>)}
                  </select>
                ) : <Badge>{app.status}</Badge>}
              </td>
              <td className="p-3">{app.cvUrl ? <a className="text-spruce font-semibold" href={app.cvUrl} target="_blank">Open</a> : 'None'}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {applications.length === 0 && <Empty message="No applications found" />}
    </section>
  );
}

function JobGrid({ jobs }) {
  if (!jobs.length) return <Empty message="No jobs found" />;
  return (
    <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
      {jobs.map((job) => (
        <Link key={job.id} to={`/jobs/${job.id}`} className="panel block p-4 transition hover:-translate-y-0.5 hover:border-spruce">
          <div className="mb-3 flex items-start justify-between gap-3">
            <div>
              <p className="label">{job.companyName}</p>
              <h3 className="text-lg font-bold text-ink">{job.title}</h3>
            </div>
            {job.featured && <Badge>Featured</Badge>}
          </div>
          <p className="line-clamp-3 text-sm text-slate-600">{job.description}</p>
          <div className="mt-4 flex flex-wrap gap-2">
            <Badge>{job.location}</Badge>
            <Badge>{job.type}</Badge>
            <Badge>{job.currency}</Badge>
          </div>
        </Link>
      ))}
    </div>
  );
}

function Input({ label, value = '', onChange, ...props }) {
  return (
    <label className="block">
      <span className="label mb-1 block">{label}</span>
      <input className="field" value={value || ''} onChange={(e) => onChange(e.target.value)} {...props} />
    </label>
  );
}

function Select({ label, value = '', onChange, options }) {
  return (
    <label className="block">
      <span className="label mb-1 block">{label}</span>
      <select className="field" value={value || ''} onChange={(e) => onChange(e.target.value)}>
        {options.map((option) => <option key={option}>{option}</option>)}
      </select>
    </label>
  );
}

function Textarea({ label, value = '', onChange, ...props }) {
  return (
    <label className="block md:col-span-2">
      <span className="label mb-1 block">{label}</span>
      <textarea className="field min-h-28" value={value || ''} onChange={(e) => onChange(e.target.value)} {...props} />
    </label>
  );
}

function FileInput({ label, ...props }) {
  return (
    <label className="block">
      <span className="label mb-1 block">{label}</span>
      <input className="field" type="file" {...props} />
    </label>
  );
}

function StateMessage({ state }) {
  if (!state.message) return null;
  return <p className={`rounded-md px-3 py-2 text-sm ${state.status === 'error' ? 'bg-red-50 text-red-700' : 'bg-emerald-50 text-emerald-700'}`}>{state.message}</p>;
}

function useAsyncState(initial = 'idle') {
  const [state, setState] = useState({ status: initial, message: '' });
  const controls = useMemo(() => ({
    loading: () => setState({ status: 'loading', message: '' }),
    success: (message = '') => setState({ status: 'success', message }),
    error: (message) => setState({ status: 'error', message }),
  }), []);
  return [state, controls];
}

function PageTitle({ label, title }) {
  return (
    <div>
      <p className="label">{label}</p>
      <h2 className="text-2xl font-bold text-ink">{title}</h2>
    </div>
  );
}

function StatCard({ label, value, icon: Icon }) {
  return (
    <div className="panel flex items-center gap-4 p-5">
      <span className="grid h-11 w-11 place-items-center rounded-md bg-spruce/10 text-spruce"><Icon size={21} /></span>
      <div>
        <p className="label">{label}</p>
        <strong className="text-2xl">{value}</strong>
      </div>
    </div>
  );
}

function Badge({ children }) {
  return <span className="rounded-md bg-slate-100 px-2 py-1 text-xs font-semibold text-slate-700">{children}</span>;
}

function Loading() {
  return <div className="panel flex items-center gap-3 p-5 text-sm text-slate-600"><Loader2 className="animate-spin" size={18} /> Loading</div>;
}

function ErrorBlock({ message }) {
  return <div className="panel border-red-200 bg-red-50 p-5 text-sm font-semibold text-red-700">{message}</div>;
}

function Empty({ message }) {
  return <div className="panel p-6 text-center text-sm text-slate-500">{message}</div>;
}

function CenteredPanel({ title, children }) {
  return (
    <div className="grid min-h-screen place-items-center bg-mist px-4">
      <div className="panel w-full max-w-md p-5">
        <h1 className="mb-3 text-xl font-bold">{title}</h1>
        {children}
      </div>
    </div>
  );
}

function TextBlock({ title, text }) {
  return (
    <div>
      <h3 className="mb-2 font-bold">{title}</h3>
      <p className="whitespace-pre-wrap text-sm leading-6 text-slate-600">{text}</p>
    </div>
  );
}

function ChartPanel({ title, children }) {
  return (
    <section className="panel p-5">
      <h3 className="mb-4 font-bold">{title}</h3>
      <div className="h-72">{children}</div>
    </section>
  );
}

function Bars({ data }) {
  return (
    <ResponsiveContainer width="100%" height="100%">
      <BarChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="label" />
        <YAxis allowDecimals={false} />
        <Tooltip />
        <Bar dataKey="value" fill="#146356" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
}

function Donut({ data }) {
  return (
    <ResponsiveContainer width="100%" height="100%">
      <PieChart>
        <Pie data={data} dataKey="value" nameKey="label" innerRadius={60} outerRadius={95} paddingAngle={2}>
          {data.map((entry, index) => <Cell key={entry.label} fill={COLORS[index % COLORS.length]} />)}
        </Pie>
        <Tooltip />
      </PieChart>
    </ResponsiveContainer>
  );
}

function Trend({ data }) {
  return (
    <ResponsiveContainer width="100%" height="100%">
      <LineChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="label" />
        <YAxis allowDecimals={false} />
        <Tooltip />
        <Line type="monotone" dataKey="value" stroke="#c2410c" strokeWidth={3} dot />
      </LineChart>
    </ResponsiveContainer>
  );
}

function clean(value) {
  return Object.fromEntries(Object.entries(value).filter(([, item]) => item !== undefined && item !== null && item !== ''));
}
