import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import {
  getMyTags,
  createTag as createTagApi,
  updateTag as updateTagApi,
  deleteTag as deleteTagApi,
  getEmailIdsByTag as getEmailIdsByTagApi,
} from "../../utils/API/tagApi";

/* ===================== FETCH TAGS ===================== */

/**
 * Lấy tất cả tags của user hiện tại (từ cookie)
 */
export const fetchTags = createAsyncThunk(
  "tags/fetchTags",
  async (_, { rejectWithValue }) => {
    try {
      return await getMyTags();
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Lỗi khi tải danh sách tags"
      );
    }
  }
);

/* ===================== CREATE TAG ===================== */

/**
 * Tạo tag mới
 * @param {Object} tagData - { tagName, keyword }
 */
export const createTag = createAsyncThunk(
  "tags/create",
  async (tagData, { rejectWithValue }) => {
    try {
      return await createTagApi(tagData);
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Lỗi khi tạo tag"
      );
    }
  }
);

/* ===================== UPDATE TAG ===================== */

/**
 * Cập nhật tag
 * @param {Object} payload - { tagId, tagData: { tagName, keyword } }
 */
export const updateTag = createAsyncThunk(
  "tags/update",
  async ({ tagId, tagData }, { rejectWithValue }) => {
    try {
      return await updateTagApi(tagId, tagData);
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Lỗi khi cập nhật tag"
      );
    }
  }
);

/* ===================== DELETE TAG ===================== */

/**
 * Xóa tag
 * @param {number} tagId - ID của tag
 */
export const deleteTag = createAsyncThunk(
  "tags/delete",
  async (tagId, { rejectWithValue }) => {
    try {
      await deleteTagApi(tagId);
      return tagId;
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Lỗi khi xóa tag"
      );
    }
  }
);

/* ===================== GET EMAIL IDS BY TAG ===================== */

/**
 * Lấy danh sách email IDs theo tag
 * @param {Object} payload - { tagId, page, size }
 */
export const getEmailIdsByTag = createAsyncThunk(
  "tags/getEmailIds",
  async ({ tagId, page = 0, size = 10 }, { rejectWithValue }) => {
    try {
      return await getEmailIdsByTagApi(tagId, page, size);
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Lỗi khi tải danh sách emails"
      );
    }
  }
);

/* ===================== SLICE ===================== */

const tagsSlice = createSlice({
  name: "tags",
  initialState: {
    tags: [],
    emailIds: [],
    emailIdsPagination: {
      totalPages: 0,
      totalElements: 0,
    },
    status: "idle", // 'idle' | 'loading' | 'succeeded' | 'failed'
    error: null,
    createStatus: "idle",
    createError: null,
    updateStatus: "idle",
    updateError: null,
    deleteStatus: "idle",
    deleteError: null,
    emailIdsStatus: "idle",
    emailIdsError: null,
  },
  reducers: {
    clearTagsStatus: (state) => {
      state.status = "idle";
      state.error = null;
    },
    clearCreateStatus: (state) => {
      state.createStatus = "idle";
      state.createError = null;
    },
    clearUpdateStatus: (state) => {
      state.updateStatus = "idle";
      state.updateError = null;
    },
    clearDeleteStatus: (state) => {
      state.deleteStatus = "idle";
      state.deleteError = null;
    },
    clearEmailIdsStatus: (state) => {
      state.emailIdsStatus = "idle";
      state.emailIdsError = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // ===== FETCH TAGS =====
      .addCase(fetchTags.pending, (state) => {
        state.status = "loading";
        state.error = null;
      })
      .addCase(fetchTags.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.tags = action.payload;
      })
      .addCase(fetchTags.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      })

      // ===== CREATE TAG =====
      .addCase(createTag.pending, (state) => {
        state.createStatus = "loading";
        state.createError = null;
      })
      .addCase(createTag.fulfilled, (state, action) => {
        state.createStatus = "succeeded";
        state.tags.push(action.payload);
      })
      .addCase(createTag.rejected, (state, action) => {
        state.createStatus = "failed";
        state.createError = action.payload;
      })

      // ===== UPDATE TAG =====
      .addCase(updateTag.pending, (state) => {
        state.updateStatus = "loading";
        state.updateError = null;
      })
      .addCase(updateTag.fulfilled, (state, action) => {
        state.updateStatus = "succeeded";
        const index = state.tags.findIndex(
          (tag) => tag.tagId === action.payload.tagId
        );
        if (index !== -1) {
          state.tags[index] = action.payload;
        }
      })
      .addCase(updateTag.rejected, (state, action) => {
        state.updateStatus = "failed";
        state.updateError = action.payload;
      })

      // ===== DELETE TAG =====
      .addCase(deleteTag.pending, (state) => {
        state.deleteStatus = "loading";
        state.deleteError = null;
      })
      .addCase(deleteTag.fulfilled, (state, action) => {
        state.deleteStatus = "succeeded";
        state.tags = state.tags.filter((tag) => tag.tagId !== action.payload);
      })
      .addCase(deleteTag.rejected, (state, action) => {
        state.deleteStatus = "failed";
        state.deleteError = action.payload;
      })

      // ===== GET EMAIL IDS BY TAG =====
      .addCase(getEmailIdsByTag.pending, (state) => {
        state.emailIdsStatus = "loading";
        state.emailIdsError = null;
      })
      .addCase(getEmailIdsByTag.fulfilled, (state, action) => {
        state.emailIdsStatus = "succeeded";
        state.emailIds = action.payload.content || [];
        state.emailIdsPagination.totalPages = action.payload.totalPages || 0;
        state.emailIdsPagination.totalElements = action.payload.totalElements || 0;
      })
      .addCase(getEmailIdsByTag.rejected, (state, action) => {
        state.emailIdsStatus = "failed";
        state.emailIdsError = action.payload;
      });
  },
});

export const {
  clearTagsStatus,
  clearCreateStatus,
  clearUpdateStatus,
  clearDeleteStatus,
  clearEmailIdsStatus,
} = tagsSlice.actions;

export default tagsSlice.reducer;