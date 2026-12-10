import { useEffect, useState } from "react";
import { getHistory, deleteAnalysis } from "../services/historyService";
import { errorMessage } from "../services/api";
import AnalysisResult from "../components/AnalysisResult";

function formatDate(value) {
  return value ? new Date(value).toLocaleString() : "-";
}

function History() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selected, setSelected] = useState(null);

  const loadHistory = () =>
    getHistory()
      .then((data) => {
        setHistory(data);
        setError("");
      })
      .catch((err) => {
        console.error("History Error:", err);
        setError(errorMessage(err, "Failed to load history."));
      })
      .finally(() => setLoading(false));

  useEffect(() => {
    loadHistory();
  }, []);

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this analysis?")) return;

    try {
      await deleteAnalysis(id);
      if (selected?.id === id) setSelected(null);
      loadHistory();
    } catch (err) {
      console.error("Delete Error:", err);
      setError(errorMessage(err, "Delete failed."));
    }
  };

  return (
    <div className="container mt-5">
      <div className="card shadow-lg p-4">
        <h2 className="text-center text-primary mb-4">Analysis History</h2>

        {error && <div className="alert alert-danger">{error}</div>}

        <div className="table-responsive">
          <table className="table table-bordered table-hover align-middle">
            <thead className="table-dark">
              <tr>
                <th>Date</th>
                <th>Candidate</th>
                <th>Email</th>
                <th>Resume</th>
                <th>ATS</th>
                <th>Job Match</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="7" className="text-center">Loading...</td>
                </tr>
              ) : history.length === 0 ? (
                <tr>
                  <td colSpan="7" className="text-center">No Analysis Found</td>
                </tr>
              ) : (
                history.map((item) => (
                  <tr key={item.id} className={selected?.id === item.id ? "table-primary" : ""}>
                    <td>{formatDate(item.createdAt)}</td>
                    <td>{item.candidateName || "-"}</td>
                    <td>{item.email || "-"}</td>
                    <td>{item.resumeScore}%</td>
                    <td>{item.atsScore}%</td>
                    <td>{item.jobMatchPercentage}%</td>
                    <td className="text-nowrap">
                      <button className="btn btn-primary btn-sm me-2" onClick={() => setSelected(item)}>
                        View
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(item.id)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selected && <AnalysisResult result={selected} />}
    </div>
  );
}

export default History;
