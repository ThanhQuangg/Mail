import axios from "axios";
import { URL } from "./config";

const apiClient = axios.create({
  baseURL: URL,
  withCredentials: true,
  timeout: 15000,
});

apiClient.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      window.location.href = "/mail/login"; // server
      // window.location.href = "/login";  //local
    }
    return Promise.reject(err);
  }
);

export default apiClient;
