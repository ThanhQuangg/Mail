import apiClient from "./apiClient";

export const loginApi = async (loginData) => {
  const response = await apiClient.post("/auth/login", loginData);
  return response.data;
};

export const registerApi = async (userData) => {
  const response = await apiClient.post("/auth/register", userData);
  return response.data;
};
