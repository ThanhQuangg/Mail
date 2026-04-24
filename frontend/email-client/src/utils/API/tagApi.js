import apiClient from "./apiClient";

// ===== BASE PATHS =====
const TAGS_BASE_URL = "/tags";

// ================= TAGS CRUD =================

/**
 * Lấy tất cả tags của user hiện tại (từ cookie)
 */
export const getMyTags = async () => {
  const res = await apiClient.get(`${TAGS_BASE_URL}/me`);
  return res.data;
};

/**
 * Tạo tag mới
 * @param {Object} tagData - { tagName, keyword }
 */
export const createTag = async (tagData) => {
  const res = await apiClient.post(TAGS_BASE_URL, tagData);
  return res.data;
};

/**
 * Cập nhật tag
 * @param {number} tagId - ID của tag
 * @param {Object} tagData - { tagName, keyword }
 */
export const updateTag = async (tagId, tagData) => {
  const res = await apiClient.put(`${TAGS_BASE_URL}/${tagId}`, tagData);
  return res.data;
};

/**
 * Xóa tag
 * @param {number} tagId - ID của tag
 */
export const deleteTag = async (tagId) => {
  await apiClient.delete(`${TAGS_BASE_URL}/${tagId}`);
};

/**
 * Lấy danh sách email IDs theo tag
 * @param {number} tagId - ID của tag
 * @param {number} page - Số trang
 * @param {number} size - Số lượng items mỗi trang
 */
export const getEmailIdsByTag = async (tagId, page = 0, size = 10) => {
  const res = await apiClient.get(`${TAGS_BASE_URL}/${tagId}/emails`, {
    params: { page, size },
  });
  return res.data;
};