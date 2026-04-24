// features/users/usersSlice.js
import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { createUser, updateUser, deleteUser, getUserById, getAllUsers } from '../../utils/API/usersApi';

// Tạo người dùng mới
export const createUserAsync = createAsyncThunk(
  'users/create',
  async (usersDTO, { rejectWithValue }) => {
    try {
      const response = await createUser(usersDTO);
      return response;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create user');
    }
  }
);

// Các thunk khác giữ nguyên
export const updateUserAsync = createAsyncThunk('users/update', async ({ userId, usersDTO }) => {
  const response = await updateUser(userId, usersDTO);
  return response;
});

export const deleteUserAsync = createAsyncThunk('users/delete', async (userId) => {
  await deleteUser(userId);
  return userId;
});

export const fetchUserById = createAsyncThunk('users/fetchById', async (userId) => {
  const response = await getUserById(userId);
  return response;
});

export const fetchAllUsers = createAsyncThunk('users/fetchAll', async ({ page, size }) => {
  const response = await getAllUsers(page, size);
  return response;
});

const usersSlice = createSlice({
  name: 'users',
  initialState: {
    users: [],
    currentUser: null,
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
      .addCase(createUserAsync.pending, (state) => {
        state.status = 'loading';
        state.error = null;
      })
      .addCase(createUserAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.users.push(action.payload);
      })
      .addCase(createUserAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      })
      // Các extraReducers khác giữ nguyên
      .addCase(updateUserAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(updateUserAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        const index = state.users.findIndex((user) => user.userId === action.payload.userId);
        if (index !== -1) state.users[index] = action.payload;
        if (state.currentUser && state.currentUser.userId === action.payload.userId) {
          state.currentUser = action.payload;
        }
      })
      .addCase(updateUserAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteUserAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteUserAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.users = state.users.filter((user) => user.userId !== action.payload);
      })
      .addCase(deleteUserAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchUserById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchUserById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.currentUser = action.payload;
      })
      .addCase(fetchUserById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllUsers.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllUsers.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.users = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllUsers.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default usersSlice.reducer;