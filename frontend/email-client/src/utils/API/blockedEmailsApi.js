import apiClient from "./apiClient";

// base path của API
const BASE_URL = "/blocked-emails";


// Thêm email vào danh sách chặn
export const blockEmail = async (blockedEmailsDTO) => {
  const response = await apiClient.post(BASE_URL, blockedEmailsDTO);
  return response.data;
};

// Xóa email khỏi danh sách chặn
export const unblockEmail = async (blockedEmailId) => {
  await apiClient.delete(`${BASE_URL}/${blockedEmailId}`);
};

// Lấy danh sách email bị chặn của user
export const getBlockedEmailsByUserId = async (userId) => {
  const response = await apiClient.get(`${BASE_URL}/user/${userId}`);
  return response.data;
};
