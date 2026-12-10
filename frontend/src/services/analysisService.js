import api from "./api";

/**
 * @param {File} resume resume PDF
 * @param {{file?: File, text?: string}} jobDescription either a PDF or pasted text
 */
export const analyzeResume = async (resume, jobDescription) => {
  const formData = new FormData();
  formData.append("resume", resume);

  if (jobDescription.file) {
    formData.append("jobDescription", jobDescription.file);
  } else {
    formData.append("jobDescriptionText", jobDescription.text);
  }

  const response = await api.post("/analysis/analyze", formData);
  return response.data;
};
