import { configureStore } from "@reduxjs/toolkit";
import emailsReducer from "../features/email/emailsSlice";
import blockedEmailsReducer from "../features/blockedEmails/blockedEmailsSlice";
import emailAliasesReducer from "../features/emailAliases/emailAliasesSlice";
import emailLabelsReducer from "../features/emailLabels/emailLabelsSlice";
import userSettingsReducer from "../features/userSettings/userSettingsSlice";
import storageUsageReducer from "../features/storageUsage/storageUsageSlice";
import emailRecipientsReducer from '../features/emailRecipients/emailRecipientsSlice'; 
import authReducer from '../features/auth/authSlice';
import usersReducer from '../features/users/usersSlice';
import tagsReducer from '../features/email/tagsSlice'
import groupMembersReducer from '../features/groupMembers/groupMembersSlice';
import userGroupsReducer from '../features/userGroups/userGroupsSlice';


export const store = configureStore({
  reducer: {
    emails: emailsReducer,
    emailRecipients: emailRecipientsReducer,
    blockedEmails: blockedEmailsReducer,
    emailAliases: emailAliasesReducer,
    emailLabels: emailLabelsReducer,
    userSettings: userSettingsReducer,
    storageUsage: storageUsageReducer,
    auth: authReducer,
    users: usersReducer,
    tags: tagsReducer,  
    groupMembers: groupMembersReducer,
    tags: tagsReducer,
    userGroups: userGroupsReducer,
  },
});
