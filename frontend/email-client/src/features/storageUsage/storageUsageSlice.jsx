import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { createStorageUsage, updateStorageUsage, getStorageUsageByUserId, deleteStorageUsage } from '../../utils/API/storageUsageApi';

// Tạo bản ghi dung lượng
export const createStorageUsageAsync = createAsyncThunk('storageUsage/create', async (storageUsageDTO) => {
  const response = await createStorageUsage(storageUsageDTO);
  return response;
});

// Cập nhật dung lượng
export const updateStorageUsageAsync = createAsyncThunk('storageUsage/update', async (storageUsageDTO) => {
  const response = await updateStorageUsage(storageUsageDTO);
  return response;
});

// Lấy dung lượng của người dùng
export const fetchStorageUsageByUserId = createAsyncThunk('storageUsage/fetchByUserId', async (userId) => {
  const response = await getStorageUsageByUserId(userId);
  return response;
});

// Xóa bản ghi dung lượng
export const deleteStorageUsageAsync = createAsyncThunk('storageUsage/delete', async (id) => {
  await deleteStorageUsage(id);
  return id;
});

const storageUsageSlice = createSlice({
  name: 'storageUsage',
  initialState: {
    storageUsage: null,
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(createStorageUsageAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createStorageUsageAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.storageUsage = action.payload;
      })
      .addCase(createStorageUsageAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(updateStorageUsageAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(updateStorageUsageAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.storageUsage = action.payload;
      })
      .addCase(updateStorageUsageAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchStorageUsageByUserId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchStorageUsageByUserId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.storageUsage = action.payload;
      })
      .addCase(fetchStorageUsageByUserId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteStorageUsageAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteStorageUsageAsync.fulfilled, (state) => {
        state.status = 'succeeded';
        state.storageUsage = null;
      })
      .addCase(deleteStorageUsageAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default storageUsageSlice.reducer;