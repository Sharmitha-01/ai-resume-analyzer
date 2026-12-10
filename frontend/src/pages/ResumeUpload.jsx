import { useState } from "react";
import { analyzeResume } from "../services/analysisService";
import { errorMessage } from "../services/api";
import AnalysisResult from "../components/AnalysisResult";

function ResumeUpload() {
  const [resume, setResume] = useState(null);
  const [jdMode, setJdMode] = useState("file");
  const [jdFile, setJdFile] = useState(null);
  const [jdText, setJdText] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  const jdProvided = jdMode === "file" ? !!jdFile : jdText.trim().length > 0;

  const handleAnalyze = async () => {
    setError("");

    if (!resume || !jdProvided) {
      setError("Please upload your resume and provide the job description.");
      return;
    }

    try {
      setLoading(true);
      setResult(null);
      const jobDescription = jdMode === "file" ? { file: jdFile } : { text: jdText };
      setResult(await analyzeResume(resume, jobDescription));
    } catch (err) {
      console.error(err);
      setError(errorMessage(err, "Analysis failed. Please try again."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container mt-5">
      <div className="card shadow-lg border-0 p-5">
        <h2 className="text-center text-primary mb-4">📄 AI Resume Analysis</h2>

        <div className="row g-4">
          <div className="col-md-6">
            <div className="card border-primary p-4 text-center h-100">
              <h4 className="mb-3">Resume (PDF)</h4>
              <input
                type="file"
                className="form-control"
                accept=".pdf,application/pdf"
                onChange={(e) => setResume(e.target.files[0] || null)}
              />
              {resume && <p className="text-success mt-3">✅ {resume.name}</p>}
            </div>
          </div>

          <div className="col-md-6">
            <div className="card border-success p-4 text-center h-100">
              <h4 className="mb-3">Job Description</h4>

              <div className="btn-group mb-3" role="group">
                <button
                  type="button"
                  className={`btn btn-sm ${jdMode === "file" ? "btn-success" : "btn-outline-success"}`}
                  onClick={() => setJdMode("file")}
                >
                  Upload PDF
                </button>
                <button
                  type="button"
                  className={`btn btn-sm ${jdMode === "text" ? "btn-success" : "btn-outline-success"}`}
                  onClick={() => setJdMode("text")}
                >
                  Paste Text
                </button>
              </div>

              {jdMode === "file" ? (
                <>
                  <input
                    type="file"
                    className="form-control"
                    accept=".pdf,application/pdf"
                    onChange={(e) => setJdFile(e.target.files[0] || null)}
                  />
                  {jdFile && <p className="text-success mt-3">✅ {jdFile.name}</p>}
                </>
              ) : (
                <textarea
                  className="form-control"
                  rows={6}
                  placeholder="Paste the job description here..."
                  value={jdText}
                  onChange={(e) => setJdText(e.target.value)}
                />
              )}
            </div>
          </div>
        </div>

        {error && <div className="alert alert-danger mt-4 mb-0">{error}</div>}

        <div className="text-center mt-5">
          <button className="btn btn-primary btn-lg px-5" onClick={handleAnalyze} disabled={loading}>
            {loading ? (
              <>
                <span className="spinner-border spinner-border-sm me-2" role="status" />
                Analyzing...
              </>
            ) : (
              "Analyze Resume"
            )}
          </button>
        </div>
      </div>

      {result && <AnalysisResult result={result} />}
    </div>
  );
}

export default ResumeUpload;
