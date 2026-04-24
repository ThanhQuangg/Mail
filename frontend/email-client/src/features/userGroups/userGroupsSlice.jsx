import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { 
  createUserGroup, 
  updateUserGroup, 
  getUserGroupById, 
  getAllUserGroups, 
  deleteUserGroup,
  getMyUserGroups  // ✅ Thêm import bị thiếu
} from '../../utils/API/userGroupsApi';

// Tạo nhóm mới
export const createUserGroupAsync = createAsyncThunk('userGroups/create', async (userGroupsDTO) => {
  const response = await createUserGroup(userGroupsDTO);
  return response;
});

// Cập nhật nhóm
export const updateUserGroupAsync = createAsyncThunk('userGroups/update', async ({ id, userGroupsDTO }) => {
  const response = await updateUserGroup(id, userGroupsDTO);
  return response;
});

// Lấy nhóm theo ID
export const fetchUserGroupById = createAsyncThunk('userGroups/fetchById', async (id) => {
  const response = await getUserGroupById(id);
  return response;
});

// Lấy tất cả nhóm
export const fetchAllUserGroups = createAsyncThunk('userGroups/fetchAll', async () => {
  const response = await getAllUserGroups();
  return response;
});

// Xóa nhóm
export const deleteUserGroupAsync = createAsyncThunk('userGroups/delete', async (id) => {
  await deleteUserGroup(id);
  return id;
});

// ✅ Lấy nhóm của user hiện tại
export const fetchMyUserGroups = createAsyncThunk('userGroups/fetchMine', async () => {
  const response = await getMyUserGroups();
  console.log("✅ getMyUserGroups response:", response);
  return response;
});

const userGroupsSlice = createSlice({
  name: 'userGroups',
  initialState: {
    userGroups: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      // Create
      .addCase(createUserGroupAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createUserGroupAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userGroups.push(action.payload);
      })
      .addCase(createUserGroupAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })

      // Update
      .addCase(updateUserGroupAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(updateUserGroupAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        const index = state.userGroups.findIndex((group) => group.groupId === action.payload.groupId);
        if (index !== -1) {
          state.userGroups[index] = action.payload;
        }
      })
      .addCase(updateUserGroupAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })

      // Fetch by ID
      .addCase(fetchUserGroupById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchUserGroupById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userGroups = [action.payload];
      })
      .addCase(fetchUserGroupById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })

      // Fetch all
      .addCase(fetchAllUserGroups.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllUserGroups.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userGroups = action.payload;
      })
      .addCase(fetchAllUserGroups.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })

      // Delete
      .addCase(deleteUserGroupAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteUserGroupAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userGroups = state.userGroups.filter((group) => group.groupId !== action.payload);
      })
      .addCase(deleteUserGroupAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })

      // ✅ Fetch my groups - bị thiếu hoàn toàn trước đây
      .addCase(fetchMyUserGroups.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchMyUserGroups.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.userGroups = action.payload;
      })
      .addCase(fetchMyUserGroups.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default userGroupsSlice.reducer;