function SuggestionsCard({ suggestions }) {
  return (
    <div className="card shadow border-0 mt-4 mb-5">

      <div className="card-body">

        <h4 className="text-warning">
          💡 Suggestions
        </h4>

        <hr />

        <ul>

          {suggestions && suggestions.length > 0 ? (

            suggestions.map((item, index) => (
              <li key={index}>{item}</li>
            ))

          ) : (

            <li>No Suggestions Available</li>

          )}

        </ul>

      </div>

    </div>
  );
}

export default SuggestionsCard;