function SkillsCard({ title, skills, color }) {

  const badgeColor =
    color === "text-success"
      ? "bg-success"
      : color === "text-danger"
      ? "bg-danger"
      : "bg-primary";

  return (
    <div className="card shadow border-0 mt-4">

      <div className="card-body">

        <h4 className={color}>
          {title}
        </h4>

        <hr />

        {skills && skills.length > 0 ? (

          skills.map((skill, index) => (

            <span
              key={index}
              className={`badge ${badgeColor} me-2 mb-2 p-2`}
            >
              {skill}
            </span>

          ))

        ) : (

          <p>No Data Available</p>

        )}

      </div>

    </div>
  );
}

export default SkillsCard;