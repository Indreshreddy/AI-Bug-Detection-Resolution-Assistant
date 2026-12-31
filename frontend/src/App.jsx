
import React, { useEffect, useState } from 'react';

const API = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');

const languages = [
  'Java', 'Python', 'C', 'C++', 'C#',
  'JavaScript', 'TypeScript', 'PHP',
  'HTML', 'CSS', 'Go', 'Ruby',
  'Kotlin', 'Swift', 'SQL'
];

async function readResponse(response) {
  const text = await response.text();
  if (!text) return {};

  try {
    return JSON.parse(text);
  } catch {
    return { message: text };
  }
}

function getNoticeType(message) {
  const value = String(message || '').toLowerCase();

  if (
    value.includes('successfully') ||
    value.includes('welcome') ||
    value.includes('copied')
  ) return 'success';

  if (
    value.includes('error') ||
    value.includes('failed') ||
    value.includes('cannot connect') ||
    value.includes('unable') ||
    value.includes('invalid') ||
    value.includes('expired') ||
    value.includes('please enter') ||
    value.includes('please select') ||
    value.includes('must contain') ||
    value.includes('cannot exceed') ||
    value.includes('do not have permission') ||
    value.includes('not have permission')
  ) return 'error';

  return 'info';
}

function Notice({ message }) {
  if (!message) return null;

  const type = getNoticeType(message);

  return (
    <div
      className={`notice ${type}`}
      role={type === 'error' ? 'alert' : 'status'}
    >
      {message}
    </div>
  );
}


// AI Code Checker
function CodeChecker({ token }) {
  const [language, setLanguage] = useState('Java');
  const [code, setCode] = useState('');
  const [analysis, setAnalysis] = useState('');
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');

  const MAX_CODE_LENGTH = 60000;

  async function analyzeCode(e) {
    e.preventDefault();

    if (busy) return;

    if (!code.trim()) {
      setMessage('Please paste your code first.');
      return;
    }

    if (code.length > MAX_CODE_LENGTH) {
      setMessage('Code cannot exceed 60,000 characters.');
      return;
    }

    setBusy(true);
    setAnalysis('');
    setMessage('Analyzing your submitted code with AI...');

    try {
      const response = await fetch(API + '/api/ai/code-review', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: 'Bearer ' + token
        },
        body: JSON.stringify({
          language,
          code
        })
      });

      const data = await readResponse(response);

      if (!response.ok) {
        throw new Error(
          data.error || data.message || 'Code analysis failed.'
        );
      }

      setAnalysis(data.analysis || 'AI returned no analysis.');
      setMessage('Code analysis completed. Review the findings below.');

    } catch (error) {
      setMessage(error.message || 'Unable to analyze code.');

    } finally {
      setBusy(false);
    }
  }

  async function copyText(value, successMessage) {
    try {
      await navigator.clipboard.writeText(value);
      setMessage(successMessage);
    } catch {
      setMessage('Unable to copy. Please select and copy manually.');
    }
  }

  function getCorrectedCode() {
    const section = analysis.split(/CORRECTED CODE:/i)[1];

    if (!section) return '';

    const match = section.match(/```[^\n]*\n([\s\S]*?)```/);

    return match ? match[1].trim() : '';
  }

  return (
    <section className="panel code-checker">

      <h2>AI Code Checker</h2>

      <p>
        Paste source code to identify possible syntax errors,
        runtime problems, logical bugs, security issues and edge cases.
      </p>

      <form onSubmit={analyzeCode}>

        <label>
          <strong>Programming Language</strong>
        </label>

        <select
          value={language}
          onChange={e => setLanguage(e.target.value)}
          disabled={busy}
        >
          {languages.map(item => (
            <option key={item} value={item}>
              {item}
            </option>
          ))}
        </select>

        <label>
          <strong>Paste Your Code</strong>
        </label>

        <textarea
          className="code-input"
          placeholder="Paste your complete source code here..."
          value={code}
          onChange={e => setCode(e.target.value)}
          rows={20}
          maxLength={MAX_CODE_LENGTH}
          spellCheck="false"
          required
          disabled={busy}
        />

        <small>
          {code.length.toLocaleString()} / 60,000 characters
        </small>

        <div className="actions">

          <button
            type="submit"
            disabled={busy || !code.trim()}
          >
            {busy ? 'Analyzing...' : 'Analyze Code'}
          </button>

          <button
            type="button"
            className="secondary"
            disabled={!code || busy}
            onClick={() =>
              copyText(code, 'Original code copied.')
            }
          >
            Copy Original Code
          </button>

          <button
            type="button"
            className="secondary"
            disabled={busy}
            onClick={() => {
              setCode('');
              setAnalysis('');
              setMessage('');
            }}
          >
            Clear
          </button>

        </div>
      </form>

      <Notice message={message} />

      {busy && (
        <p className="loading-text">
          AI is reviewing your submitted source code.
          Large files may take longer. Please wait...
        </p>
      )}

      {analysis && (
        <section className="code-result">

          <h2>AI Analysis Results</h2>

          {getCorrectedCode() && (
            <button
              type="button"
              onClick={() =>
                copyText(
                  getCorrectedCode(),
                  'Corrected code copied.'
                )
              }
            >
              Copy Corrected Code
            </button>
          )}

          <pre className="analysis-output">
            {analysis}
          </pre>

          <p>
            AI suggestions are advisory. Review and test corrected
            code before applying it. Keep a backup of your original
            source code.
          </p>

        </section>
      )}

    </section>
  );
}


export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token') || '');
  const [role, setRole] = useState(localStorage.getItem('role') || '');

  const [mode, setMode] = useState('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [selectedRole, setSelectedRole] = useState('DEVELOPER');

  const [projects, setProjects] = useState([]);
  const [projectId, setProjectId] = useState('');
  const [projectName, setProjectName] = useState('');
  const [archivedProjects, setArchivedProjects] = useState([]);

  const [bugs, setBugs] = useState([]);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [log, setLog] = useState('');
  const [severity, setSeverity] = useState('MEDIUM');

  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const [analysis, setAnalysis] = useState('');

  const [report, setReport] = useState(null);
  const [adminOverview, setAdminOverview] = useState(null);
  const [projectDetails, setProjectDetails] = useState(null);

  const [loadingProjects, setLoadingProjects] = useState(false);
  const [loadingBugs, setLoadingBugs] = useState(false);
  const [loadingAdmin, setLoadingAdmin] = useState(false);
  const [loadingArchived, setLoadingArchived] = useState(false);
  const [actionBusy, setActionBusy] = useState(false);

  const [assigneeEmails, setAssigneeEmails] = useState({});
  const [memberEmail, setMemberEmail] = useState('');

  const [selectedBug, setSelectedBug] = useState(null);
  const [comments, setComments] = useState([]);
  const [commentBody, setCommentBody] = useState('');
  const [loadingComments, setLoadingComments] = useState(false);
  const [commentBusy, setCommentBusy] = useState(false);

  const [analysisBusyId, setAnalysisBusyId] = useState(null);
  const [statusBusyId, setStatusBusyId] = useState(null);
  const [assignmentBusyId, setAssignmentBusyId] = useState(null);

  const [verificationComments, setVerificationComments] = useState({});
  const [verificationEvidence, setVerificationEvidence] = useState({});
  const [verificationBusy, setVerificationBusy] = useState(false);

  const [activeTab, setActiveTab] = useState('bugs');

  async function request(path, opts = {}) {
    const headers = {
      ...(opts.body !== undefined
        ? { 'Content-Type': 'application/json' }
        : {}),
      ...(token ? { Authorization: 'Bearer ' + token } : {}),
      ...(opts.headers || {})
    };

    let response;

    try {
      response = await fetch(API + path, {
        ...opts,
        headers
      });
    } catch {
      throw new Error(
        'Cannot connect to the backend. Please check whether Spring Boot is running.'
      );
    }

    const data = await readResponse(response);

    if (!response.ok) {
      if (response.status === 401) {
  if (response.url.includes('/api/auth/login')) {
    throw new Error(
      data.error || data.message || 'Invalid email or password.'
    );
  }

  throw new Error(
    'Session expired. Please log in again.'
  );
}

      if (response.status === 403) {
        throw new Error(
          data.error || data.message ||
          'You do not have permission to perform this action.'
        );
      }

      throw new Error(
        data.error || data.message ||
        'Request failed with status ' + response.status
      );
    }

    return data;
  }

  // Authentication
  async function auth(e) {
    e.preventDefault();
    if (busy) return;

    if (!email.trim() || !password) {
      setMessage('Please enter your email and password.');
      return;
    }

    if (password.length < 8 || password.length > 72) {
      setMessage('Password must contain between 8 and 72 characters.');
      return;
    }

    if (mode === 'register' && !name.trim()) {
      setMessage('Please enter your full name.');
      return;
    }

    setBusy(true);
    setMessage('');

    try {
      const data = await request('/api/auth/' + mode, {
        method: 'POST',
        body: JSON.stringify(
          mode === 'login'
            ? { email: email.trim(), password }
            : {
                fullName: name.trim(),
                email: email.trim(),
                password,
                role: selectedRole
              }
        )
      });

      if (!data.token) {
        throw new Error('Authentication response did not contain a token.');
      }

      localStorage.setItem('token', data.token);
      localStorage.setItem('role', data.role || '');

      setRole(data.role || '');
      setToken(data.token);
      setPassword('');
      setMessage('Welcome, ' + (data.name || 'User') + '!');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy(false);
    }
  }

  // Load project data
  async function loadProjectData(id) {
    if (!id) {
      setBugs([]);
      setReport(null);
      return;
    }

    setLoadingBugs(true);

    try {
      const bugData = await request('/api/bugs?projectId=' + id);
      setBugs(Array.isArray(bugData) ? bugData : []);

      if (role === 'ADMIN') {
        try {
          const reportData = await request(
            '/api/reports/dashboard?projectId=' + id
          );
          setReport(reportData);
        } catch (error) {
          setReport(null);
          setMessage(error.message);
        }
      } else {
        setReport(null);
      }
    } catch (error) {
      setBugs([]);
      setMessage(error.message);
    } finally {
      setLoadingBugs(false);
    }
  }

  async function load() {
    setLoadingProjects(true);

    try {
      const data = await request('/api/projects');
      const projectList = Array.isArray(data) ? data : [];

      setProjects(projectList);

      if (projectList.length > 0) {
        setProjectId(currentId => {
          const stillAvailable = projectList.some(
            project => String(project.id) === String(currentId)
          );

          return stillAvailable ? currentId : String(projectList[0].id);
        });
      } else {
        setProjectId('');
        setBugs([]);
        setReport(null);
      }
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingProjects(false);
    }
  }

  async function loadBugs(id = projectId) {
    if (!id) {
      setBugs([]);
      return;
    }

    try {
      const data = await request('/api/bugs?projectId=' + id);
      setBugs(Array.isArray(data) ? data : []);
    } catch (error) {
      setMessage(error.message);
    }
  }

  useEffect(() => {
    if (token) load();
  }, [token]);

  useEffect(() => {
    if (token && projectId) {
      loadProjectData(projectId);
    } else {
      setBugs([]);
      setReport(null);
    }
  }, [projectId, token, role]);

  // Create project
  async function createProject(e) {
    e.preventDefault();
    if (actionBusy) return;

    if (!projectName.trim()) {
      setMessage('Please enter a project name.');
      return;
    }

    if (projectName.trim().length > 150) {
      setMessage('Project name cannot exceed 150 characters.');
      return;
    }

    setActionBusy(true);

    try {
      const project = await request('/api/projects', {
        method: 'POST',
        body: JSON.stringify({
          name: projectName.trim(),
          description: ''
        })
      });

      setProjectName('');
      setMessage('Project created successfully!');

      const updatedProjects = await request('/api/projects');
      setProjects(Array.isArray(updatedProjects) ? updatedProjects : []);

      if (project.id) setProjectId(String(project.id));
    } catch (error) {
      setMessage(error.message);
    } finally {
      setActionBusy(false);
    }
  }

  // Archived projects
  async function loadArchivedProjects() {
    setLoadingArchived(true);

    try {
      const data = await request('/api/projects/archived');
      setArchivedProjects(Array.isArray(data) ? data : []);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingArchived(false);
    }
  }

  async function archiveProject(id) {
    if (actionBusy) return;

    if (!window.confirm('Are you sure you want to archive this project?')) {
      return;
    }

    setActionBusy(true);

    try {
      await request('/api/projects/' + id + '/archive', {
        method: 'PATCH'
      });

      setMessage('Project archived successfully!');
      await load();
      await loadArchivedProjects();
      setActiveTab('bugs');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setActionBusy(false);
    }
  }

  async function restoreProject(id) {
    if (actionBusy) return;

    if (!window.confirm('Are you sure you want to restore this project?')) {
      return;
    }

    setActionBusy(true);

    try {
      await request('/api/projects/' + id + '/restore', {
        method: 'PATCH'
      });

      setMessage('Project restored successfully!');
      await load();
      await loadArchivedProjects();
    } catch (error) {
      setMessage(error.message);
    } finally {
      setActionBusy(false);
    }
  }

  // Admin overview
  async function loadAdminOverview() {
    if (loadingAdmin) return;
    setLoadingAdmin(true);

    try {
      const data = await request('/api/reports/admin/overview');
      setAdminOverview(data);
      setActiveTab('overview');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingAdmin(false);
    }
  }

  async function loadProjectDetails() {
    if (!projectId) {
      setMessage('Please select a project first.');
      return;
    }

    if (loadingAdmin) return;
    setLoadingAdmin(true);

    try {
      const data = await request(
        '/api/projects/' + projectId + '/details'
      );

      setProjectDetails(data);
      setActiveTab('projectDetails');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingAdmin(false);
    }
  }

  async function removeDeveloper(userId) {
    if (actionBusy) return;

    if (!window.confirm(
      'Are you sure you want to remove this developer from the project?'
    )) return;

    setActionBusy(true);

    try {
      const result = await request(
        '/api/projects/' + projectId + '/members/' + userId,
        { method: 'DELETE' }
      );

      setMessage(result.message || 'Developer removed successfully.');

      const data = await request(
        '/api/projects/' + projectId + '/details'
      );

      setProjectDetails(data);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setActionBusy(false);
    }
  }

  // Report a bug
  async function createBug(e) {
    e.preventDefault();
    if (busy) return;

    if (!projectId) {
      setMessage('Please select a project first.');
      return;
    }

    if (!title.trim() || !description.trim()) {
      setMessage('Please enter bug title and description.');
      return;
    }

    if (title.trim().length > 200) {
      setMessage('Bug title cannot exceed 200 characters.');
      return;
    }

    if (description.trim().length > 5000 || log.trim().length > 10000) {
      setMessage('Please check the description or error log character limit.');
      return;
    }

    setBusy(true);
    setMessage('');

    try {
      await request('/api/bugs', {
        method: 'POST',
        body: JSON.stringify({
          projectId: Number(projectId),
          title: title.trim(),
          description: description.trim(),
          errorLog: log.trim(),
          severity
        })
      });

      setTitle('');
      setDescription('');
      setLog('');
      setSeverity('MEDIUM');

      await loadProjectData(projectId);
      setMessage('Bug reported successfully!');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy(false);
    }
  }

  // AI bug analysis
  async function analyze(id) {
    if (analysisBusyId !== null) return;

    setAnalysisBusyId(id);
    setAnalysis('Analyzing...');

    try {
      const data = await request('/api/bugs/' + id + '/analyze', {
        method: 'POST',
        body: JSON.stringify({})
      });

      setAnalysis(data.analysis || 'AI returned no analysis.');
    } catch (error) {
      setAnalysis(error.message);
    } finally {
      setAnalysisBusyId(null);
    }
  }

  // Update bug status
  async function status(id, value) {
    if (statusBusyId !== null) return;

    setStatusBusyId(id);

    try {
      await request('/api/bugs/' + id + '/status', {
        method: 'PATCH',
        body: JSON.stringify({ status: value })
      });

      await loadProjectData(projectId);
      setMessage('Bug status updated successfully.');
    } catch (error) {
      setMessage(error.message);
      await loadBugs(projectId);
    } finally {
      setStatusBusyId(null);
    }
  }

  // Assign developer
  async function assignBug(id) {
    if (assignmentBusyId !== null) return;

    const assigneeEmail = (assigneeEmails[id] || '').trim();

    if (assigneeEmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(assigneeEmail)) {
      setMessage('Please enter a valid developer email address.');
      return;
    }

    setAssignmentBusyId(id);

    try {
      await request('/api/bugs/' + id + '/assignee', {
        method: 'PATCH',
        body: JSON.stringify({
          email: assigneeEmail || null
        })
      });

      await loadProjectData(projectId);
      setMessage('Developer assignment updated successfully.');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setAssignmentBusyId(null);
    }
  }

  // Add Developer to project
  async function addDeveloperToProject(e) {
    e.preventDefault();
    if (actionBusy) return;

    if (!projectId) {
      setMessage('Please select a project first.');
      return;
    }

    if (!memberEmail.trim()) {
      setMessage('Please enter developer email.');
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(memberEmail.trim())) {
      setMessage('Please enter a valid developer email address.');
      return;
    }

    setActionBusy(true);

    try {
      const result = await request(
        '/api/projects/' + projectId + '/members',
        {
          method: 'POST',
          body: JSON.stringify({ email: memberEmail.trim() })
        }
      );

      setMemberEmail('');
      setMessage(result.message || 'Developer added successfully!');

      if (projectDetails && activeTab === 'projectDetails') {
        const details = await request(
          '/api/projects/' + projectId + '/details'
        );
        setProjectDetails(details);
      }
    } catch (error) {
      setMessage(error.message);
    } finally {
      setActionBusy(false);
    }
  }

  // Comments
  async function loadComments(id) {
    setLoadingComments(true);

    try {
      const data = await request('/api/bugs/' + id + '/comments');

      setComments(Array.isArray(data) ? data : []);
      setSelectedBug(id);
      setCommentBody('');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingComments(false);
    }
  }

  async function addComment(e) {
    e.preventDefault();
    if (commentBusy) return;

    if (!selectedBug || !commentBody.trim()) {
      setMessage('Please enter a comment.');
      return;
    }

    if (commentBody.trim().length > 5000) {
      setMessage('Comment cannot exceed 5,000 characters.');
      return;
    }

    setCommentBusy(true);

    try {
      await request('/api/bugs/' + selectedBug + '/comments', {
        method: 'POST',
        body: JSON.stringify({ body: commentBody.trim() })
      });

      setCommentBody('');
      await loadComments(selectedBug);
      setMessage('Comment added successfully.');
    } catch (error) {
      setMessage(error.message);
    } finally {
      setCommentBusy(false);
    }
  }

  // Tester verification
  async function submitVerification(bugId, result) {
    if (verificationBusy) return;

    setVerificationBusy(true);
    setMessage('');

    try {
      await request('/api/verifications/' + bugId, {
        method: 'POST',
        body: JSON.stringify({
          result,
          comments: verificationComments[bugId] || '',
          evidence: verificationEvidence[bugId] || ''
        })
      });

      setVerificationComments(previous => ({
        ...previous,
        [bugId]: ''
      }));

      setVerificationEvidence(previous => ({
        ...previous,
        [bugId]: ''
      }));

      await loadProjectData(projectId);

      setMessage(
        result === 'RESOLVED'
          ? 'Bug verified successfully. Status: RESOLVED'
          : 'Bug reopened successfully. Status: REOPENED'
      );
    } catch (error) {
      setMessage(error.message);
    } finally {
      setVerificationBusy(false);
    }
  }

  // Logout
  function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');

    setToken('');
    setRole('');

    setProjects([]);
    setProjectId('');
    setProjectName('');
    setArchivedProjects([]);

    setBugs([]);
    setTitle('');
    setDescription('');
    setLog('');
    setSeverity('MEDIUM');

    setReport(null);
    setAdminOverview(null);
    setProjectDetails(null);

    setAnalysis('');
    setSelectedBug(null);
    setComments([]);
    setCommentBody('');

    setAssigneeEmails({});
    setMemberEmail('');

    setVerificationComments({});
    setVerificationEvidence({});

    setActiveTab('bugs');
    setMessage('');

    setEmail('');
    setPassword('');
    setName('');
  }

  // Login and registration
  if (!token) {
    return (
      <main className="auth">
        <section className="panel">
          <h1>Bug<span>Assistant</span></h1>
          <p>AI-powered software bug tracking</p>

          <form onSubmit={auth}>
            {mode === 'register' && (
              <input
                placeholder="Full name"
                value={name}
                onChange={e => setName(e.target.value)}
                maxLength={100}
                required
              />
            )}

            <input
              type="email"
              placeholder="Email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              maxLength={255}
              required
            />

            <input
              type="password"
              placeholder="Password (8–72 characters)"
              value={password}
              onChange={e => setPassword(e.target.value)}
              minLength={8}
              maxLength={72}
              required
            />

            {mode === 'register' && (
              <label style={{ display: 'block', margin: '12px 0' }}>
                <strong>Select your role</strong>
                <select
                  value={selectedRole}
                  onChange={e => setSelectedRole(e.target.value)}
                  required
                  style={{ display: 'block', width: '100%', marginTop: '6px' }}
                >
                  <option value="TESTER">Tester</option>
                  <option value="DEVELOPER">Developer</option>
                </select>
              </label>
            )}

            <button disabled={busy}>
              {busy
                ? 'Please wait...'
                : mode === 'login'
                  ? 'Login'
                  : 'Create account'}
            </button>
          </form>

          <p
            className="switch"
            role="button"
            tabIndex={0}
            onClick={() => {
              setMode(mode === 'login' ? 'register' : 'login');
              setMessage('');
            }}
            onKeyDown={e => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                setMode(mode === 'login' ? 'register' : 'login');
                setMessage('');
              }
            }}
          >
            {mode === 'login'
              ? 'Create an account'
              : 'Already registered? Login'}
          </p>

          <Notice message={message} />
        </section>
      </main>
    );
  }

  // Main dashboard
  return (
    <main className="shell">
      <header>
        <div>
          <h1>Bug<span>Assistant</span></h1>
          <p>Software issue management workspace</p>
          <small>Logged in as: {role}</small>
        </div>

        <button className="secondary" onClick={logout}>
          Logout
        </button>
      </header>

      <Notice message={message} />

      <section className="toolbar">
        <select
          value={projectId}
          onChange={e => setProjectId(e.target.value)}
          disabled={loadingProjects}
        >
          <option value="">
            {loadingProjects ? 'Loading projects...' : 'Select project'}
          </option>

          {projects.map(project => (
            <option key={project.id} value={project.id}>
              {project.name}
            </option>
          ))}
        </select>

        {role === 'ADMIN' && projectId && (
          <button
            type="button"
            className="secondary"
            disabled={actionBusy}
            onClick={() => archiveProject(projectId)}
          >
            {actionBusy ? 'Please wait...' : 'Archive Selected Project'}
          </button>
        )}

        {role === 'TESTER' && (
          <form onSubmit={createProject}>
            <input
              placeholder="New project name"
              value={projectName}
              onChange={e => setProjectName(e.target.value)}
              maxLength={150}
              required
            />
            <button type="submit" disabled={actionBusy}>
              {actionBusy ? 'Creating...' : 'Create project'}
            </button>
          </form>
        )}

        {role === 'ADMIN' && (
          <form onSubmit={addDeveloperToProject}>
            <h3>Add Developer to Project</h3>
            <input
              type="email"
              placeholder="Enter developer email"
              value={memberEmail}
              onChange={e => setMemberEmail(e.target.value)}
              maxLength={255}
              required
            />
            <button type="submit" disabled={actionBusy || !projectId}>
              {actionBusy ? 'Please wait...' : 'Add Developer'}
            </button>
          </form>
        )}
      </section>

      <section className="actions" style={{ margin: '20px 0' }}>
        <button
          type="button"
          className={activeTab === 'bugs' ? '' : 'secondary'}
          onClick={() => setActiveTab('bugs')}
        >
          Bug Management
        </button>

        {role === 'ADMIN' && (
          <button
            type="button"
            className="secondary"
            disabled={loadingArchived}
            onClick={async () => {
              await loadArchivedProjects();
              setActiveTab('archived');
            }}
          >
            {loadingArchived ? 'Loading...' : 'Archived Projects'}
          </button>
        )}

        {role === 'ADMIN' && (
          <>
            <button
              type="button"
              className="secondary"
              disabled={loadingAdmin}
              onClick={loadAdminOverview}
            >
              {loadingAdmin ? 'Loading...' : 'Admin Overview'}
            </button>

            <button
              type="button"
              className="secondary"
              disabled={loadingAdmin || !projectId}
              onClick={loadProjectDetails}
            >
              Project Details
            </button>
          </>
        )}

        {role === 'DEVELOPER' && (
          <button
            type="button"
            className={activeTab === 'code' ? '' : 'secondary'}
            onClick={() => setActiveTab('code')}
          >
            AI Code Checker
          </button>
        )}
      </section>

      {/* Admin Overview */}
      {activeTab === 'overview' && role === 'ADMIN' && adminOverview && (
        <section className="panel">
          <h2>Admin Overview Dashboard</h2>

          <section className="stats">
            <div><b>{adminOverview.totalProjects ?? 0}</b><span>Total Projects</span></div>
            <div><b>{adminOverview.activeProjects ?? 0}</b><span>Active Projects</span></div>
            <div><b>{adminOverview.archivedProjects ?? 0}</b><span>Archived Projects</span></div>
            <div><b>{adminOverview.totalBugs ?? 0}</b><span>Total Bugs</span></div>
          </section>

          <h3>User Statistics</h3>
          <section className="stats">
            <div><b>{adminOverview.totalUsers ?? 0}</b><span>Total Users</span></div>
            <div><b>{adminOverview.admins ?? 0}</b><span>Admins</span></div>
            <div><b>{adminOverview.testers ?? 0}</b><span>Testers</span></div>
            <div><b>{adminOverview.developers ?? 0}</b><span>Developers</span></div>
          </section>

          <h3>Project Statistics</h3>

          {(adminOverview.projectStatistics || []).map(project => (
            <article className="bug" key={project.projectId}>
              <div>
                <strong>#{project.projectId} · {project.projectName}</strong>
                <p>Archived: {project.archived ? 'Yes' : 'No'}</p>
                <p>Total Bugs: {project.totalBugs}</p>
                <p>Open: {project.openBugs}</p>
                <p>In Progress: {project.inProgressBugs}</p>
                <p>Completed / Ready for Testing: {project.completedBugs}</p>
                <p>Resolved: {project.resolvedBugs}</p>
              </div>
            </article>
          ))}

          {!adminOverview.projectStatistics?.length && (
            <p className="empty-state">No project statistics available.</p>
          )}

          <h3>Developer Performance</h3>

          {(adminOverview.developerStatistics || []).map(developer => (
            <article className="bug" key={developer.developerId}>
              <div>
                <strong>{developer.email}</strong>
                <p>Assigned Bugs: {developer.assignedBugs}</p>
                <p>Resolved Bugs: {developer.resolvedBugs}</p>
              </div>
            </article>
          ))}

          {!adminOverview.developerStatistics?.length && (
            <p className="empty-state">No developer statistics available.</p>
          )}

          <button
            type="button"
            className="secondary"
            onClick={() => setActiveTab('bugs')}
          >
            Back to Bug Management
          </button>
        </section>
      )}

      {/* Project Details */}
      {activeTab === 'projectDetails' && role === 'ADMIN' && projectDetails && (
        <section className="panel">
          <h2>Project Details</h2>
          <h3>{projectDetails.name}</h3>

          <p><strong>Project ID:</strong> {projectDetails.projectId}</p>
          <p><strong>Description:</strong> {projectDetails.description || 'No description'}</p>
          <p><strong>Status:</strong> {projectDetails.archived ? 'Archived' : 'Active'}</p>
          <p>
            <strong>Created:</strong>{' '}
            {projectDetails.createdAt
              ? new Date(projectDetails.createdAt).toLocaleString()
              : 'Not available'}
          </p>

          <h3>Project Members</h3>

          {(projectDetails.members || []).map(member => (
            <article className="bug" key={member.userId}>
              <div>
                <strong>{member.email}</strong>
                <p>Role: {member.role}</p>
              </div>

              {member.role === 'DEVELOPER' && (
                <button
                  type="button"
                  className="secondary"
                  disabled={actionBusy}
                  onClick={() => removeDeveloper(member.userId)}
                >
                  {actionBusy ? 'Please wait...' : 'Remove Developer'}
                </button>
              )}
            </article>
          ))}

          {!projectDetails.members?.length && (
            <p className="empty-state">No project members found.</p>
          )}

          <button
            type="button"
            className="secondary"
            onClick={() => setActiveTab('bugs')}
          >
            Back to Bug Management
          </button>
        </section>
      )}

      {/* AI Code Checker */}
      {activeTab === 'code' && role === 'DEVELOPER' && (
        <CodeChecker token={token} />
      )}

      {/* Archived Projects */}
      {activeTab === 'archived' && role === 'ADMIN' && (
        <section className="panel">
          <h2>Archived Projects</h2>

          <button
            type="button"
            className="secondary"
            onClick={() => setActiveTab('bugs')}
          >
            Back to Bug Management
          </button>

          {loadingArchived && (
            <p className="loading-text">Loading archived projects...</p>
          )}

          {!loadingArchived && archivedProjects.map(project => (
            <article className="bug" key={project.id}>
              <div>
                <strong>#{project.id} · {project.name}</strong>
                <p>{project.description}</p>
              </div>

              <button
                type="button"
                disabled={actionBusy}
                onClick={() => restoreProject(project.id)}
              >
                {actionBusy ? 'Please wait...' : 'Restore Project'}
              </button>
            </article>
          ))}

          {!loadingArchived && !archivedProjects.length && (
            <p className="empty-state">No archived projects.</p>
          )}
        </section>
      )}

      {/* Bug Management */}
      {activeTab === 'bugs' && (
        <>
          {!projectId ? (
            <section className="panel">
              <h2>No project selected</h2>
              <p>Create a project or select a project to manage bugs.</p>
            </section>
          ) : (
            <>
              <section className="stats">
                <div><b>{bugs.length}</b><span>Total bugs</span></div>
                <div><b>{bugs.filter(bug => bug.status === 'OPEN').length}</b><span>Open</span></div>
                <div><b>{bugs.filter(bug => bug.status === 'IN_PROGRESS').length}</b><span>In progress</span></div>
                <div><b>{bugs.filter(bug => bug.status === 'RESOLVED').length}</b><span>Resolved</span></div>
              </section>

              {/* Admin Dashboard Reports */}
              {role === 'ADMIN' && report && (
                <section className="panel">
                  <h2>Dashboard Reports</h2>
                  <p><strong>Unassigned bugs:</strong> {report.unassigned}</p>
                  <p><strong>Duplicate bugs:</strong> {report.duplicates}</p>

                  <h3>Severity Statistics</h3>
                  {Object.entries(report.bySeverity || {}).map(([key, value]) => (
                    <p key={key}><strong>{key}:</strong> {value}</p>
                  ))}

                  <h3>Status Statistics</h3>
                  {Object.entries(report.byStatus || {}).map(([key, value]) => (
                    <p key={key}><strong>{key}:</strong> {value}</p>
                  ))}
                </section>
              )}

              <section className="layout">
                {/* Tester Bug Reporting */}
                {role === 'TESTER' && (
                  <div className="panel">
                    <h2>Report a bug</h2>

                    <form onSubmit={createBug}>
                      <input
                        placeholder="Bug title"
                        value={title}
                        onChange={e => setTitle(e.target.value)}
                        maxLength={200}
                        required
                        disabled={busy}
                      />

                      <textarea
                        placeholder="Describe what happened"
                        value={description}
                        onChange={e => setDescription(e.target.value)}
                        maxLength={5000}
                        required
                        disabled={busy}
                      />

                      <label><strong>Severity</strong></label>
                      <select
                        value={severity}
                        onChange={e => setSeverity(e.target.value)}
                        disabled={busy}
                      >
                        <option value="LOW">LOW</option>
                        <option value="MEDIUM">MEDIUM</option>
                        <option value="HIGH">HIGH</option>
                        <option value="CRITICAL">CRITICAL</option>
                      </select>

                      <textarea
                        placeholder="Paste error log (optional)"
                        value={log}
                        onChange={e => setLog(e.target.value)}
                        maxLength={10000}
                        disabled={busy}
                      />

                      <button type="submit" disabled={busy}>
                        {busy ? 'Submitting...' : 'Submit bug'}
                      </button>
                    </form>
                  </div>
                )}

                {/* Bug Reports */}
                <div className="panel">
                  <h2>Bug reports</h2>

                  {loadingBugs && (
                    <p className="loading-text">Loading bug reports...</p>
                  )}

                  {!loadingBugs && bugs.map(bug => (
                    <article className="bug" key={bug.id}>
                      <div>
                        <strong>#{bug.id} · {bug.title}</strong>
                        <p>{bug.description}</p>

                        <small>
                          {bug.severity} · {bug.status}
                          {bug.duplicateOfId
                            ? ' · Possible duplicate of #' + bug.duplicateOfId
                            : ''}
                        </small>

                        <p>
                          <small>
                            Assigned to: {bug.assignee?.email || 'Unassigned'}
                          </small>
                        </p>

                        {role === 'ADMIN' && (
                          <div
                            className="assignment"
                            style={{
                              display: 'flex',
                              flexDirection: 'column',
                              alignItems: 'stretch',
                              gap: '10px',
                              width: '100%',
                              maxWidth: '350px',
                              marginTop: '12px'
                            }}
                          >
                            <input
                              type="email"
                              placeholder="Enter developer email"
                              value={
                                assigneeEmails[bug.id] ??
                                bug.assignee?.email ??
                                ''
                              }
                              onChange={e =>
                                setAssigneeEmails(previous => ({
                                  ...previous,
                                  [bug.id]: e.target.value
                                }))
                              }
                              disabled={assignmentBusyId === bug.id}
                              style={{
                                width: '100%',
                                boxSizing: 'border-box',
                                padding: '11px',
                                fontSize: '14px'
                              }}
                            />

                            <button
                              type="button"
                              disabled={assignmentBusyId === bug.id}
                              onClick={() => assignBug(bug.id)}
                              style={{ width: '100%' }}
                            >
                              {assignmentBusyId === bug.id
                                ? 'Assigning...'
                                : 'Assign Developer'}
                            </button>
                          </div>
                        )}
                      </div>

                      <div className="actions">
                        {role === 'DEVELOPER' && (
                          <select
                            value={bug.status}
                            disabled={statusBusyId === bug.id}
                            onChange={e => status(bug.id, e.target.value)}
                          >
                            <option value="OPEN">OPEN</option>
                            <option value="IN_PROGRESS">IN_PROGRESS</option>
                            <option value="COMPLETED">COMPLETED</option>
                            <option value="READY_FOR_TESTING">READY_FOR_TESTING</option>
                          </select>
                        )}

                        {role === 'TESTER' &&
                          [
                            'COMPLETED',
                            'READY_FOR_TESTING',
                            'NOT_RESOLVED',
                            'REOPENED',
                            'RESOLVED'
                          ].includes(bug.status) && (
                            <div className="verification-panel">
                              <h3>Verify Bug #{bug.id}</h3>

                              <p>
                                Please test the actual application before
                                submitting your result.
                              </p>

                              <textarea
                                placeholder="Enter your testing comments..."
                                value={verificationComments[bug.id] || ''}
                                onChange={e =>
                                  setVerificationComments(previous => ({
                                    ...previous,
                                    [bug.id]: e.target.value
                                  }))
                                }
                                maxLength={5000}
                                disabled={verificationBusy}
                              />

                              <textarea
                                placeholder="Evidence or testing details (optional)"
                                value={verificationEvidence[bug.id] || ''}
                                onChange={e =>
                                  setVerificationEvidence(previous => ({
                                    ...previous,
                                    [bug.id]: e.target.value
                                  }))
                                }
                                maxLength={5000}
                                disabled={verificationBusy}
                              />

                              <div className="actions">
                                <button
                                  type="button"
                                  disabled={verificationBusy}
                                  onClick={() => submitVerification(bug.id, 'RESOLVED')}
                                >
                                  {verificationBusy ? 'Submitting...' : 'Resolved'}
                                </button>

                                <button
                                  type="button"
                                  className="secondary"
                                  disabled={verificationBusy}
                                  onClick={() =>
                                    submitVerification(bug.id, 'NOT_RESOLVED')
                                  }
                                >
                                  Not Resolved
                                </button>
                              </div>
                            </div>
                          )}

                        {(role === 'ADMIN' || role === 'DEVELOPER') && (
                          <button
                            type="button"
                            className="secondary"
                            disabled={analysisBusyId !== null}
                            onClick={() => analyze(bug.id)}
                          >
                            {analysisBusyId === bug.id
                              ? 'Analyzing...'
                              : 'AI analyze'}
                          </button>
                        )}

                        <button
                          type="button"
                          className="secondary"
                          disabled={loadingComments}
                          onClick={() => loadComments(bug.id)}
                        >
                          {loadingComments && selectedBug === bug.id
                            ? 'Loading...'
                            : 'Comments'}
                        </button>
                      </div>
                    </article>
                  ))}

                  {!loadingBugs && !bugs.length && (
                    <p className="empty-state">
                      No bugs yet. Report the first one.
                    </p>
                  )}
                </div>
              </section>

              {/* Comments */}
              {selectedBug && (
                <section className="panel">
                  <h2>Comments for Bug #{selectedBug}</h2>

                  {loadingComments && (
                    <p className="loading-text">Loading comments...</p>
                  )}

                  {!loadingComments && comments.map(comment => (
                    <article className="bug" key={comment.id}>
                      <div>
                        <strong>
                          {comment.author?.fullName ||
                            comment.author?.email ||
                            'User'}
                        </strong>
                        <p>{comment.body}</p>
                        <small>
                          {comment.createdAt
                            ? new Date(comment.createdAt).toLocaleString()
                            : ''}
                        </small>
                      </div>
                    </article>
                  ))}

                  {!loadingComments && !comments.length && (
                    <p>No comments yet.</p>
                  )}

                  <form onSubmit={addComment}>
                    <textarea
                      placeholder="Write your comment..."
                      value={commentBody}
                      onChange={e => setCommentBody(e.target.value)}
                      maxLength={5000}
                      required
                      disabled={commentBusy}
                    />

                    <button
                      type="submit"
                      disabled={!commentBody.trim() || commentBusy || loadingComments}
                    >
                      {commentBusy ? 'Adding...' : 'Add comment'}
                    </button>

                    <button
                      type="button"
                      className="secondary"
                      disabled={commentBusy}
                      onClick={() => {
                        setSelectedBug(null);
                        setComments([]);
                        setCommentBody('');
                      }}
                    >
                      Close comments
                    </button>
                  </form>
                </section>
              )}

              {/* AI Bug Analysis */}
              {analysis && (
                <section className="panel">
                  <h2>AI analysis</h2>
                  <pre>{analysis}</pre>

                  <button
                    type="button"
                    className="secondary"
                    onClick={() => setAnalysis('')}
                  >
                    Close
                  </button>
                </section>
              )}
            </>
          )}
        </>
      )}

      <footer>
        AI suggestions are advisory. Review fixes and test code before
        applying them.
      </footer>
    </main>
  );
}
