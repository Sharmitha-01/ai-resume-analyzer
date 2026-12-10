import jsPDF from "jspdf";

const MARGIN = 20;
const LINE = 7;

export function downloadReport(result) {
  const doc = new jsPDF();
  const pageHeight = doc.internal.pageSize.getHeight();
  const width = doc.internal.pageSize.getWidth() - MARGIN * 2;
  let y = MARGIN;

  const ensureSpace = (needed = LINE) => {
    if (y + needed > pageHeight - MARGIN) {
      doc.addPage();
      y = MARGIN;
    }
  };

  const write = (text, indent = 0) => {
    doc.splitTextToSize(String(text), width - indent).forEach((line) => {
      ensureSpace();
      doc.text(line, MARGIN + indent, y);
      y += LINE;
    });
  };

  const section = (title, items) => {
    y += 4;
    ensureSpace(LINE * 2);
    doc.setFont("helvetica", "bold");
    write(title);
    doc.setFont("helvetica", "normal");
    if (!items || items.length === 0) {
      write("None", 5);
    } else {
      items.forEach((item) => write(`- ${item}`, 5));
    }
  };

  doc.setFontSize(18);
  doc.setFont("helvetica", "bold");
  write("AI Resume Analyzer Report");
  y += 4;

  doc.setFontSize(12);
  doc.setFont("helvetica", "normal");
  write(`Candidate Name: ${result.candidateName || "-"}`);
  write(`Email: ${result.email || "-"}`);
  write(`Phone: ${result.phone || "-"}`);
  write(`Education: ${result.education || "-"}`);
  y += 4;
  write(`Resume Score: ${result.resumeScore}%`);
  write(`ATS Score: ${result.atsScore}%`);
  write(`Job Match: ${result.jobMatchPercentage ?? 0}%`);

  section("Skills", result.skills);
  section("Matched Skills", result.matchedSkills);
  section("Missing Skills", result.missingSkills);
  section("Strengths", result.strengths);
  section("Suggestions", result.suggestions);

  const name = (result.candidateName || "Resume").replace(/[^a-z0-9]+/gi, "_");
  doc.save(`${name}_Analysis_Report.pdf`);
}
