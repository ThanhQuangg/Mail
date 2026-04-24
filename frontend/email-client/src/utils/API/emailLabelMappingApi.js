import apiClient from "./apiClient";

const BASE_URL = "/email-label-mappings";

// Tạo ánh xạ giữa email và nhãn
export const createEmailLabelMapping = async (emailLabelMappingDTO) => {
  const response = await apiClient.post(BASE_URL, emailLabelMappingDTO);
  return response.data;
};

// Xóa ánh xạ
export const deleteEmailLabelMapping = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};

// Lấy ánh xạ theo ID
export const getEmailLabelMappingById = async (id) => {
  const response = await apiClient.get(`${BASE_URL}/${id}`);
  return response.data;
};

// Lấy danh sách ánh xạ của email
export const getEmailLabelMappingsByEmailId = async (emailId) => {
  const response = await apiClient.get(`${BASE_URL}/email/${emailId}`);
  return response.data;
};

// Lấy danh sách ánh xạ của nhãn
export const getEmailLabelMappingsByLabelId = async (labelId) => {
  const response = await apiClient.get(`${BASE_URL}/label/${labelId}`);
  return response.data;
};

// Lấy tất cả ánh xạ (phân trang)
export const getAllEmailLabelMappings = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};
