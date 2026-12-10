import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8081",
});

/** Turns an axios error into a message that can be shown to the user. */
export function errorMessage(error, fallback = "Something went wrong.") {
  if (error.response?.data?.error) return error.response.data.error;
  if (error.code === "ERR_NETWORK") {
    return "Cannot reach the server. Make sure the backend is running on port 8081.";
  }
  return fallback;
}

export default api;
