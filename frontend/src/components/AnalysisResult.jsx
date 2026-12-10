import { downloadReport } from "../utils/pdfGenerator";
import CandidateCard from "./CandidateCard";
import ScoreCards from "./ScoreCards";
import SkillsCard from "./SkillsCard";
import StrengthsCard from "./StrengthsCard";
import SuggestionsCard from "./SuggestionsCard";

function AnalysisResult({ result }) {
  if (!result) return null;

  return (
    <div className="container mt-5">

      {/* Download Report Button */}
      <div className="text-end mb-4">
        <button
          className="btn btn-success"
          onClick={() => downloadReport(result)}
        >
          📥 Download Report
        </button>
      </div>

      {/* Candidate Details */}
      <CandidateCard result={result} />

      {/* Score Cards */}
      <ScoreCards result={result} />

      {/* Skills and Matched Skills */}
      <div className="row mt-4">

        <div className="col-md-6">
          <SkillsCard
            title="Skills"
            skills={result.skills}
            color="text-primary"
          />
        </div>

        <div className="col-md-6">
          <SkillsCard
            title="Matched Skills"
            skills={result.matchedSkills}
            color="text-success"
          />
        </div>

      </div>

      {/* Missing Skills and Strengths */}
      <div className="row mt-4">

        <div className="col-md-6">
          <SkillsCard
            title="Missing Skills"
            skills={result.missingSkills}
            color="text-danger"
          />
        </div>

        <div className="col-md-6">
          <StrengthsCard strengths={result.strengths} />
        </div>

      </div>

      {/* Suggestions */}
      <div className="mt-4">
        <SuggestionsCard suggestions={result.suggestions} />
      </div>

    </div>
  );
}

export default AnalysisResult;