import { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  Activity, ArrowRight, BookOpen, Braces, Check, ChevronRight, CircleAlert, Clock3,
  Download, FileCode2, FileText, GitCompareArrows, Gauge, History, Layers3, LoaderCircle,
  Play, Settings2, ShieldCheck, Sparkles, Upload, X,
} from 'lucide-react';
import type { ChangeEvent, ReactNode } from 'react';
import { filterFindings } from './analysis-utils';
import './styles.css';

type Change = {
  id: string; severity: string; changeType: string; endpoint: string; oldValue: string;
  newValue: string; explanation: string; suggestedSolution: string; confidence: number; status: string;
};
type Analysis = {
  id: string; oldTitle: string; newTitle: string; changes: Change[]; autoFixable: number; manualReview: number;
};
type Artifacts = {
  adapterJson: string; javaSource: string; ruleCount: string; manualReviewCount: string; limitations: string;
};
type Project = { id: string; name: string; description: string };
type HistoryAnalysis = { id: string; oldContractVersion: string; newContractVersion: string; totalFindings: number; createdAt: string };
type Event = {
  id: string; originalRequestJson: string; transformedRequestJson: string; responseJson: string;
  outcome: string; failureReason: string; createdAt: string;
};
type User = { id: string; displayName: string; age: string; status: string; email: string; createdAt: string };
type Page = 'Overview' | 'New Analysis' | 'Analysis History' | 'Adapter Artifacts' | 'Bridge Simulator' | 'Settings';

const apiBase = import.meta.env.DEV ? '' : 'http://localhost:8080';
const navigation: { name: Page; icon: typeof Gauge }[] = [
  { name: 'Overview', icon: Gauge },
  { name: 'New Analysis', icon: GitCompareArrows },
  { name: 'Analysis History', icon: History },
  { name: 'Adapter Artifacts', icon: Braces },
  { name: 'Bridge Simulator', icon: Play },
  { name: 'Settings', icon: Settings2 },
];

async function readJson<T>(response: Response): Promise<T> {
  const text = await response.text();
  let payload: Record<string, unknown> = {};
  try { payload = text ? JSON.parse(text) as Record<string, unknown> : {}; } catch { payload = {}; }
  if (!response.ok) {
    const details = Array.isArray(payload.details) ? payload.details.join(', ') : '';
    throw new Error(String(payload.message || payload.error || details || `Request failed (${response.status}).`));
  }
  return payload as T;
}

function App() {
  const [page, setPage] = useState<Page>('Overview');
  const [analysis, setAnalysis] = useState<Analysis | null>(null);
  const [artifacts, setArtifacts] = useState<Artifacts | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [toast, setToast] = useState('');

  async function runDemo() {
    setBusy(true); setError('');
    try {
      const result = await readJson<Analysis>(await fetch(`${apiBase}/api/analyses/demo`, { method: 'POST' }));
      setAnalysis(result); setArtifacts(null); setPage('Overview'); setToast('Demo analysis saved to history.');
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'Could not run analysis.'); }
    finally { setBusy(false); }
  }
  async function compareFiles(oldFile: File, newFile: File) {
    const form = new FormData(); form.append('oldSpec', oldFile); form.append('newSpec', newFile);
    setBusy(true); setError('');
    try {
      const result = await readJson<Analysis>(await fetch(`${apiBase}/api/analyses/compare`, { method: 'POST', body: form }));
      setAnalysis(result); setArtifacts(null); setToast('Contract comparison saved.');
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'Could not compare contracts.'); }
    finally { setBusy(false); }
  }
  async function openAnalysis(id: string) {
    setBusy(true); setError('');
    try {
      setAnalysis(await readJson<Analysis>(await fetch(`${apiBase}/api/analyses/${id}`)));
      setArtifacts(null); setPage('Overview');
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'Could not load analysis.'); }
    finally { setBusy(false); }
  }
  async function generateArtifacts() {
    if (!analysis) return;
    setBusy(true); setError('');
    try {
      setArtifacts(await readJson<Artifacts>(await fetch(`${apiBase}/api/analyses/${analysis.id}/adapter`, { method: 'POST' })));
      setToast('Adapter artifacts generated from safe analysis rules.');
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'Could not generate artifacts.'); }
    finally { setBusy(false); }
  }

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(''), 3500);
    return () => window.clearTimeout(timer);
  }, [toast]);

  return <div className="app-shell">
    <aside className="sidebar">
      <a className="brand" href="#" onClick={event => { event.preventDefault(); setPage('Overview'); }}>
        <span className="brand-mark"><GitCompareArrows size={19} /></span>
        <span><b>APIBridge</b><small>CONTRACT COMPATIBILITY</small></span>
      </a>
      <div className="workspace-pill"><span className="status-dot" />LOCAL WORKSPACE</div>
      <nav aria-label="Primary navigation">
        {navigation.map(({ name, icon: Icon }) => <button key={name} aria-label={name} className={page === name ? 'nav-item active' : 'nav-item'} onClick={() => setPage(name)}>
          <Icon size={17} aria-hidden="true" /><span>{name}</span>{name === 'Overview' && analysis && <span className="nav-count">{analysis.changes.length}</span>}
        </button>)}
      </nav>
      <div className="sidebar-bottom">
        <div className="mode-card"><ShieldCheck size={17} /><span><b>Local demo</b><small>Rule-based analysis</small></span></div>
        <small className="build-tag">No external AI or binary runtime</small>
      </div>
    </aside>
    <main className="main-content">
      <header className="topbar"><div className="breadcrumb"><Layers3 size={15} /> APIBRIDGE <span>/</span> {page.toUpperCase()}</div><span className="topbar-label">OPENAPI 3.x WORKSPACE</span></header>
      {error && <div className="alert error-alert" role="alert"><CircleAlert size={17} /><span>{error}</span><button aria-label="Dismiss error" onClick={() => setError('')}><X size={15} /></button></div>}
      {toast && <div className="toast" role="status"><Check size={16} />{toast}</div>}
      {page === 'Overview' && <Overview analysis={analysis} busy={busy} onPage={setPage} onDemo={runDemo} onGenerate={() => setPage('Adapter Artifacts')} />}
      {page === 'New Analysis' && <NewAnalysis busy={busy} onDemo={runDemo} onCompare={compareFiles} />}
      {page === 'Analysis History' && <AnalysisHistory openAnalysis={openAnalysis} />}
      {page === 'Adapter Artifacts' && <AdapterArtifacts analysis={analysis} artifacts={artifacts} busy={busy} onGenerate={generateArtifacts} />}
      {page === 'Bridge Simulator' && <BridgeSimulator />}
      {page === 'Settings' && <SettingsPage />}
    </main>
  </div>;
}

function PageHeading({ eyebrow, title, copy, children }: { eyebrow: string; title: string; copy: string; children?: ReactNode }) {
  return <div className="page-heading"><span className="eyebrow">{eyebrow}</span><div className="heading-row"><div><h1>{title}</h1><p>{copy}</p></div>{children}</div></div>;
}
function Workflow() {
  const steps = [
    ['01', 'Upload v1 + v2', 'Select two OpenAPI specs'],
    ['02', 'Detect changes', 'Review breaking changes'],
    ['03', 'Review impact', 'Rule-based explanations'],
    ['04', 'Generate mapping', 'Safe rules + manual review'],
    ['05', 'Simulate request', 'Inspect the real v2 response'],
  ];
  return <section className="workflow" aria-label="How it works">
    <div className="section-title"><span>HOW IT WORKS</span><small>Contract change to tested compatibility</small></div>
    <ol>{steps.map(([number, title, detail], index) => <li key={number}><span className="step-number">{number}</span><div><b>{title}</b><small>{detail}</small></div>{index < steps.length - 1 && <ArrowRight size={14} className="step-arrow" />}</li>)}</ol>
  </section>;
}
function Overview({ analysis, busy, onPage, onDemo, onGenerate }: { analysis: Analysis | null; busy: boolean; onPage: (page: Page) => void; onDemo: () => void; onGenerate: () => void }) {
  return <div className="page-wrap">
    <PageHeading eyebrow="API CHANGE SAFETY" title="Catch breaking changes before release." copy="For API teams maintaining clients across versions: compare OpenAPI contracts, understand compatibility risks, and test a legacy-to-current request bridge.">
      <button className="button primary" onClick={() => onPage('New Analysis')}><GitCompareArrows size={16} />New analysis</button>
    </PageHeading>
    <Workflow />
    {!analysis ? <section className="welcome-panel">
      <div className="welcome-icon"><Sparkles size={20} /></div><div><span className="eyebrow">READY-TO-RUN DEMO</span><h2>Start with bundled v1 and v2 user APIs</h2><p>Get a saved analysis with real findings, then generate an adapter mapping and run the live bridge.</p></div>
      <button className="button primary" disabled={busy} onClick={onDemo}>{busy ? <><LoaderCircle className="spin" size={16} />Analyzing…</> : <>Run sample analysis<ArrowRight size={15} /></>}</button>
    </section> : <>
      <Summary analysis={analysis} />
      <div className="section-title findings-title"><span>LATEST ANALYSIS</span><button className="text-button" onClick={() => onPage('Overview')}>Analysis {analysis.id.slice(0, 8)}</button></div>
      <div className="analysis-banner"><div><span className="eyebrow">CONTRACT COMPARISON</span><h2>{analysis.oldTitle} <ArrowRight size={17} /> {analysis.newTitle}</h2><p>Explanations are deterministic rules, not generated by an AI model.</p></div>
        <div className="banner-actions"><button className="button secondary" onClick={onGenerate}><Braces size={15} />Adapter artifacts</button><button className="button secondary" onClick={() => onPage('Bridge Simulator')}><Play size={15} />Run simulator</button></div>
      </div>
      <Findings analysis={analysis} />
    </>}
    <div className="quick-links"><button onClick={() => onPage('Analysis History')}><History size={17} /><span><b>Analysis history</b><small>Reopen saved comparisons</small></span><ChevronRight size={15} /></button><button onClick={() => onPage('Bridge Simulator')}><Activity size={17} /><span><b>Bridge simulator</b><small>Submit a legacy JSON request</small></span><ChevronRight size={15} /></button></div>
  </div>;
}
function Summary({ analysis }: { analysis: Analysis }) {
  const critical = analysis.changes.filter(change => change.severity === 'CRITICAL').length;
  return <section className="summary-grid" aria-label="Analysis summary">
    <SummaryCard icon={<FileText size={17} />} label="Total changes" value={analysis.changes.length} detail="Detected across analyzed operations" tone="blue" />
    <SummaryCard icon={<CircleAlert size={17} />} label="Critical changes" value={critical} detail="Needs attention before release" tone="red" />
    <SummaryCard icon={<ShieldCheck size={17} />} label="Safe auto-mappings" value={analysis.autoFixable} detail="Supported rename / integer-to-string rules" tone="green" />
    <SummaryCard icon={<BookOpen size={17} />} label="Manual review" value={analysis.manualReview} detail="Requires an API owner decision" tone="amber" />
  </section>;
}
function SummaryCard({ icon, label, value, detail, tone }: { icon: ReactNode; label: string; value: number; detail: string; tone: string }) {
  return <article className={`summary-card ${tone}`}><div className="summary-icon">{icon}</div><span>{label}</span><strong>{value}</strong><small>{detail}</small></article>;
}
function NewAnalysis({ busy, onDemo, onCompare }: { busy: boolean; onDemo: () => void; onCompare: (oldFile: File, newFile: File) => void }) {
  const [oldFile, setOldFile] = useState<File | null>(null);
  const [newFile, setNewFile] = useState<File | null>(null);
  function choose(set: (file: File | null) => void) { return (event: ChangeEvent<HTMLInputElement>) => set(event.target.files?.[0] ?? null); }
  return <div className="page-wrap">
    <PageHeading eyebrow="NEW ANALYSIS" title="Compare two API contracts." copy="Upload OpenAPI 3.x JSON or YAML files. The original specifications and findings are stored in the existing analysis history." />
    <div className="upload-grid">
      <UploadCard title="Version 1 · current / legacy" file={oldFile} onChange={choose(setOldFile)} />
      <div className="upload-divider"><ArrowRight size={18} /><small>COMPARE</small></div>
      <UploadCard title="Version 2 · proposed" file={newFile} onChange={choose(setNewFile)} />
    </div>
    <div className="button-row"><button className="button primary" disabled={busy || !oldFile || !newFile} onClick={() => oldFile && newFile && onCompare(oldFile, newFile)}>{busy ? <><LoaderCircle size={16} className="spin" />Comparing…</> : <>Compare uploaded specs<ArrowRight size={15} /></>}</button><span>Supported: OpenAPI 3.x · JSON or YAML</span></div>
    <section className="demo-strip"><div><span className="eyebrow">BUNDLED EXAMPLE</span><h2>Try the user API comparison</h2><p>Uses the project's committed legacy v1 and current v2 examples; saves a real analysis.</p></div><button className="button secondary" disabled={busy} onClick={onDemo}><Play size={15} />{busy ? 'Running…' : 'Run sample analysis'}</button></section>
  </div>;
}
function UploadCard({ title, file, onChange }: { title: string; file: File | null; onChange: (event: ChangeEvent<HTMLInputElement>) => void }) {
  return <label className="upload-card"><span className="upload-icon"><Upload size={19} /></span><b>{title}</b><small>{file ? file.name : 'Choose an OpenAPI JSON or YAML file'}</small><input type="file" accept=".json,.yaml,.yml,application/json,text/yaml" onChange={onChange} aria-label={title} /></label>;
}
function Findings({ analysis }: { analysis: Analysis }) {
  const [severity, setSeverity] = useState('ALL');
  const [endpoint, setEndpoint] = useState('ALL');
  const [changeType, setChangeType] = useState('ALL');
  const [safeOnly, setSafeOnly] = useState(false);
  const endpoints = useMemo(() => [...new Set(analysis.changes.map(change => change.endpoint))], [analysis]);
  const types = useMemo(() => [...new Set(analysis.changes.map(change => change.changeType))], [analysis]);
  const changes = filterFindings(analysis.changes, { severity, endpoint, changeType, safeOnly });
  return <section className="findings-section">
    <div className="filter-toolbar">
      <div><b>Breaking changes</b><span>{changes.length} of {analysis.changes.length} findings</span></div>
      <div className="filter-controls">
        <label>Severity<select value={severity} onChange={event => setSeverity(event.target.value)}><option value="ALL">All severities</option>{['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].map(item => <option key={item}>{item}</option>)}</select></label>
        <label>Endpoint<select value={endpoint} onChange={event => setEndpoint(event.target.value)}><option value="ALL">All endpoints</option>{endpoints.map(item => <option key={item}>{item}</option>)}</select></label>
        <label>Change type<select value={changeType} onChange={event => setChangeType(event.target.value)}><option value="ALL">All types</option>{types.map(item => <option key={item}>{item.replaceAll('_', ' ')}</option>)}</select></label>
        <label className="check-filter"><input type="checkbox" checked={safeOnly} onChange={event => setSafeOnly(event.target.checked)} />Safe to auto-map</label>
      </div>
    </div>
    {changes.length ? <div className="finding-list">{changes.map(change => <ChangeCard key={change.id} change={change} />)}</div>
      : <div className="empty-state"><FileText size={20} /><b>No findings match these filters</b><span>Adjust a filter to see more changes.</span></div>}
  </section>;
}
function ChangeCard({ change }: { change: Change }) {
  const safe = change.status === 'AUTO_FIXABLE';
  return <article className="change-card">
    <div className="change-top"><span className={`severity-badge ${change.severity.toLowerCase()}`}>{change.severity}</span><span className="change-name">{change.changeType.replaceAll('_', ' ')}</span><span className={`safety ${safe ? 'safe' : 'manual'}`}>{safe ? <Check size={13} /> : <BookOpen size={13} />}{safe ? 'Safe to auto-map' : 'Manual review required'}</span></div>
    <div className="change-meta"><span><b>Endpoint</b>{change.endpoint}</span><span><b>Affected field / value</b>{change.oldValue} <ArrowRight size={12} /> {change.newValue}</span></div>
    <p className="change-explanation"><b>Why it breaks</b>{change.explanation}</p>
    <p className="recommendation"><b>Recommended action</b>{change.suggestedSolution}</p>
  </article>;
}
function AnalysisHistory({ openAnalysis }: { openAnalysis: (id: string) => void }) {
  const [items, setItems] = useState<{ project: Project; analysis: HistoryAnalysis }[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  async function load() {
    setLoading(true); setError('');
    try {
      const projects = await readJson<Project[]>(await fetch(`${apiBase}/api/projects`));
      const collected = await Promise.all(projects.map(async project => {
        const history = await readJson<HistoryAnalysis[]>(await fetch(`${apiBase}/api/projects/${project.id}/analyses`));
        return history.map(analysis => ({ project, analysis }));
      }));
      setItems(collected.flat().sort((a, b) => b.analysis.createdAt.localeCompare(a.analysis.createdAt)));
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'Could not load analysis history.'); }
    finally { setLoading(false); }
  }
  useEffect(() => { void load(); }, []);
  return <div className="page-wrap">
    <PageHeading eyebrow="SAVED ANALYSES" title="Analysis history." copy="Browse and reopen persisted comparisons and their findings." />
    <div className="history-toolbar"><span>Stored project analyses</span><button className="button secondary" onClick={() => void load()}>Refresh</button></div>
    {loading ? <LoadingState label="Loading saved analyses…" /> : error ? <div className="inline-error" role="alert">{error}</div> : items.length ? <div className="history-list">{items.map(({ project, analysis }) => <button key={analysis.id} className="history-row" onClick={() => openAnalysis(analysis.id)}>
      <span className="history-icon"><GitCompareArrows size={17} /></span><span className="history-info"><b>{analysis.oldContractVersion} <ArrowRight size={13} /> {analysis.newContractVersion}</b><small>{project.name} · {new Date(analysis.createdAt).toLocaleString()}</small></span><span className="history-findings">{analysis.totalFindings} changes</span><ChevronRight size={16} />
    </button>)}</div> : <div className="empty-state"><History size={22} /><b>No saved analyses yet</b><span>Run the bundled demo or upload two contracts to create analysis history.</span></div>}
  </div>;
}
function AdapterArtifacts({ analysis, artifacts, busy, onGenerate }: { analysis: Analysis | null; artifacts: Artifacts | null; busy: boolean; onGenerate: () => void }) {
  return <div className="page-wrap">
    <PageHeading eyebrow="ADAPTER ARTIFACTS" title="Generate a reviewable mapping." copy="This tool emits a JSON mapping file and Java source for supported safe transformations." />
    {!analysis ? <div className="empty-state"><Braces size={22} /><b>Run an analysis first</b><span>Artifact rules are derived from the active analysis findings.</span></div> : <>
      <section className="artifact-callout"><div><span className="eyebrow">CURRENT ANALYSIS</span><h2>{analysis.oldTitle} <ArrowRight size={16} /> {analysis.newTitle}</h2><p>{analysis.autoFixable} safe mapping(s) · {analysis.manualReview} manual review item(s)</p></div><button className="button primary" disabled={busy} onClick={onGenerate}>{busy ? <><LoaderCircle size={15} className="spin" />Generating…</> : <><Braces size={15} />Generate artifacts</>}</button></section>
      {artifacts && <>
        <section className="artifact-notes"><ShieldCheck size={17} /><div><b>Generated {artifacts.ruleCount} safe mapping(s)</b><p>{artifacts.limitations} {artifacts.manualReviewCount} finding(s) need manual review and are excluded from executable mappings.</p></div></section>
        <ArtifactPanel title="adapter-mapping.json" description="Machine-readable mapping rules for the supported transformations." content={artifacts.adapterJson} />
        <ArtifactPanel title="LegacyApiAdapter.java" description="Runnable Jackson-based transform(String) helper. Add Jackson Databind to the host application." content={artifacts.javaSource} />
        <section className="integration-card"><h2>Integration checklist</h2><ol><li>Add Jackson Databind to your adapter service dependencies.</li><li>Copy the Java source into your application and compile it with your supported JDK.</li><li>Call <code>LegacyApiAdapter.transform(requestJson)</code> before forwarding to v2.</li><li>Review every excluded/manual finding with the API owner; generated mappings do not provide routing, defaults, or enum substitutions.</li></ol></section>
      </>}
      {!artifacts && <div className="empty-state compact-empty"><FileCode2 size={21} /><b>Artifacts have not been generated</b><span>Generation uses only changes marked safe by the analysis rules.</span></div>}
    </>}
  </div>;
}
function ArtifactPanel({ title, description, content }: { title: string; description: string; content: string }) {
  function download() {
    const url = URL.createObjectURL(new Blob([content], { type: title.endsWith('.json') ? 'application/json' : 'text/x-java-source' }));
    const anchor = document.createElement('a'); anchor.href = url; anchor.download = title; anchor.click(); URL.revokeObjectURL(url);
  }
  return <section className="artifact-panel"><header><div><b>{title}</b><small>{description}</small></div><button className="button secondary" onClick={download}><Download size={14} />Download</button></header><pre>{content}</pre></section>;
}
function BridgeSimulator() {
  const [request, setRequest] = useState('{\n  "fullName": "Ada Lovelace",\n  "age": 36,\n  "status": "active"\n}');
  const [response, setResponse] = useState<User | null>(null);
  const [event, setEvent] = useState<Event | null>(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [events, setEvents] = useState<Event[]>([]);
  async function loadEvents() {
    setEvents(await readJson<Event[]>(await fetch(`${apiBase}/api/transformation-events`)));
  }
  useEffect(() => { void loadEvents().catch(reason => setError(reason instanceof Error ? reason.message : 'Could not load events.')); }, []);
  async function submit() {
    setBusy(true); setError(''); setResponse(null); setEvent(null);
    try {
      const result = await readJson<User>(await fetch(`${apiBase}/api/bridge/v1/users`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: request,
      }));
      setResponse(result);
      const history = await readJson<Event[]>(await fetch(`${apiBase}/api/transformation-events`));
      setEvents(history); setEvent(history[0] ?? null);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Bridge request failed.');
      try { await loadEvents(); } catch (historyError) { setError(`${reason instanceof Error ? reason.message : 'Bridge request failed.'} Transformation history could not be refreshed: ${historyError instanceof Error ? historyError.message : 'unknown error'}`); }
    } finally { setBusy(false); }
  }
  const transformed = event?.transformedRequestJson ? pretty(event.transformedRequestJson) : '';
  return <div className="page-wrap">
    <PageHeading eyebrow="LIVE BRIDGE SIMULATOR" title="See the request change in real time." copy="Submit JSON to the persisted v1 bridge. It applies the configured rules, calls the real v2 user service, and records the outcome." />
    <div className="bridge-route"><span>POST /api/bridge/v1/users</span><ArrowRight size={16} /><b>Adapter rules</b><ArrowRight size={16} /><span>POST /api/v2/users</span></div>
    {error && <div className="inline-error" role="alert">{error}</div>}
    <div className="simulator-grid">
      <section className="simulator-pane"><div className="pane-title"><span>01</span><b>Legacy v1 request</b><small>JSON input</small></div><label className="sr-only" htmlFor="request-json">Legacy v1 request JSON</label><textarea id="request-json" spellCheck={false} value={request} onChange={change => setRequest(change.target.value)} /><button className="button primary" disabled={busy} onClick={submit}>{busy ? <><LoaderCircle size={15} className="spin" />Sending…</> : <><Play size={15} />Submit request</>}</button></section>
      <section className="simulator-pane"><div className="pane-title"><span>02</span><b>Transformed v2 request</b><small>Persisted event data</small></div><pre className={transformed ? 'json-output' : 'json-output placeholder'}>{transformed || 'The adapter output appears here after submission.'}</pre></section>
    </div>
    {event && <div className="applied-rules"><b>Applied rules</b><span><Check size={13} />fullName → displayName</span><span><Check size={13} />integer age → string</span>{!safeHasEmail(event.transformedRequestJson) && <span><Check size={13} />default email added</span>}<span className={event.outcome === 'SUCCESS' ? 'outcome-good' : 'outcome-bad'}>{event.outcome} · {new Date(event.createdAt).toLocaleString()}</span></div>}
    <section className="response-panel"><div className="pane-title"><span>03</span><b>Actual v2 API response</b><small>POST /api/v2/users result</small></div>{response ? <pre className="json-output">{JSON.stringify(response, null, 2)}</pre> : <div className="response-empty">The returned user or structured compatibility error will appear here.</div>}</section>
    <section className="history-preview"><div className="section-title"><span>RECENT TRANSFORMATIONS</span><button className="text-button" onClick={() => void loadEvents().catch(reason => setError(reason.message))}>Refresh history</button></div>
      {events.length ? events.slice(0, 5).map(item => <div className="event-row" key={item.id}><span className={`event-outcome ${item.outcome === 'SUCCESS' ? 'good' : 'bad'}`}>{item.outcome}</span><span>{new Date(item.createdAt).toLocaleString()}</span><small>{item.failureReason || 'Legacy user request processed'}</small></div>) : <div className="response-empty">No transformation events stored yet.</div>}
    </section>
  </div>;
}
function pretty(value: string) { try { return JSON.stringify(JSON.parse(value), null, 2); } catch { return value; } }
function safeHasEmail(value: string) { try { return Boolean(JSON.parse(value).email); } catch { return false; } }
function LoadingState({ label }: { label: string }) { return <div className="loading-state"><LoaderCircle className="spin" size={19} />{label}</div>; }
function SettingsPage() {
  return <div className="page-wrap">
    <PageHeading eyebrow="PROJECT SETTINGS" title="Local demo configuration." copy="A transparent overview of this portfolio build's current runtime and evidence boundaries." />
    <div className="settings-grid"><article><span className="settings-icon"><Activity size={17} /></span><b>Backend service</b><p>Spring Boot API at <code>http://localhost:8080</code>. PostgreSQL is used with the local profile; tests use H2.</p><span className="settings-status">LOCAL CONFIGURATION</span></article>
      <article><span className="settings-icon"><Sparkles size={17} /></span><b>Change explanations</b><p>Rule-based explanations only. No model provider is configured and no AI-generated result is claimed.</p><span className="settings-status">RULE-BASED</span></article>
      <article><span className="settings-icon"><Braces size={17} /></span><b>Adapter output</b><p>Generated artifacts are JSON mappings and Java transformation source; no binary adapter is generated.</p><span className="settings-status">JSON + JAVA SOURCE</span></article>
    </div>
    <section className="scope-card"><h2>Current comparison scope</h2><p>Supported breaking-change checks include removed paths and operations, request/response field removals, required field additions, type changes, enum value removals, and same-type field renames.</p><p>Parameter-level changes, security scheme differences, nested schema resolution, path-move inference, response adaptation, and default-value inference are not supported. Findings needing semantic decisions are marked for manual review.</p></section>
  </div>;
}

createRoot(document.getElementById('root')!).render(<App />);
