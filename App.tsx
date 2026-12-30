import { useEffect, useState } from "react";
import { Activity, ArrowUpRight, Boxes, CheckCircle2, CircleDot, GitBranch, Plus, Workflow } from "lucide-react";

type Task = { id: string; name: string; dependsOn: string[] };
type WorkflowItem = {
  id: string;
  name: string;
  description?: string;
  tasks: Task[];
  createdAt: string;
};

const sample: WorkflowItem[] = [
  {
    id: "demo-1",
    name: "Customer onboarding",
    description: "Validate and prepare a new customer account",
    tasks: [
      { id: "validate", name: "Validate customer", dependsOn: [] },
      { id: "enrich", name: "Enrich profile", dependsOn: ["validate"] },
      { id: "notify", name: "Send notification", dependsOn: ["enrich"] }
    ],
    createdAt: new Date().toISOString()
  }
];

export default function App() {
  const [items, setItems] = useState<WorkflowItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetch("/api/v1/workflows")
      .then((response) => {
        if (!response.ok) throw new Error("API unavailable");
        return response.json();
      })
      .then((data: WorkflowItem[]) => setItems(data))
      .catch(() => {
        setItems(sample);
        setError("Showing sample data. Start the backend and PostgreSQL to load saved workflows.");
      })
      .finally(() => setLoading(false));
  }, []);

  const totalTasks = items.reduce((sum, item) => sum + item.tasks.length, 0);

  return (
    <main className="shell">
      <aside className="sidebar">
        <div className="brand"><div className="brand-mark"><Workflow size={19} /></div><span>workgraph</span></div>
        <div className="workspace-label">WORKSPACE</div>
        <nav>
          <a className="nav-item active"><Boxes size={17} /> Workflows <span className="nav-count">{items.length}</span></a>
          <a className="nav-item"><Activity size={17} /> Observability</a>
          <a className="nav-item"><GitBranch size={17} /> Architecture</a>
        </nav>
        <div className="sidebar-bottom">
          <div className="status-dot" />
          <div><strong>Local environment</strong><small>Development workspace</small></div>
        </div>
      </aside>

      <section className="main">
        <header className="topbar">
          <div className="breadcrumb">Workspace <span>/</span> <strong>Workflows</strong></div>
          <div className="top-meta"><span className="env-pill">LOCAL</span><span className="avatar">WG</span></div>
        </header>

        <div className="content">
          <div className="page-heading">
            <div>
              <div className="eyebrow">ORCHESTRATION</div>
              <h1>Workflows</h1>
              <p>Design, validate, and manage dependency-driven processes.</p>
            </div>
            <button className="primary" onClick={() => document.getElementById("create-workflow")?.scrollIntoView({ behavior: "smooth" })}>
              <Plus size={16} /> New workflow
            </button>
          </div>

          {error && <div className="notice"><CircleDot size={15} />{error}</div>}

          <div className="metrics">
            <div className="metric-card"><div className="metric-top"><span>Total workflows</span><Workflow size={17} /></div><strong>{loading ? "—" : items.length}</strong><small>Definitions in this workspace</small></div>
            <div className="metric-card"><div className="metric-top"><span>Defined tasks</span><Boxes size={17} /></div><strong>{loading ? "—" : totalTasks}</strong><small>Across available workflows</small></div>
            <div className="metric-card"><div className="metric-top"><span>API status</span><Activity size={17} /></div><strong className="metric-status">{error ? "Offline" : loading ? "Checking" : "Connected"}</strong><small>Backend connection</small></div>
          </div>

          <section className="section">
            <div className="section-heading"><div><h2>Workflow registry</h2><p>Saved workflow definitions and dependency counts.</p></div><span className="subtle-tag">{items.length} RECORDS</span></div>
            <div className="table-wrap">
              <table>
                <thead><tr><th>WORKFLOW</th><th>TASKS</th><th>CREATED</th><th>STATUS</th><th></th></tr></thead>
                <tbody>
                  {items.map((item) => (
                    <tr key={item.id}>
                      <td><div className="workflow-name"><div className="workflow-icon"><GitBranch size={16} /></div><div><strong>{item.name}</strong><small>{item.description || "No description provided"}</small></div></div></td>
                      <td>{item.tasks.length} tasks</td>
                      <td>{new Date(item.createdAt).toLocaleDateString()}</td>
                      <td><span className="status-label"><CheckCircle2 size={14} /> Defined</span></td>
                      <td><ArrowUpRight size={16} className="muted-icon" /></td>
                    </tr>
                  ))}
                  {!loading && items.length === 0 && <tr><td colSpan={5} className="empty">No workflows yet. Create one to get started.</td></tr>}
                </tbody>
              </table>
            </div>
          </section>

          <section className="section create-section" id="create-workflow">
            <div className="section-heading"><div><h2>Quick API reference</h2><p>Create a workflow by sending a validated DAG definition.</p></div></div>
            <div className="code-card">
              <div className="code-header"><span><i /> POST</span><code>/api/v1/workflows</code><span className="json-label">JSON</span></div>
              <pre>{`{
  "name": "Customer onboarding",
  "tasks": [
    { "id": "validate", "name": "Validate customer", "dependsOn": [] },
    { "id": "notify", "name": "Send notification", "dependsOn": ["validate"] }
  ]
}`}</pre>
            </div>
          </section>
          <footer>WORKGRAPH <span>·</span> Workflow Orchestration Engine <span>·</span> Foundation release</footer>
        </div>
      </section>
    </main>
  );
}
