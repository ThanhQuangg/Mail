import apiClient from "./apiClient";

const BASE_URL = "/email-labels";

// Tạo nhãn mới
export const createEmailLabel = async (emailLabelsDTO) => {
  const response = await apiClient.post(BASE_URL, emailLabelsDTO);
  return response.data;
};

// Xóa nhãn
export const deleteEmailLabel = async (labelId) => {
  await apiClient.delete(`${BASE_URL}/${labelId}`);
};

// Lấy nhãn theo ID
export const getEmailLabelById = async (labelId) => {
  const response = await apiClient.get(`${BASE_URL}/${labelId}`);
  return response.data;
};

// Lấy tất cả nhãn (phân trang)
export const getAllEmailLabels = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};
