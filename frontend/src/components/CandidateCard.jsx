function CandidateCard({ result }) {
  return (
    <div className="card shadow-lg border-0 mt-4">

      <div className="card-header bg-primary text-white">

        <h3 className="mb-0">
          👤 Candidate Information
        </h3>

      </div>

      <div className="card-body">

        <div className="row">

          <div className="col-md-6">

            <p><strong>Name:</strong> {result.candidateName || "-"}</p>
            <p><strong>Email:</strong> {result.email || "-"}</p>

          </div>

          <div className="col-md-6">

            <p><strong>Phone:</strong> {result.phone || "-"}</p>
            <p><strong>Education:</strong> {result.education || "-"}</p>

          </div>

        </div>

      </div>

    </div>
  );
}

export default CandidateCard;