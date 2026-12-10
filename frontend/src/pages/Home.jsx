import { Link } from "react-router-dom";

function Home() {
  return (
    <div className="container mt-5">

      {/* Hero Section */}
      <div className="card shadow-lg border-0 p-5 text-center">

        <h1 className="display-4 fw-bold text-primary">
          AI Resume Analyzer
        </h1>

        <p className="lead mt-3">
          Upload your resume and a job description to get your Resume Score, ATS Score, Job Match and tips to improve.
        </p>

        <div className="mt-4">

          <Link
            to="/upload"
            className="btn btn-primary btn-lg me-3"
          >
            Analyze Resume
          </Link>

          <Link
            to="/history"
            className="btn btn-outline-primary btn-lg"
          >
            View History
          </Link>

        </div>

      </div>

      {/* Features */}

      <div className="row mt-5">

        <div className="col-md-4">

          <div className="card shadow text-center p-4 h-100">

            <h2>📄</h2>

            <h4 className="mt-3">
              Resume Analysis
            </h4>

            <p>
              Upload your resume and receive an AI-powered analysis.
            </p>

          </div>

        </div>

        <div className="col-md-4">

          <div className="card shadow text-center p-4 h-100">

            <h2>🎯</h2>

            <h4 className="mt-3">
              ATS Score
            </h4>

            <p>
              Measure how well your resume matches modern ATS systems.
            </p>

          </div>

        </div>

        <div className="col-md-4">

          <div className="card shadow text-center p-4 h-100">

            <h2>💡</h2>

            <h4 className="mt-3">
              Smart Suggestions
            </h4>

            <p>
              Receive personalized suggestions to improve your resume.
            </p>

          </div>

        </div>

      </div>

      {/* About Section */}

      <div id="about" className="card shadow-lg border-0 p-5 mt-5">

        <h2 className="text-primary mb-4">
          About AI Resume Analyzer
        </h2>

        <p>
          AI Resume Analyzer helps job seekers evaluate their resumes by
          comparing them with a Job Description. The application extracts
          candidate information, calculates Resume Score and ATS Score,
          identifies matched and missing skills, and provides recommendations
          to improve the resume.
        </p>

      </div>

    </div>
  );
}

export default Home;