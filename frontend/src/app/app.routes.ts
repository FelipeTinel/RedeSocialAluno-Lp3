import { Routes } from '@angular/router';
import { Login } from './features/auth/components/login/login';
import { Register } from './features/auth/components/register/register';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { EditProfile } from './features/students/components/edit-profile/edit-profile';

export const routes: Routes = [
  //{ path: ''}, // enqt nn tem home
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'user-profile', component: UserProfile},
  { path: 'edit-profile', component: EditProfile}
];
