import { Routes } from '@angular/router';
import { HomePage } from './features/feed/components/home-page/home-page';
import { Login } from './features/auth/components/login/login';
import { Register } from './features/auth/components/register/register';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { EditProfile } from './features/students/components/edit-profile/edit-profile';
import { NotificationList } from './features/notification/components/notification-list/notification-list';

export const routes: Routes = [
  { path: '', component: HomePage },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'user-profile', component: UserProfile},
  { path: 'edit-profile', component: EditProfile},
  { path: 'notifications', component: NotificationList}
];
