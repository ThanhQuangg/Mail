import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { createUserSettings, updateUserSettings, getUserSettingsById, getUserSettingsByUserId, deleteUserSettings } from '../../utils/API/userSettingsApi';

// Tạo cài đặt mới
export const createUserSettingsAsync = createAsyncThunk('userSettings/create', async (userSettingsDTO) => {
  const response = await createUserSettings(userSettingsDTO);
  return response;
});

// Cập nhật cài đặt
export const updateUserSettingsAsync = createAsyncThunk('userSettings/update', async ({ id, userSettingsDTO }) => {
  const response = await updateUserSettings(id, userSettingsDTO);
  return response;
});

// Lấy cài đặt theo ID
export const fetchUserSettingsById = createAsyncThunk('userSettings/fetchById', async (id) => {
  const response = await getUserSettingsById(id);
  return response;
});

// Lấy cài đặt của người dùng
export const fetchUserSettingsByUserId = createAsyncThunk('userSettings/fetchByUserId', async (userId) => {
  const response = await getUserSettingsByUserId(userId);
  return response;
});

// Xóa cài đặt
export const deleteUserSettingsAsync = createAsyncThunk('userSettings/delete', async (id) => {
  await deleteUserSettings(id);
  return id;
});

const userSettingsSlice = createSlice({
  name: 'userSettings',
  initialState: {
    userSettings: null,
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(createUserSettingsAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createUserSettingsAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userSettings = action.payload;
      })
      .addCase(createUserSettingsAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(updateUserSettingsAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(updateUserSettingsAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userSettings = action.payload;
      })
      .addCase(updateUserSettingsAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchUserSettingsById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchUserSettingsById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userSettings = action.payload;
      })
      .addCase(fetchUserSettingsById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchUserSettingsByUserId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchUserSettingsByUserId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userSettings = action.payload;
      })
      .addCase(fetchUserSettingsByUserId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteUserSettingsAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteUserSettingsAsync.fulfilled, (state) => {
        state.status = 'succeeded';
        state.userSettings = null;
      })
      .addCase(deleteUserSettingsAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default userSettingsSlice.reducer;