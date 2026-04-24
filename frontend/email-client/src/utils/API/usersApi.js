import apiClient from "./apiClient";

const BASE_URL = "/users";

// Tạo người dùng mới
export const createUser = async (usersDTO) => {
  const response = await apiClient.post(BASE_URL, usersDTO);
  return response.data;
};

// Cập nhật người dùng
export const updateUser = async (userId, usersDTO) => {
  const response = await apiClient.put(
    `${BASE_URL}/${userId}`,
    usersDTO
  );
  return response.data;
};

// Xóa người dùng
export const deleteUser = async (userId) => {
  await apiClient.delete(`${BASE_URL}/${userId}`);
};

// Lấy thông tin người dùng
export const getUserById = async (userId) => {
  const response = await apiClient.get(`${BASE_URL}/${userId}`);
  return response.data;
};

// Lấy tất cả người dùng (phân trang)
export const getAllUsers = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};
