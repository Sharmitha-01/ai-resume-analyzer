import { CircularProgressbar, buildStyles } from "react-circular-progressbar";
import "react-circular-progressbar/dist/styles.css";

function ScoreCards({ result }) {
  const cards = [
    {
      title: "Resume Score",
      value: result.resumeScore,
      color: "#0d6efd",
    },
    {
      title: "ATS Score",
      value: result.atsScore,
      color: "#198754",
    },
    {
      title: "Job Match",
      value: result.jobMatchPercentage ?? 0,
      color: "#ffc107",
    },
  ];

  return (
    <div className="row mt-4">

      {cards.map((card, index) => (

        <div className="col-md-4 mb-4" key={index}>

          <div className="card shadow-lg border-0 text-center p-4 h-100">

            <div
              style={{
                width: "140px",
                height: "140px",
                margin: "0 auto",
              }}
            >
              <CircularProgressbar
                value={card.value}
                text={`${card.value}%`}
                styles={buildStyles({
                  textColor: card.color,
                  pathColor: card.color,
                  trailColor: "#eeeeee",
                  textSize: "16px",
                })}
              />
            </div>

            <h5 className="mt-4 fw-bold">
              {card.title}
            </h5>

          </div>

        </div>

      ))}

    </div>
  );
}

export default ScoreCards;