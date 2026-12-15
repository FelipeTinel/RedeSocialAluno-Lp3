import { Routes } from '@angular/router';
import { authGuard } from './features/auth/guards/auth.guard';
import { HomePage } from './features/feed/components/home-page/home-page';
import { Login } from './features/auth/components/login/login';
import { Register } from './features/auth/components/register/register';
import { NotificationList } from './features/notification/components/notification-list/notification-list';
import { EditProfile } from './features/students/components/edit-profile/edit-profile';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { StudyGroupDetail } from './features/study-groups/components/study-group-detail/study-group-detail';
import { StudyGroupForm } from './features/study-groups/components/study-group-form/study-group-form';
import { StudyGroupList } from './features/study-groups/components/study-group-list/study-group-list';
import { StudentSearch } from './features/students/components/student-search/student-search';

export const routes: Routes = [
  { path: '', component: HomePage },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'study-groups', component: StudyGroupList },
  { path: 'study-groups/new', component: StudyGroupForm },
  { path: 'study-groups/edit/:id', component: StudyGroupForm },
  { path: 'study-groups/:id', component: StudyGroupDetail },
  { path: 'students', component: StudentSearch },
  { path: 'students/:id', component: UserProfile },   
  { path: 'user-profile', component: UserProfile, canActivate: [authGuard] },
  { path: 'edit-profile', component: EditProfile, canActivate: [authGuard] },
  //{ path: 'user-profile', component: UserProfile, canActivate: [authGuard] },
  //{ path: 'edit-profile', component: EditProfile, canActivate: [authGuard] },
  { path: 'notifications', component: NotificationList, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
