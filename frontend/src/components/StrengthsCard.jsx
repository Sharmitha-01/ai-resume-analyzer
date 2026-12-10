function StrengthsCard({ strengths }) {
  return (
    <div className="card shadow border-0">

      <div className="card-body">

        <h4 className="text-success">
          ⭐ Strengths
        </h4>

        <hr />

        <ul>

          {strengths && strengths.length > 0 ? (

            strengths.map((item, index) => (
              <li key={index}>{item}</li>
            ))

          ) : (

            <li>No Strengths Found</li>

          )}

        </ul>

      </div>

    </div>
  );
}

export default StrengthsCard;