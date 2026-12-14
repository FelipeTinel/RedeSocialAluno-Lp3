import { Routes } from '@angular/router';
import { Login } from './features/auth/components/login/login';
import { Register } from './features/auth/components/register/register';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { EditProfile } from './features/students/components/edit-profile/edit-profile';
import { NotificationList } from './features/notification/components/notification-list/notification-list';
import { authGuard } from './guards/auth.guard'
import { HomePage } from './features/feed/components/home-page/home-page';

export const routes: Routes = [
  { path: '', component: HomePage},
  { path: 'home', component: HomePage},
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'user-profile', component: UserProfile, canActivate: [authGuard]},
  { path: 'edit-profile', component: EditProfile, canActivate: [authGuard]},
  { path: 'notifications', component: NotificationList}
];
