import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { addGroupMember, removeGroupMember, getMembersByGroupId, getGroupsByUserId } from '../../utils/API/groupMembersApi';
import { createUserGroup } from '../../utils/API/userGroupsApi';

// Tạo nhóm mới
export const createGroupAsync = createAsyncThunk('groupMembers/createGroup', async (userGroupsDTO, { rejectWithValue }) => {
  try {
    const response = await createUserGroup(userGroupsDTO);
    return response;
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to create group';
    return rejectWithValue(errorMessage);
  }
});

// Thêm thành viên vào nhóm
export const addGroupMemberAsync = createAsyncThunk('groupMembers/add', async (groupMembersDTO, { rejectWithValue }) => {
  try {
    const response = await addGroupMember(groupMembersDTO);
    return response;
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to add group member';
    return rejectWithValue(errorMessage);
  }
});

// Xóa thành viên khỏi nhóm
export const removeGroupMemberAsync = createAsyncThunk('groupMembers/remove', async (id, { rejectWithValue }) => {
  try {
    await removeGroupMember(id);
    return id;
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to remove group member';
    return rejectWithValue(errorMessage);
  }
});

// Lấy danh sách thành viên của nhóm
export const fetchMembersByGroupId = createAsyncThunk('groupMembers/fetchByGroupId', async (groupId, { rejectWithValue }) => {
  try {
    const response = await getMembersByGroupId(groupId);
    return response;
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to fetch group members';
    return rejectWithValue(errorMessage);
  }
});

// Lấy danh sách nhóm do người dùng tạo
export const fetchGroupsByUserId = createAsyncThunk('groupMembers/fetchByUserId', async (userId, { rejectWithValue }) => {
  try {
    const response = await getGroupsByUserId(userId);
    return response;
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to fetch user groups';
    return rejectWithValue(errorMessage);
  }
});

const groupMembersSlice = createSlice({
  name: 'groupMembers',
  initialState: {
    members: [],
    groups: [],
    status: 'idle',
    error: null,
  },
  reducers: {
    clearGroupStatus: (state) => {
      state.status = 'idle';
      state.error = null;
      state.groups = [];
    },
    addGroup: (state, action) => {
      state.groups.push(action.payload);
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(createGroupAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createGroupAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        // state.groups.push(action.payload); // Đã xử lý bởi addGroup
      })
      .addCase(createGroupAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      })
      .addCase(addGroupMemberAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(addGroupMemberAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.members.push(action.payload);
      })
      .addCase(addGroupMemberAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      })
      .addCase(removeGroupMemberAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(removeGroupMemberAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.members = state.members.filter((member) => member.id !== action.payload);
      })
      .addCase(removeGroupMemberAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      })
      .addCase(fetchMembersByGroupId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchMembersByGroupId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.members = action.payload;
      })
      .addCase(fetchMembersByGroupId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      })
      .addCase(fetchGroupsByUserId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchGroupsByUserId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.groups = action.payload;
      })
      .addCase(fetchGroupsByUserId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload;
      });
  },
});

export const { clearGroupStatus, addGroup } = groupMembersSlice.actions;

export default groupMembersSlice.reducer;