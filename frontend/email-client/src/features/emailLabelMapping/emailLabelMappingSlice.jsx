import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import {
  createEmailLabelMapping,
  deleteEmailLabelMapping,
  getEmailLabelMappingById,
  getEmailLabelMappingsByEmailId,
  getEmailLabelMappingsByLabelId,
  getAllEmailLabelMappings,
} from '../../utils/API/emailLabelMappingApi';

// Tạo ánh xạ giữa email và nhãn
export const createEmailLabelMappingAsync = createAsyncThunk('emailLabelMapping/create', async (emailLabelMappingDTO) => {
  const response = await createEmailLabelMapping(emailLabelMappingDTO);
  return response;
});

// Xóa ánh xạ
export const deleteEmailLabelMappingAsync = createAsyncThunk('emailLabelMapping/delete', async (id) => {
  await deleteEmailLabelMapping(id);
  return id;
});

// Lấy ánh xạ theo ID
export const fetchEmailLabelMappingById = createAsyncThunk('emailLabelMapping/fetchById', async (id) => {
  const response = await getEmailLabelMappingById(id);
  return response;
});

// Lấy danh sách ánh xạ của email
export const fetchEmailLabelMappingsByEmailId = createAsyncThunk('emailLabelMapping/fetchByEmailId', async (emailId) => {
  const response = await getEmailLabelMappingsByEmailId(emailId);
  return response;
});

// Lấy danh sách ánh xạ của nhãn
export const fetchEmailLabelMappingsByLabelId = createAsyncThunk('emailLabelMapping/fetchByLabelId', async (labelId) => {
  const response = await getEmailLabelMappingsByLabelId(labelId);
  return response;
});

// Lấy tất cả ánh xạ (phân trang)
export const fetchAllEmailLabelMappings = createAsyncThunk('emailLabelMapping/fetchAll', async ({ page, size }) => {
  const response = await getAllEmailLabelMappings(page, size);
  return response;
});

const emailLabelMappingSlice = createSlice({
  name: 'emailLabelMapping',
  initialState: {
    mappings: [],
    status: 'idle',
    error: null,
    pagination: {
      currentPage: 0,
      totalPages: 0,
      totalItems: 0,
    },
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(createEmailLabelMappingAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createEmailLabelMappingAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings.push(action.payload);
      })
      .addCase(createEmailLabelMappingAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteEmailLabelMappingAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteEmailLabelMappingAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings = state.mappings.filter((mapping) => mapping.id !== action.payload);
      })
      .addCase(deleteEmailLabelMappingAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailLabelMappingById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailLabelMappingById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings = [action.payload];
      })
      .addCase(fetchEmailLabelMappingById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailLabelMappingsByEmailId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailLabelMappingsByEmailId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings = action.payload;
      })
      .addCase(fetchEmailLabelMappingsByEmailId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailLabelMappingsByLabelId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailLabelMappingsByLabelId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings = action.payload;
      })
      .addCase(fetchEmailLabelMappingsByLabelId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllEmailLabelMappings.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllEmailLabelMappings.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.mappings = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllEmailLabelMappings.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default emailLabelMappingSlice.reducer;