import apiClient from "./apiClient";

const BASE_URL = "/storage-usage";

// Tạo bản ghi dung lượng
export const createStorageUsage = async (storageUsageDTO) => {
  const response = await apiClient.post(BASE_URL, storageUsageDTO);
  return response.data;
};

// Cập nhật dung lượng
export const updateStorageUsage = async (storageUsageDTO) => {
  const response = await apiClient.put(BASE_URL, storageUsageDTO);
  return response.data;
};

// Lấy dung lượng của người dùng
export const getStorageUsageByUserId = async (userId) => {
  const response = await apiClient.get(`${BASE_URL}/user/${userId}`);
  return response.data;
};

// Xóa bản ghi dung lượng
export const deleteStorageUsage = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};
