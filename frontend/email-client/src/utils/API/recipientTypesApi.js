import apiClient from "./apiClient";

const BASE_URL = "/recipient-types";

// Tạo loại người nhận mới
export const createRecipientType = async (recipientTypesDTO) => {
  const response = await apiClient.post(BASE_URL, recipientTypesDTO);
  return response.data;
};

// Xóa loại người nhận
export const deleteRecipientType = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};

// Lấy loại người nhận theo ID
export const getRecipientTypeById = async (id) => {
  const response = await apiClient.get(`${BASE_URL}/${id}`);
  return response.data;
};

// Lấy tất cả loại người nhận (phân trang)
export const getAllRecipientTypes = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};
