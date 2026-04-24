import apiClient from "./apiClient";

const BASE_URL = "/group-members";

// Thêm thành viên vào nhóm
export const addGroupMember = async (groupMembersDTO) => {
  const response = await apiClient.post(BASE_URL, groupMembersDTO);
  return response.data;
};

// Xóa thành viên khỏi nhóm
export const removeGroupMember = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};

// Lấy danh sách thành viên của nhóm
export const getMembersByGroupId = async (groupId) => {
  const response = await apiClient.get(`${BASE_URL}/group/${groupId}`);
  return response.data;
};

// Lấy danh sách nhóm do người dùng tạo
export const getGroupsByUserId = async (userId) => {
  const response = await apiClient.get(`/user-groups/creator/${userId}`);
  return response.data;
};
