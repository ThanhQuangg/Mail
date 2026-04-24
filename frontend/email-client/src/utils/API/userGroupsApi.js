import apiClient from "./apiClient";

const BASE_URL = "/user-groups";

// Tạo nhóm mới
export const createUserGroup = async (userGroupsDTO) => {
  try {
    const response = await apiClient.post(BASE_URL, userGroupsDTO);
    return response.data;
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to create group"
    );
  }
};

// Cập nhật nhóm
export const updateUserGroup = async (id, userGroupsDTO) => {
  try {
    const response = await apiClient.put(
      `${BASE_URL}/${id}`,
      userGroupsDTO
    );
    return response.data;
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to update group"
    );
  }
};

// Lấy nhóm theo ID
export const getUserGroupById = async (id) => {
  try {
    const response = await apiClient.get(`${BASE_URL}/${id}`);
    return response.data;
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to fetch group"
    );
  }
};

// Lấy tất cả nhóm
export const getAllUserGroups = async () => {
  try {
    const response = await apiClient.get(BASE_URL);
    return response.data;
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to fetch groups"
    );
  }
};

// Xóa nhóm
export const deleteUserGroup = async (id) => {
  try {
    await apiClient.delete(`${BASE_URL}/${id}`);
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to delete group"
    );
  }
};

export const getMyUserGroups = async () => {
  try {
    const response = await apiClient.get(`${BASE_URL}/me`);
    return response.data;
  } catch (error) {
    throw new Error(
      error.response?.data?.message || "Failed to fetch my groups"
    );
  }
};
