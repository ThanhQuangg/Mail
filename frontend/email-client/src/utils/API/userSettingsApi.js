import apiClient from "./apiClient";

const BASE_URL = "/user-settings";

// Tạo cài đặt mới
export const createUserSettings = async (userSettingsDTO) => {
  const response = await apiClient.post(BASE_URL, userSettingsDTO);
  return response.data;
};

// Cập nhật cài đặt
export const updateUserSettings = async (id, userSettingsDTO) => {
  const response = await apiClient.put(
    `${BASE_URL}/${id}`,
    userSettingsDTO
  );
  return response.data;
};

// Lấy cài đặt theo ID
export const getUserSettingsById = async (id) => {
  const response = await apiClient.get(`${BASE_URL}/${id}`);
  return response.data;
};

// Lấy cài đặt của người dùng
export const getUserSettingsByUserId = async (userId) => {
  const response = await apiClient.get(
    `${BASE_URL}/user/${userId}`
  );
  return response.data;
};

// Xóa cài đặt
export const deleteUserSettings = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};
